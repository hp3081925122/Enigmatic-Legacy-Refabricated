package com.aizistral.enigmaticlegacy.client.renderers;

import com.aizistral.enigmaticlegacy.entities.UltimateWitherSkullEntity;
import com.aizistral.etherium.client.ShieldAuraLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.WitherSkullRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/**
 * 终极凋灵之首弹射物渲染器：绘制放大模型及双层终极凋灵能量护盾旋涡。
 */
@Environment(EnvType.CLIENT)
public class UltimateWitherSkullRenderer extends EntityRenderer<UltimateWitherSkullEntity, WitherSkullRenderState> {
    private static final Identifier WITHER_TEXTURES =
            Identifier.withDefaultNamespace("textures/entity/wither/wither.png");
    private static final int SHIELD_TINT = ARGB.colorFromFloat(1.0F, 0.5F, 0.5F, 0.5F);
    private final SkullModel skeletonHeadModel;

    public UltimateWitherSkullRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.skeletonHeadModel = new SkullModel(context.bakeLayer(ModelLayers.WITHER_SKULL));
    }

    @Override
    protected int getBlockLightLevel(UltimateWitherSkullEntity entityIn, BlockPos pos) {
        return 15;
    }

    @Override
    public WitherSkullRenderState createRenderState() {
        return new WitherSkullRenderState();
    }

    @Override
    public void extractRenderState(UltimateWitherSkullEntity entity, WitherSkullRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isDangerous = entity.isSkullInvulnerable();
        state.modelState.animationPos = 0.0F;
        state.modelState.yRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        state.modelState.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
    }

    @Override
    public void submit(WitherSkullRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector,
                       CameraRenderState cameraRenderState) {
        poseStack.pushPose();

        float inflate = state.isDangerous ? 1.4F : 1.0F;
        poseStack.scale(-inflate, -inflate, inflate);

        nodeCollector.submitModel(
                this.skeletonHeadModel,
                state.modelState,
                poseStack,
                this.skeletonHeadModel.renderType(WITHER_TEXTURES),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                state.outlineColor,
                null
        );
        poseStack.popPose();

        if (state.isDangerous) {
            float fullTicks = state.ageInTicks;
            this.submitShield(poseStack, nodeCollector, state, fullTicks, inflate + 0.1F, 1);
            this.submitShield(poseStack, nodeCollector, state, fullTicks, inflate + 0.2F, 2);
        }

        super.submit(state, poseStack, nodeCollector, cameraRenderState);
    }

    private void submitShield(PoseStack matrix, SubmitNodeCollector nodeCollector, WitherSkullRenderState state,
                              float fullTicks, float scale, int order) {
        matrix.pushPose();
        matrix.scale(-scale, -scale, scale);

        nodeCollector.order(order).submitModel(
                this.skeletonHeadModel,
                state.modelState,
                matrix,
                RenderTypes.energySwirl(ShieldAuraLayer.getTextureLocation(),
                        ShieldAuraLayer.xOffset(fullTicks), fullTicks * 0.01F),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                SHIELD_TINT,
                null,
                state.outlineColor,
                null
        );

        matrix.popPose();
    }
}
