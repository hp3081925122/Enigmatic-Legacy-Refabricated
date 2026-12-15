package com.aizistral.enigmaticlegacy.client.renderers;

import com.aizistral.enigmaticlegacy.blocks.TileEndAnchor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Matrix4f;

/**
 * 末地锚点方块实体渲染器：在充能激活后绘制上下表面的末地传送门虚空纹理。
 */
@Environment(EnvType.CLIENT)
public class EndAnchorRenderer implements BlockEntityRenderer<TileEndAnchor> {

    public EndAnchorRenderer(BlockEntityRendererProvider.Context context) {
        // 无额外构造参数依赖
    }

    @Override
    public void render(TileEndAnchor blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (blockEntity.getBlockState().getValue(BlockStateProperties.RESPAWN_ANCHOR_CHARGES) > 0) {
            Matrix4f matrix4f = poseStack.last().pose();
            this.renderCube(blockEntity, matrix4f, bufferSource.getBuffer(this.renderType()));
        }
    }

    private void renderCube(TileEndAnchor blockEntity, Matrix4f pose, VertexConsumer consumer) {
        float downY = this.getOffsetDown();
        float upY = this.getOffsetUp();
        this.renderFace(blockEntity, pose, consumer, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, Direction.SOUTH);
        this.renderFace(blockEntity, pose, consumer, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, Direction.NORTH);
        this.renderFace(blockEntity, pose, consumer, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.EAST);
        this.renderFace(blockEntity, pose, consumer, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.WEST);
        this.renderFace(blockEntity, pose, consumer, 0.0F, 1.0F, downY, downY, 0.0F, 0.0F, 1.0F, 1.0F, Direction.DOWN);
        this.renderFace(blockEntity, pose, consumer, 0.1F, 0.9F, upY, upY, 0.9F, 0.9F, 0.1F, 0.1F, Direction.UP);
    }

    private void renderFace(TileEndAnchor blockEntity, Matrix4f pose, VertexConsumer consumer,
                            float x0, float x1, float y0, float y1,
                            float z0, float z1, float z2, float z3, Direction direction) {
        if (blockEntity.shouldRenderFace(direction)) {
            consumer.vertex(pose, x0, y0, z0).endVertex();
            consumer.vertex(pose, x1, y0, z1).endVertex();
            consumer.vertex(pose, x1, y1, z2).endVertex();
            consumer.vertex(pose, x0, y1, z3).endVertex();
        }
    }

    protected float getOffsetUp() {
        return 1.0F - (1F / 16F);
    }

    protected float getOffsetDown() {
        return 0.375F;
    }

    protected RenderType renderType() {
        return RenderType.endPortal();
    }
}
