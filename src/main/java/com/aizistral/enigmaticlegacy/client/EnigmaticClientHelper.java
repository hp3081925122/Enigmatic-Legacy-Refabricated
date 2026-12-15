package com.aizistral.enigmaticlegacy.client;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.gui.GUIUtils;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.items.EnigmaticAmulet;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * 仅限客户端调用的渲染、文本折行、存档列表状态、冠名牌绘制、Tooltip 配色及物品模型属性注册辅助类。
 */
@Environment(EnvType.CLIENT)
public final class EnigmaticClientHelper {
    private static final ThreadLocal<Deque<ItemStack>> TOOLTIP_STACKS = ThreadLocal.withInitial(ArrayDeque::new);

    private EnigmaticClientHelper() {
    }

    public static void pushTooltipStack(@Nullable ItemStack stack) {
        TOOLTIP_STACKS.get().push(stack == null ? ItemStack.EMPTY : stack);
    }

    public static void popTooltipStack() {
        Deque<ItemStack> deque = TOOLTIP_STACKS.get();
        if (!deque.isEmpty()) {
            deque.pop();
        }
    }

    @Nullable
    public static ItemStack peekTooltipStack() {
        Deque<ItemStack> deque = TOOLTIP_STACKS.get();
        return deque.isEmpty() ? null : deque.peek();
    }

    /**
     * 按上游配色规范绘制模组物品 Tooltip 的自定义暗底/猩红/宇宙紫边框。
     */
    public static boolean renderCustomTooltipBackground(GuiGraphics graphics, int mouseX, int mouseY,
                                                       int width, int height, int z) {
        ItemStack stack = peekTooltipStack();
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!EnigmaticLegacy.MODID.equals(itemId.getNamespace())) {
            return false;
        }

        int background = GUIUtils.DEFAULT_BACKGROUND_COLOR;
        int borderStart = GUIUtils.DEFAULT_BORDER_COLOR_START;
        int borderEnd = GUIUtils.DEFAULT_BORDER_COLOR_END;

        if (stack.getItem() instanceof ICursed || stack.getItem() instanceof CursedRing) {
            background = 0xF7101010;
            borderStart = 0x50FF0C00;
            borderEnd = borderStart;
        } else if (stack.getItem() == EnigmaticItems.COSMIC_SCROLL) {
            background = 0xF0100010;
            borderStart = 0xB0A800A8;
            borderEnd = (borderStart & 0x3E3E3E) >> 1 | borderStart & 0xFF000000;
        }

        int x = mouseX - 3;
        int y = mouseY - 3;
        int w = width + 6;
        int h = height + 6;

        graphics.fill(x, y - 1, x + w, y, z, background);
        graphics.fill(x, y + h, x + w, y + h + 1, z, background);
        graphics.fill(x, y, x + w, y + h, z, background);
        graphics.fill(x - 1, y, x, y + h, z, background);
        graphics.fill(x + w, y, x + w + 1, y + h, z, background);

        int fy = y + 1;
        graphics.fillGradient(x, fy, x + 1, fy + h - 2, z, borderStart, borderEnd);
        graphics.fillGradient(x + w - 1, fy, x + w, fy + h - 2, z, borderStart, borderEnd);
        graphics.fill(x, fy - 1, x + w, fy, z, borderStart);
        graphics.fill(x, fy - 1 + h - 1, x + w, fy + h - 1, z, borderEnd);
        return true;
    }

    public static String[] wrapString(String string, Font font, int width) {
        var list = font.getSplitter().splitLines(string, width, Style.EMPTY);
        String[] lines = new String[list.size()];
        for (int i = 0; i < lines.length; i++) {
            FormattedText text = list.get(i);
            lines[i] = text.getString();
        }
        return lines;
    }

    public static int greatestWidth(Font font, String[] lines) {
        return Arrays.stream(lines).mapToInt(font::width).reduce((a, b) -> a > b ? a : b).orElse(0);
    }

    public static void renderInsigniaNameplate(Entity entity, Component name, PoseStack stack, MultiBufferSource buffer,
                                               int packedLight, EntityRenderDispatcher entityRenderDispatcher, Font font) {
        double distSq = entityRenderDispatcher.distanceToSqr(entity);

        if (distSq <= 4096.0D) {
            boolean render = font.width(name) > 0;
            boolean override = false;

            Player localPlayer = Minecraft.getInstance().player;
            if (!render && entity != localPlayer && EnigmaticItems.INSIGNIA.canSeeTrueName(localPlayer)) {
                name = entity.getDisplayName();
                render = override = true;
            }

            boolean flag = !entity.isDiscrete();
            float heightOffset = entity.getBbHeight() + 0.5F;
            int y = 0;
            stack.pushPose();
            stack.translate(0.0D, heightOffset, 0.0D);
            stack.mulPose(entityRenderDispatcher.cameraOrientation());
            stack.scale(-0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = stack.last().pose();
            float opacity = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
            int bgColor = (int) (opacity * 255.0F) << 24;
            float xOffset = -font.width(name) / 2.0F;

            if (render) {
                font.drawInBatch(name, xOffset, y, 553648127, false, matrix4f, buffer,
                        flag ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, bgColor, packedLight);
                if (flag) {
                    font.drawInBatch(name, xOffset, y, -1, false, matrix4f, buffer, Font.DisplayMode.NORMAL, 0, packedLight);
                }
            }

            if (!override && entity != localPlayer && EnigmaticItems.INSIGNIA.canSeeTrueName(localPlayer)) {
                stack.pushPose();
                name = Component.literal("(" + entity.getDisplayName().getString() + ")");
                xOffset = -font.width(name) / 2.0F;

                float scale = 0.4F;
                int offset = (int) (-10 * (1.0F / scale));
                stack.scale(scale, scale, scale);
                matrix4f = stack.last().pose();

                font.drawInBatch(name, xOffset, y - offset, 553648127, false, matrix4f, buffer,
                        flag ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, bgColor, packedLight);
                if (flag) {
                    font.drawInBatch(name, xOffset, y - offset, -1, false, matrix4f, buffer,
                            Font.DisplayMode.NORMAL, 0, packedLight);
                }
                stack.popPose();
            }

            stack.popPose();
        }
    }

    public static File getSaveFolder(LevelSummary summary) {
        LevelStorageSource levels = Minecraft.getInstance().getLevelSource();
        return new File(levels.getBaseDir().toFile(), summary.getLevelId());
    }

    public static Component getAltInfo(LevelSummary summary) {
        Component info = summary.getInfo();
        File world = getSaveFolder(summary);
        boolean fractured = SuperpositionHandler.isWorldFractured(world);

        if (summary.getGameMode() == GameType.SURVIVAL || fractured) {
            String key = "gameMode.enigmaticlegacy.";

            if (fractured) {
                key += "fractured";
            } else if (SuperpositionHandler.isWorldCursed(world)) {
                key += "cursed";
                if (summary.isHardcore()) {
                    key += "Hardcore";
                }
            } else {
                return info;
            }

            MutableComponent tcn = Component.translatable(key);
            tcn.withStyle(info.getStyle());

            if (info instanceof MutableComponent mutable) {
                if (mutable.getContents() instanceof TranslatableContents) {
                    info.getSiblings().forEach(tcn::append);
                } else if (mutable.getContents() instanceof PlainTextContents) {
                    for (int i = 1; i < info.getSiblings().size(); i++) {
                        tcn.append(info.getSiblings().get(i));
                    }
                }
            }

            return tcn;
        }

        return info;
    }

    /**
     * 为神秘护符、全视之眼与灵魂罗盘注册 1.21.1 客户端物品模型谓词。
     */
    public static void registerItemVariants() {
        ItemProperties.register(EnigmaticItems.ENIGMATIC_AMULET, EnigmaticLegacy.id("enigmatic_amulet_color"),
                (stack, world, entity, seed) -> ItemNBTHelper.getFloat(stack, EnigmaticAmulet.amuletColorTag, 0F));

        ItemProperties.register(EnigmaticItems.ENIGMATIC_EYE, EnigmaticLegacy.id("enigmatic_eye_activated"),
                (stack, world, entity, seed) -> {
                    if (!EnigmaticItems.ENIGMATIC_EYE.isDormant(stack)) {
                        return 1F;
                    }
                    int animTicks = ItemNBTHelper.getInt(stack, "ActivationAnimation", -1);
                    if (animTicks > -1) {
                        return animTicks > 2 ? 0.4F : 0.8F;
                    }
                    return 0F;
                });

        final CompassWobble wobble = new CompassWobble(0.1D);
        final CompassWobble wobbleRandom = new CompassWobble(0.6D);

        EnigmaticItems.SOUL_COMPASS.setOnCrystalChangedCallback(() -> {
            if (EnigmaticItems.SOUL_COMPASS.getNearestCrystal() != null) {
                wobble.rotation = 1.0D;
                wobble.deltaRotation = 0.3D;
            } else {
                wobble.rotation = wobbleRandom.rotation;
                wobble.deltaRotation = wobbleRandom.deltaRotation;
            }
        });

        ItemProperties.register(EnigmaticItems.SOUL_COMPASS, ResourceLocation.withDefaultNamespace("angle"),
                new ClampedItemPropertyFunction() {
                    @Override
                    public float unclampedCall(ItemStack stack, @Nullable ClientLevel level,
                                               @Nullable LivingEntity living, int seed) {
                        Entity entity = living != null ? living : stack.getEntityRepresentation();
                        if (entity == null) {
                            return 0.0F;
                        }

                        if (level == null && entity.level() instanceof ClientLevel clientLevel) {
                            level = clientLevel;
                        }
                        if (level == null) {
                            return 0.0F;
                        }

                        BlockPos target = EnigmaticItems.SOUL_COMPASS.getNearestCrystal();
                        long gameTime = level.getGameTime();

                        if (target != null && !(entity.position().distanceToSqr(
                                target.getX() + 0.5D, entity.position().y(), target.getZ() + 0.5D) < 1.0E-5F)) {
                            boolean isLocalPlayer = living instanceof Player player && player.isLocalPlayer();
                            if (!isLocalPlayer) {
                                return this.randomAngle(gameTime, seed);
                            }

                            Player player = (Player) living;
                            double bodyRotation = living.getYRot();

                            if (!SuperpositionHandler.isTheCursedOne(player)
                                    || !SuperpositionHandler.hasExactStack(player, stack)
                                    || level.getBiome(living.blockPosition()).is(Biomes.SOUL_SAND_VALLEY)) {
                                return this.randomAngle(gameTime, seed);
                            }

                            bodyRotation = Mth.positiveModulo(bodyRotation / 360.0D, 1.0D);
                            Vec3 center = Vec3.atCenterOf(target);
                            double angle = Math.atan2(center.z() - entity.getZ(), center.x() - entity.getX()) / ((float) Math.PI * 2F);

                            if (wobble.shouldUpdate(gameTime)) {
                                wobble.update(gameTime, 0.5D - (bodyRotation - 0.25D));
                            }

                            return Mth.positiveModulo((float) (angle + wobble.rotation), 1.0F);
                        } else {
                            return this.randomAngle(gameTime, seed);
                        }
                    }

                    private float randomAngle(long gameTime, int seed) {
                        if (wobbleRandom.shouldUpdate(gameTime)) {
                            wobbleRandom.update(gameTime, Math.random());
                        }
                        double angle = wobbleRandom.rotation + (seed * 1327217883) / 2.14748365E9F;
                        return Mth.positiveModulo((float) angle, 1.0F);
                    }
                });
    }

    private static class CompassWobble {
        final double needleMobility;
        double rotation;
        double deltaRotation;
        private long lastUpdateTick;

        CompassWobble(double needleMobility) {
            this.needleMobility = needleMobility;
        }

        boolean shouldUpdate(long gameTime) {
            return this.lastUpdateTick != gameTime;
        }

        void update(long gameTime, double wobbleAmount) {
            this.lastUpdateTick = gameTime;
            double diff = wobbleAmount - this.rotation;
            diff = Mth.positiveModulo(diff + 0.5D, 1.0D) - 0.5D;
            this.deltaRotation += diff * this.needleMobility;
            this.deltaRotation *= 0.8D;
            this.rotation = Mth.positiveModulo(this.rotation + this.deltaRotation, 1.0D);
        }
    }
}
