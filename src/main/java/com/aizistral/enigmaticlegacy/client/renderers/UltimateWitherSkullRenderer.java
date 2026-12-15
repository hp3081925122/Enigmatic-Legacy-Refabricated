package com.aizistral.enigmaticlegacy.client.renderers;

import com.aizistral.enigmaticlegacy.entities.UltimateWitherSkullEntity;
import com.aizistral.etherium.client.ShieldAuraLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * 终极凋灵之首弹射物渲染器：绘制放大模型及双层终极凋灵能量护盾旋涡。
 */
@Environment(EnvType.CLIENT)
public class UltimateWitherSkullRenderer extends EntityRenderer<UltimateWitherSkullEntity> {
    private static final ResourceLocation INVULNERABLE_WITHER_TEXTURES =
            ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_invulnerable.png");
    private static final ResourceLocation WITHER_TEXTURES =
            ResourceLocation.withDefaultNamespace("textures/entity/wither/wither.png");
    private static final int SHIELD_TINT = FastColor.ARGB32.colorFromFloat(1.0F, 0.5F, 0.5F, 0.5F);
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
    public void render(UltimateWitherSkullEntity entityIn, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
        poseStack.pushPose();

        float inflate = entityIn.isSkullInvulnerable() ? 1.4F : 1.0F;
        poseStack.scale(-inflate, -inflate, inflate);

        float yaw = Mth.rotLerp(partialTicks, entityIn.yRotO, entityIn.getYRot());
        float pitch = Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot());
        VertexConsumer vertexBuilder = bufferIn.getBuffer(this.skeletonHeadModel.renderType(this.getTextureLocation(entityIn)));
        this.skeletonHeadModel.setupAnim(0.0F, yaw, pitch);
        this.skeletonHeadModel.renderToBuffer(poseStack, vertexBuilder, packedLightIn, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        if (entityIn.isSkullInvulnerable()) {
            float fullTicks = entityIn.tickCount + partialTicks;
            this.renderShield(poseStack, packedLightIn, fullTicks, inflate + 0.1F, bufferIn);
            this.renderShield(poseStack, packedLightIn, fullTicks, inflate + 0.2F, bufferIn);
        }

        super.render(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
    }

    private void renderShield(PoseStack matrix, int light, float fullTicks, float scale, MultiBufferSource bufferIn) {
        matrix.pushPose();
        matrix.scale(-scale, -scale, scale);

        VertexConsumer vertexConsumer = bufferIn.getBuffer(
                RenderType.energySwirl(ShieldAuraLayer.getTextureLocation(), ShieldAuraLayer.xOffset(fullTicks), fullTicks * 0.01F));
        this.skeletonHeadModel.renderToBuffer(matrix, vertexConsumer, light, OverlayTexture.NO_OVERLAY, SHIELD_TINT);

        matrix.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(UltimateWitherSkullEntity entity) {
        return UltimateWitherSkullRenderer.WITHER_TEXTURES;
    }
}
