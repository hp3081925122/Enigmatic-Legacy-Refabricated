package com.aizistral.enigmaticlegacy.client;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.gui.GUIUtils;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemNBTHelper;
import com.aizistral.enigmaticlegacy.helpers.PotionHelper;
import com.aizistral.enigmaticlegacy.items.CursedRing;
import com.aizistral.enigmaticlegacy.items.EnigmaticAmulet;
import com.aizistral.enigmaticlegacy.proxy.ClientProxy;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * 仅限客户端调用的渲染状态键、文本折行、存档列表状态、冠名牌绘制、Tooltip 配色及物品模型属性/染色源注册辅助类。
 */
@Environment(EnvType.CLIENT)
public final class EnigmaticClientHelper {
    public static final RenderStateDataKey<Boolean> HAS_ENIGMATIC_ELYTRA =
            RenderStateDataKey.create(() -> "enigmaticlegacy:has_enigmatic_elytra");
    public static final RenderStateDataKey<Boolean> ENIGMATIC_ELYTRA_FOIL =
            RenderStateDataKey.create(() -> "enigmaticlegacy:enigmatic_elytra_foil");
    public static final RenderStateDataKey<Boolean> HAS_ETHERIUM_SHIELD =
            RenderStateDataKey.create(() -> "enigmaticlegacy:has_etherium_shield");
    public static final RenderStateDataKey<Component> INSIGNIA_CUSTOM_NAME =
            RenderStateDataKey.create(() -> "enigmaticlegacy:insignia_custom_name");
    public static final RenderStateDataKey<Component> INSIGNIA_TRUE_NAME =
            RenderStateDataKey.create(() -> "enigmaticlegacy:insignia_true_name");
    public static final RenderStateDataKey<Boolean> INSIGNIA_IS_LOCAL_PLAYER =
            RenderStateDataKey.create(() -> "enigmaticlegacy:insignia_is_local_player");

    private static final ThreadLocal<Deque<ItemStack>> TOOLTIP_STACKS = ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<ItemStack> PENDING_TOOLTIP_STACK = ThreadLocal.withInitial(() -> ItemStack.EMPTY);

    private static final CompassWobble SOUL_COMPASS_WOBBLE = new CompassWobble(0.1D);
    private static final CompassWobble SOUL_COMPASS_WOBBLE_RANDOM = new CompassWobble(0.6D);

    private EnigmaticClientHelper() {
    }

    public static void setPendingTooltipStack(@Nullable ItemStack stack) {
        PENDING_TOOLTIP_STACK.set(stack == null ? ItemStack.EMPTY : stack);
    }

    public static ItemStack consumePendingTooltipStack() {
        ItemStack stack = PENDING_TOOLTIP_STACK.get();
        PENDING_TOOLTIP_STACK.set(ItemStack.EMPTY);
        return stack;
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
    public static boolean renderCustomTooltipBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                       int width, int height) {
        ItemStack stack = peekTooltipStack();
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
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

        graphics.fill(x, y - 1, x + w, y, background);
        graphics.fill(x, y + h, x + w, y + h + 1, background);
        graphics.fill(x, y, x + w, y + h, background);
        graphics.fill(x - 1, y, x, y + h, background);
        graphics.fill(x + w, y, x + w + 1, y + h, background);

        int fy = y + 1;
        graphics.fillGradient(x, fy, x + 1, fy + h - 2, borderStart, borderEnd);
        graphics.fillGradient(x + w - 1, fy, x + w, fy + h - 2, borderStart, borderEnd);
        graphics.fill(x, fy - 1, x + w, fy, borderStart);
        graphics.fill(x, fy - 1 + h - 1, x + w, fy + h - 1, borderEnd);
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

    /**
     * 通过 26.1.2 SubmitNodeCollector 提交佩戴建筑师徽章玩家的自定义头衔与真名副标。
     */
    public static void submitInsigniaNameplate(EntityRenderState state, Component customName, PoseStack stack,
                                               SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState,
                                               Font font) {
        if (state.distanceToCameraSq > 4096.0D) {
            return;
        }

        Vec3 attachment = state.nameTagAttachment;
        if (attachment == null) {
            attachment = new Vec3(0.0D, state.boundingBoxHeight + 0.5F, 0.0D);
        }

        boolean notDiscrete = !state.isDiscrete;
        boolean isLocalPlayer = state.getDataOrDefault(INSIGNIA_IS_LOCAL_PLAYER, false);
        Component trueName = state.getData(INSIGNIA_TRUE_NAME);
        Player localPlayer = Minecraft.getInstance().player;
        boolean canSeeTrueName = !isLocalPlayer && trueName != null
                && localPlayer != null && EnigmaticItems.INSIGNIA.canSeeTrueName(localPlayer);

        Component displayName = customName;
        boolean render = font.width(displayName) > 0;
        boolean override = false;

        if (!render && canSeeTrueName) {
            displayName = trueName;
            render = true;
            override = true;
        }

        if (render) {
            nodeCollector.submitNameTag(
                    stack,
                    attachment,
                    0,
                    displayName,
                    notDiscrete,
                    state.lightCoords,
                    state.distanceToCameraSq,
                    cameraRenderState
            );
        }

        if (!override && canSeeTrueName) {
            Component subtitle = Component.literal("(" + trueName.getString() + ")");
            float opacity = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
            int bgColor = (int) (opacity * 255.0F) << 24;
            float xOffset = -font.width(subtitle) / 2.0F;
            float subScale = 0.4F;
            int offset = (int) (-10 * (1.0F / subScale));

            stack.pushPose();
            stack.translate(attachment.x, attachment.y + 0.5D, attachment.z);
            stack.mulPose(cameraRenderState.orientation);
            stack.scale(0.025F * subScale, -0.025F * subScale, 0.025F * subScale);

            nodeCollector.submitText(
                    stack,
                    xOffset,
                    -offset,
                    subtitle.getVisualOrderText(),
                    false,
                    notDiscrete ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL,
                    state.lightCoords,
                    553648127,
                    bgColor,
                    0
            );
            if (notDiscrete) {
                nodeCollector.submitText(
                        stack,
                        xOffset,
                        -offset,
                        subtitle.getVisualOrderText(),
                        false,
                        Font.DisplayMode.NORMAL,
                        state.lightCoords,
                        -1,
                        0,
                        0
                );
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
     * 注册 26.1.2 数据驱动物品染色源与动态模型数值属性（药水染色、神秘护符颜色、全视之眼激活、灵魂罗盘指向、无限之书开合）。
     */
    public static void registerItemVariants() {
        ItemTintSources.ID_MAPPER.put(EnigmaticLegacy.id("enigmatic_potion"), EnigmaticPotionTintSource.MAP_CODEC);

        RangeSelectItemModelProperties.ID_MAPPER.put(
                EnigmaticLegacy.id("enigmatic_amulet_color"), EnigmaticAmuletColorProperty.MAP_CODEC);
        RangeSelectItemModelProperties.ID_MAPPER.put(
                EnigmaticLegacy.id("enigmatic_eye_activated"), EnigmaticEyeActivatedProperty.MAP_CODEC);
        RangeSelectItemModelProperties.ID_MAPPER.put(
                EnigmaticLegacy.id("soul_compass_angle"), SoulCompassAngleProperty.MAP_CODEC);
        RangeSelectItemModelProperties.ID_MAPPER.put(
                EnigmaticLegacy.id("the_infinitum_open"), TheInfinitumOpenProperty.MAP_CODEC);

        EnigmaticItems.SOUL_COMPASS.setOnCrystalChangedCallback(() -> {
            if (EnigmaticItems.SOUL_COMPASS.getNearestCrystal() != null) {
                SOUL_COMPASS_WOBBLE.rotation = 1.0D;
                SOUL_COMPASS_WOBBLE.deltaRotation = 0.3D;
            } else {
                SOUL_COMPASS_WOBBLE.rotation = SOUL_COMPASS_WOBBLE_RANDOM.rotation;
                SOUL_COMPASS_WOBBLE.deltaRotation = SOUL_COMPASS_WOBBLE_RANDOM.deltaRotation;
            }
        });
    }

    /**
     * 终极/通用药水物品染色源：优先读取高级药水自定义色值，否则回退至原版 PotionContents 色值。
     */
    public record EnigmaticPotionTintSource() implements ItemTintSource {
        public static final MapCodec<EnigmaticPotionTintSource> MAP_CODEC =
                MapCodec.unit(new EnigmaticPotionTintSource());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
            if (PotionHelper.isAdvancedPotion(stack)) {
                return ARGB.opaque(PotionHelper.getColor(stack));
            }
            return ARGB.opaque(stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor());
        }

        @Override
        public MapCodec<EnigmaticPotionTintSource> type() {
            return MAP_CODEC;
        }
    }

    /**
     * 神秘护符颜色数值属性（0.1 ~ 0.7）。
     */
    public record EnigmaticAmuletColorProperty() implements RangeSelectItemModelProperty {
        public static final MapCodec<EnigmaticAmuletColorProperty> MAP_CODEC =
                MapCodec.unit(new EnigmaticAmuletColorProperty());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return ItemNBTHelper.getFloat(stack, EnigmaticAmulet.amuletColorTag, 0F);
        }

        @Override
        public MapCodec<EnigmaticAmuletColorProperty> type() {
            return MAP_CODEC;
        }
    }

    /**
     * 全视之眼休眠/唤醒动画与激活状态属性（0.0 / 0.4 / 0.8 / 1.0）。
     */
    public record EnigmaticEyeActivatedProperty() implements RangeSelectItemModelProperty {
        public static final MapCodec<EnigmaticEyeActivatedProperty> MAP_CODEC =
                MapCodec.unit(new EnigmaticEyeActivatedProperty());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            if (!EnigmaticItems.ENIGMATIC_EYE.isDormant(stack)) {
                return 1F;
            }
            int animTicks = ItemNBTHelper.getInt(stack, "ActivationAnimation", -1);
            if (animTicks > -1) {
                return animTicks > 2 ? 0.4F : 0.8F;
            }
            return 0F;
        }

        @Override
        public MapCodec<EnigmaticEyeActivatedProperty> type() {
            return MAP_CODEC;
        }
    }

    /**
     * 无限之书动态开合动画属性（0.0 / 0.5 / 1.0）。
     */
    public record TheInfinitumOpenProperty() implements RangeSelectItemModelProperty {
        public static final MapCodec<TheInfinitumOpenProperty> MAP_CODEC =
                MapCodec.unit(new TheInfinitumOpenProperty());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            if (EnigmaticLegacy.PROXY instanceof ClientProxy clientProxy) {
                LivingEntity living = owner != null ? owner.asLivingEntity() : null;
                return clientProxy.getInfinitumAnimValue(stack, living);
            }
            return 0F;
        }

        @Override
        public MapCodec<TheInfinitumOpenProperty> type() {
            return MAP_CODEC;
        }
    }

    /**
     * 灵魂罗盘指针角度属性（含最近灵魂水晶锁定与灵魂沙峡谷/非诅咒者随机晃动物理）。
     */
    public record SoulCompassAngleProperty() implements RangeSelectItemModelProperty {
        public static final MapCodec<SoulCompassAngleProperty> MAP_CODEC =
                MapCodec.unit(new SoulCompassAngleProperty());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            if (owner == null) {
                return 0.0F;
            }
            if (level == null && owner.level() instanceof ClientLevel clientLevel) {
                level = clientLevel;
            }
            if (level == null) {
                return 0.0F;
            }

            LivingEntity living = owner.asLivingEntity();
            Vec3 ownerPos = owner.position();
            BlockPos target = EnigmaticItems.SOUL_COMPASS.getNearestCrystal();
            long gameTime = level.getGameTime();

            if (target != null && !(ownerPos.distanceToSqr(
                    target.getX() + 0.5D, ownerPos.y(), target.getZ() + 0.5D) < 1.0E-5F)) {
                boolean isLocalPlayer = living instanceof Player player && player.isLocalPlayer();
                if (!isLocalPlayer) {
                    return randomAngle(gameTime, seed);
                }

                Player player = (Player) living;
                double bodyRotation = living.getYRot();

                if (!SuperpositionHandler.isTheCursedOne(player)
                        || !SuperpositionHandler.hasExactStack(player, stack)
                        || level.getBiome(living.blockPosition()).is(Biomes.SOUL_SAND_VALLEY)) {
                    return randomAngle(gameTime, seed);
                }

                bodyRotation = Mth.positiveModulo(bodyRotation / 360.0D, 1.0D);
                Vec3 center = Vec3.atCenterOf(target);
                double angle = Math.atan2(center.z() - ownerPos.z(), center.x() - ownerPos.x()) / ((float) Math.PI * 2F);

                if (SOUL_COMPASS_WOBBLE.shouldUpdate(gameTime)) {
                    SOUL_COMPASS_WOBBLE.update(gameTime, 0.5D - (bodyRotation - 0.25D));
                }

                return Mth.positiveModulo((float) (angle + SOUL_COMPASS_WOBBLE.rotation), 1.0F);
            } else {
                return randomAngle(gameTime, seed);
            }
        }

        private static float randomAngle(long gameTime, int seed) {
            if (SOUL_COMPASS_WOBBLE_RANDOM.shouldUpdate(gameTime)) {
                SOUL_COMPASS_WOBBLE_RANDOM.update(gameTime, Math.random());
            }
            double angle = SOUL_COMPASS_WOBBLE_RANDOM.rotation + (seed * 1327217883) / 2.14748365E9F;
            return Mth.positiveModulo((float) angle, 1.0F);
        }

        @Override
        public MapCodec<SoulCompassAngleProperty> type() {
            return MAP_CODEC;
        }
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
