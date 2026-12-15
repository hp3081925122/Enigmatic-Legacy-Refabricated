package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.ForbiddenFruit;
import com.aizistral.enigmaticlegacy.items.OceanStone;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端 HUD 覆盖 Mixin：
 * 1) 炽焰核心火焰免疫条替代经验条；
 * 2) 海洋石/虚空珍珠/魔方屏蔽氧气气泡条；
 * 3) 禁忌果实屏蔽或替换为黄金饱食度空槽栏。
 */
@Mixin(Gui.class)
public class MixinGui {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private int tickCount;

    @Unique
    private boolean enigmatic$shouldShowFireBar() {
        Player player = this.minecraft.player;
        if (player == null) {
            return false;
        }
        TransientPlayerData data = TransientPlayerData.get(player);
        return data.getFireImmunityTimer() > 0 && SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE);
    }

    @Redirect(method = "extractHotbarAndDecorations",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"))
    private void onExtractContextualBarBackground(ContextualBarRenderer renderer, GuiGraphicsExtractor graphics,
                                                  DeltaTracker deltaTracker) {
        if (!this.enigmatic$shouldShowFireBar()) {
            renderer.extractBackground(graphics, deltaTracker);
            return;
        }

        Player player = this.minecraft.player;
        TransientPlayerData data = TransientPlayerData.get(player);
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float barFiller = data.getFireImmunityFraction(partialTick);

        int x = renderer.left(this.minecraft.getWindow());
        int topY = graphics.guiHeight() - 32 + 3;
        int fillWidth = (int) (barFiller * 183.0F);
        graphics.blit(RenderPipelines.GUI_TEXTURED, EnigmaticEventHandler.FIREBAR_LOCATION,
                x, topY, 0.0F, 0.0F, 182, 5, 256, 256);
        if (fillWidth > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, EnigmaticEventHandler.FIREBAR_LOCATION,
                    x, topY, 0.0F, 5.0F, fillWidth, 5, 256, 256);
        }

        String title = I18n.get("gui.enigmaticlegacy.blazing_core_bar_title");
        int titleX = (graphics.guiWidth() - this.minecraft.font.width(title)) / 2;
        int titleY = graphics.guiHeight() - 31 - 4;

        try {
            titleX += Integer.parseInt(I18n.get("gui.enigmaticlegacy.blazing_core_bar_offsetX"));
            titleY += Integer.parseInt(I18n.get("gui.enigmaticlegacy.blazing_core_bar_offsetY"));
        } catch (Exception ex) {
            // 未自定义偏移量时沿用默认居中坐标
        }

        int boundaryColor = 0xFF000000 | 5832704;
        int textColor = 0xFF000000 | 16770638;
        graphics.text(this.minecraft.font, title, titleX + 1, titleY, boundaryColor, false);
        graphics.text(this.minecraft.font, title, titleX - 1, titleY, boundaryColor, false);
        graphics.text(this.minecraft.font, title, titleX, titleY + 1, boundaryColor, false);
        graphics.text(this.minecraft.font, title, titleX, titleY - 1, boundaryColor, false);
        graphics.text(this.minecraft.font, title, titleX, titleY, textColor, false);
    }

    @Redirect(method = "extractHotbarAndDecorations",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"))
    private void onExtractExperienceLevel(GuiGraphicsExtractor graphics, Font font, int level) {
        if (this.enigmatic$shouldShowFireBar()) {
            return;
        }
        ContextualBarRenderer.extractExperienceLevel(graphics, font, level);
    }

    @Redirect(method = "extractAirBubbles",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean onIsEyeInWaterForAirBar(Player player, TagKey<Fluid> tag) {
        if (shouldHideOxygenBar(player)) {
            return false;
        }
        return player.isEyeInFluid(tag);
    }

    @Redirect(method = "extractAirBubbles",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAirSupply()I"))
    private int onGetAirSupplyForAirBar(Player player) {
        if (shouldHideOxygenBar(player)) {
            return player.getMaxAirSupply();
        }
        return player.getAirSupply();
    }

    @Unique
    private static boolean shouldHideOxygenBar(Player player) {
        return OceanStone.preventOxygenBarRender.getValue()
                && (SuperpositionHandler.hasCurio(player, EnigmaticItems.OCEAN_STONE)
                || SuperpositionHandler.hasCurio(player, EnigmaticItems.VOID_PEARL)
                || SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE));
    }

    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    private void onExtractFood(GuiGraphicsExtractor graphics, Player player, int y, int x, CallbackInfo info) {
        if (!EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
            return;
        }

        if (!ForbiddenFruit.renderHungerBar.getValue()) {
            info.cancel();
            return;
        }

        if (player.isCreative() || player.isSpectator() || !ForbiddenFruit.replaceHungerBar.getValue()) {
            return;
        }

        info.cancel();

        FoodData stats = player.getFoodData();
        int foodLevel = stats.getFoodLevel();

        for (int i = 0; i < 10; ++i) {
            int iconX = x - i * 8 - 9;
            int iconY = y;

            if (stats.getSaturationLevel() <= 0.0F && this.tickCount % (foodLevel * 3 + 1) == 0) {
                iconY = y + (EnigmaticEventHandler.THEY_SEE_ME_ROLLIN.nextInt(3) - 1);
            }

            graphics.blit(RenderPipelines.GUI_TEXTURED, EnigmaticEventHandler.ICONS_LOCATION,
                    iconX, iconY, 0.0F, 0.0F, 9, 9, 256, 256);
        }
    }
}
