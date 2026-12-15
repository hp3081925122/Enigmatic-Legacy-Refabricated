package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.ForbiddenFruit;
import com.aizistral.enigmaticlegacy.items.OceanStone;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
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

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void onRenderExperienceBar(GuiGraphics graphics, int x, CallbackInfo info) {
        Player player = this.minecraft.player;
        if (player == null) {
            return;
        }
        TransientPlayerData data = TransientPlayerData.get(player);
        if (data.getFireImmunityTimer() <= 0 || !SuperpositionHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE)) {
            return;
        }

        float partialTick = this.minecraft.getFrameTime();
        float barFiller = data.getFireImmunityFraction(partialTick);
        info.cancel();

        RenderSystem.setShaderTexture(0, EnigmaticEventHandler.FIREBAR_LOCATION);
        int fillWidth = (int) (barFiller * 183.0F);
        int topY = graphics.guiHeight() - 32 + 3;
        graphics.blit(EnigmaticEventHandler.FIREBAR_LOCATION, x, topY, 0, 0, 182, 5, 256, 256);
        if (fillWidth > 0) {
            graphics.blit(EnigmaticEventHandler.FIREBAR_LOCATION, x, topY, 0, 5, fillWidth, 5, 256, 256);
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

        int boundaryColor = 5832704;
        graphics.drawString(this.minecraft.font, title, titleX + 1, titleY, boundaryColor, false);
        graphics.drawString(this.minecraft.font, title, titleX - 1, titleY, boundaryColor, false);
        graphics.drawString(this.minecraft.font, title, titleX, titleY + 1, boundaryColor, false);
        graphics.drawString(this.minecraft.font, title, titleX, titleY - 1, boundaryColor, false);
        graphics.drawString(this.minecraft.font, title, titleX, titleY, 16770638, false);
    }

    @Redirect(method = "renderPlayerHealth",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean onIsEyeInWaterForAirBar(Player player, TagKey<Fluid> tag) {
        if (shouldHideOxygenBar(player)) {
            return false;
        }
        return player.isEyeInFluid(tag);
    }

    @Redirect(method = "renderPlayerHealth",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAirSupply()I"))
    private int onGetAirSupplyForAirBar(Player player) {
        if (shouldHideOxygenBar(player)) {
            return player.getMaxAirSupply();
        }
        return player.getAirSupply();
    }

    private static boolean shouldHideOxygenBar(Player player) {
        return OceanStone.preventOxygenBarRender.getValue()
                && (SuperpositionHandler.hasCurio(player, EnigmaticItems.OCEAN_STONE)
                || SuperpositionHandler.hasCurio(player, EnigmaticItems.VOID_PEARL)
                || SuperpositionHandler.hasCurio(player, EnigmaticItems.THE_CUBE));
    }

    @Redirect(
            method = "renderPlayerHealth",
            slice = @Slice(
                    from = @At(value = "CONSTANT", args = "stringValue=food"),
                    to = @At(value = "CONSTANT", args = "stringValue=air")
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"
            )
    )
    private void onRenderFoodBlit(GuiGraphics graphics, ResourceLocation texture, int x, int y,
                                  int uOffset, int vOffset, int width, int height) {
        Player player = this.minecraft.player;
        if (player == null || !EnigmaticItems.FORBIDDEN_FRUIT.haveConsumedFruit(player)) {
            graphics.blit(texture, x, y, uOffset, vOffset, width, height);
            return;
        }

        if (!ForbiddenFruit.renderHungerBar.getValue()) {
            return;
        }

        if (player.isCreative() || player.isSpectator() || !ForbiddenFruit.replaceHungerBar.getValue()) {
            graphics.blit(texture, x, y, uOffset, vOffset, width, height);
            return;
        }

        // 原版每次循环先绘制背景空槽（uOffset 为 16 或 133），替换为禁忌果实黄金空槽图标并跳过满/半饱食度图标
        if (vOffset == 27 && (uOffset == 16 || uOffset == 133)) {
            RenderSystem.enableBlend();
            graphics.blit(EnigmaticEventHandler.ICONS_LOCATION, x, y, 0, 0, 9, 9);
            RenderSystem.disableBlend();
        }
    }
}
