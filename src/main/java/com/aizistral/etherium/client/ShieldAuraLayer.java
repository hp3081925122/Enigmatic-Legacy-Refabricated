package com.aizistral.etherium.client;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/**
 * 以太护盾能量光环渲染层：在玩家佩戴全套以太盔甲且生命值低于阈值时绘制能量旋涡护罩。
 */
@Environment(EnvType.CLIENT)
public class ShieldAuraLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier WITHER_ARMOR =
            EnigmaticLegacy.id("textures/models/misc/ultimate_wither_armor.png");
    private static final int SHIELD_COLOR = ARGB.colorFromFloat(1.0F, 0.5F, 0.5F, 0.5F);
    private final PlayerModel witherModel;

    public ShieldAuraLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.witherModel = new PlayerModel(modelSet.bakeLayer(ModelLayers.PLAYER), false);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector nodeCollector, int packedLight,
                       AvatarRenderState state, float yRot, float xRot) {
        if (!state.getDataOrDefault(EnigmaticClientHelper.HAS_ETHERIUM_SHIELD, false)) {
            return;
        }

        float f = state.ageInTicks;
        float scale = 1.05F;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0.0F, -(scale - 1.0F) / 2.0F, 0.0F);

        nodeCollector.submitModel(
                this.witherModel,
                state,
                poseStack,
                RenderTypes.energySwirl(ShieldAuraLayer.getTextureLocation(),
                        ShieldAuraLayer.xOffset(f), f * 0.01F),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                SHIELD_COLOR,
                null,
                state.outlineColor,
                null
        );
        poseStack.popPose();
    }

    public static float xOffset(float ticks) {
        return Mth.cos(ticks * 0.02F) * 2.0F;
    }

    public static Identifier getTextureLocation() {
        return ShieldAuraLayer.WITHER_ARMOR;
    }

    protected PlayerModel model() {
        return this.witherModel;
    }
}
