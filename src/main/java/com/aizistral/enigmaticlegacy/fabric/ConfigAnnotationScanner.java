package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.ConfigurableItem;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.omniconfig.Configuration;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * 基于 ASM 的 Fabric 模组注解扫描器，替代 Forge 的 ModFileScanData。
 * 负责扫描 @SubscribeConfig 方法与 @ConfigurableItem 字段，且在扫描阶段不触发目标类的静态初始化。
 */
public final class ConfigAnnotationScanner {
    private static final String SUBSCRIBE_CONFIG_DESC = Type.getDescriptor(SubscribeConfig.class);
    private static final String CONFIGURABLE_ITEM_DESC = Type.getDescriptor(ConfigurableItem.class);

    private static volatile List<SubscribeConfigEntry> cachedSubscribeConfigs;
    private static volatile List<ConfigurableItemEntry> cachedConfigurableItems;

    private ConfigAnnotationScanner() {
    }

    /**
     * 将 OmniconfigWrapper 分发给所有声明了 @SubscribeConfig 的静态方法。
     */
    public static void dispatchWrapperToHolders(String modid, OmniconfigWrapper wrapper) {
        ensureScanned(modid);
        for (SubscribeConfigEntry entry : cachedSubscribeConfigs) {
            try {
                if (wrapper.config.getSidedType() != Configuration.SidedConfigType.CLIENT || entry.receiveClient) {
                    Class<?> holderClass = Class.forName(entry.className);
                    Method method = holderClass.getDeclaredMethod(entry.methodName, OmniconfigWrapper.class);
                    method.setAccessible(true);
                    method.invoke(null, wrapper);
                }
            } catch (Exception ex) {
                EnigmaticLegacy.INTERNAL_LOGGER.error("分发 @SubscribeConfig 失败: {}.{}", entry.className, entry.methodName, ex);
            }
        }
    }

    /**
     * 收集所有带 @ConfigurableItem 注解的静态字段，按展示名称归组。
     * 通过 initialize=false 加载类引用，避免在配置尚未完成加载前过早构造物品实例。
     */
    public static Multimap<String, Field> retainAccessibilityGeneratorMap(String modid) {
        ensureScanned(modid);
        Multimap<String, Field> map = HashMultimap.create();
        ClassLoader loader = ConfigAnnotationScanner.class.getClassLoader();
        for (ConfigurableItemEntry entry : cachedConfigurableItems) {
            try {
                if (entry.displayName != null && !entry.displayName.isEmpty()) {
                    Class<?> holderClass = Class.forName(entry.className, false, loader);
                    Field field = holderClass.getDeclaredField(entry.fieldName);
                    map.put(entry.displayName, field);
                }
            } catch (Exception ex) {
                EnigmaticLegacy.INTERNAL_LOGGER.error("收集 @ConfigurableItem 字段失败: {}.{}", entry.className, entry.fieldName, ex);
            }
        }
        return map;
    }

    private static synchronized void ensureScanned(String modid) {
        if (cachedSubscribeConfigs != null && cachedConfigurableItems != null) {
            return;
        }
        List<SubscribeConfigEntry> subscribeList = new ArrayList<>();
        List<ConfigurableItemEntry> itemList = new ArrayList<>();

        ModContainer container = FabricLoader.getInstance().getModContainer(modid).orElse(null);
        if (container != null) {
            for (Path root : container.getRootPaths()) {
                Path aizistralDir = root.resolve("com/aizistral");
                if (!Files.exists(aizistralDir)) {
                    continue;
                }
                try (Stream<Path> walk = Files.walk(aizistralDir)) {
                    walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".class"))
                            .forEach(p -> scanClassFile(p, subscribeList, itemList));
                } catch (IOException ex) {
                    EnigmaticLegacy.INTERNAL_LOGGER.error("扫描注解类路径失败: {}", aizistralDir, ex);
                }
            }
        }

        // 保持确定性排序，避免配置文件键顺序抖动
        subscribeList.sort(Comparator.comparing((SubscribeConfigEntry e) -> e.className).thenComparing(e -> e.methodName));
        itemList.sort(Comparator.comparing((ConfigurableItemEntry e) -> e.className).thenComparing(e -> e.fieldName));
        cachedSubscribeConfigs = List.copyOf(subscribeList);
        cachedConfigurableItems = List.copyOf(itemList);
    }

    private static void scanClassFile(Path classFile, List<SubscribeConfigEntry> subscribeList, List<ConfigurableItemEntry> itemList) {
        try (InputStream in = Files.newInputStream(classFile)) {
            ClassReader reader = new ClassReader(in);
            reader.accept(new ClassVisitor(Opcodes.ASM9) {
                private String className;

                @Override
                public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                    this.className = name.replace('/', '.');
                }

                @Override
                public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
                    return new FieldVisitor(Opcodes.ASM9) {
                        @Override
                        public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                            if (CONFIGURABLE_ITEM_DESC.equals(desc)) {
                                return new AnnotationVisitor(Opcodes.ASM9) {
                                    private String displayName = "";

                                    @Override
                                    public void visit(String attrName, Object attrValue) {
                                        if ("value".equals(attrName) && attrValue instanceof String str) {
                                            this.displayName = str;
                                        }
                                    }

                                    @Override
                                    public void visitEnd() {
                                        itemList.add(new ConfigurableItemEntry(className, name, this.displayName));
                                    }
                                };
                            }
                            return null;
                        }
                    };
                }

                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override
                        public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                            if (SUBSCRIBE_CONFIG_DESC.equals(desc)) {
                                return new AnnotationVisitor(Opcodes.ASM9) {
                                    private boolean receiveClient = SubscribeConfig.defaultReceiveClient;

                                    @Override
                                    public void visit(String attrName, Object attrValue) {
                                        if ("receiveClient".equals(attrName) && attrValue instanceof Boolean flag) {
                                            this.receiveClient = flag;
                                        }
                                    }

                                    @Override
                                    public void visitEnd() {
                                        subscribeList.add(new SubscribeConfigEntry(className, name, this.receiveClient));
                                    }
                                };
                            }
                            return null;
                        }
                    };
                }
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        } catch (Exception ex) {
            EnigmaticLegacy.INTERNAL_LOGGER.warn("读取类字节码扫描注解失败: {}", classFile, ex);
        }
    }

    private record SubscribeConfigEntry(String className, String methodName, boolean receiveClient) {
    }

    private record ConfigurableItemEntry(String className, String fieldName, String displayName) {
    }
}
