package com.aizistral.enigmaticlegacy.client.renderers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.EnigmaticClientHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import javax.annotation.Nonnull;

/**
 * 威严之翼（神秘鞘翅）生物背饰渲染层：无论装备在胸甲槽或饰品背饰槽均完整绘制鞘翅模型与附魔光效。
 */
@Environment(EnvType.CLIENT)
public class EnigmaticElytraLayer<S extends HumanoidRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    private static final Identifier TEXTURE = EnigmaticLegacy.id("textures/models/misc/elytra.png");
    private final ElytraModel elytraModel;
    private final ElytraModel elytraBabyModel;

    public EnigmaticElytraLayer(RenderLayerParent<S, M> layerParent, EntityModelSet modelSet) {
        super(layerParent);
        this.elytraModel = new ElytraModel(modelSet.bakeLayer(ModelLayers.ELYTRA));
        this.elytraBabyModel = new ElytraModel(modelSet.bakeLayer(ModelLayers.ELYTRA_BABY));
    }

    @Override
    public void submit(@Nonnull PoseStack poseStack, @Nonnull SubmitNodeCollector nodeCollector,
                       int packedLight, S state, float yRot, float xRot) {
        if (!state.getDataOrDefault(EnigmaticClientHelper.HAS_ENIGMATIC_ELYTRA, false)) {
            return;
        }

        ElytraModel model = state.isBaby ? this.elytraBabyModel : this.elytraModel;
        boolean hasFoil = state.getDataOrDefault(EnigmaticClientHelper.ENIGMATIC_ELYTRA_FOIL, false);

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);

        nodeCollector.submitModel(
                model,
                state,
                poseStack,
                RenderTypes.armorCutoutNoCull(TEXTURE),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                state.outlineColor,
                null
        );

        if (hasFoil) {
            nodeCollector.order(1).submitModel(
                    model,
                    state,
                    poseStack,
                    RenderTypes.armorEntityGlint(),
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    -1,
                    null,
                    state.outlineColor,
                    null
            );
        }

        poseStack.popPose();
    }
}
