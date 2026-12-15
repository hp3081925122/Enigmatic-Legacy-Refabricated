package com.aizistral.enigmaticlegacy.client.renderers;

import com.aizistral.enigmaticlegacy.blocks.TileEndAnchor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Set;

/**
 * 末地锚点方块实体渲染器：在充能激活后通过 SubmitNodeCollector 绘制上下表面的末地传送门虚空纹理。
 */
@Environment(EnvType.CLIENT)
public class EndAnchorRenderer implements BlockEntityRenderer<TileEndAnchor, EndAnchorRenderer.EndAnchorRenderState> {

    public EndAnchorRenderer(BlockEntityRendererProvider.Context context) {
        // 无额外构造参数依赖
    }

    @Override
    public EndAnchorRenderState createRenderState() {
        return new EndAnchorRenderState();
    }

    @Override
    public void extractRenderState(TileEndAnchor blockEntity, EndAnchorRenderState state, float partialTick,
                                   Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(blockEntity, state, crumblingOverlay);
        state.charged = blockEntity.getBlockState().getValue(BlockStateProperties.RESPAWN_ANCHOR_CHARGES) > 0;
        state.facesToShow.clear();
        if (state.charged) {
            for (Direction direction : Direction.values()) {
                if (blockEntity.shouldRenderFace(direction)) {
                    state.facesToShow.add(direction);
                }
            }
        }
    }

    @Override
    public void submit(EndAnchorRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector,
                       CameraRenderState cameraRenderState) {
        if (!state.charged || state.facesToShow.isEmpty()) {
            return;
        }
        Set<Direction> faces = EnumSet.copyOf(state.facesToShow);
        float downY = this.getOffsetDown();
        float upY = this.getOffsetUp();

        nodeCollector.submitCustomGeometry(poseStack, this.renderType(), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            renderFace(faces, matrix, consumer, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, Direction.SOUTH);
            renderFace(faces, matrix, consumer, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, Direction.NORTH);
            renderFace(faces, matrix, consumer, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.EAST);
            renderFace(faces, matrix, consumer, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.WEST);
            renderFace(faces, matrix, consumer, 0.0F, 1.0F, downY, downY, 0.0F, 0.0F, 1.0F, 1.0F, Direction.DOWN);
            renderFace(faces, matrix, consumer, 0.1F, 0.9F, upY, upY, 0.9F, 0.9F, 0.1F, 0.1F, Direction.UP);
        });
    }

    private static void renderFace(Set<Direction> faces, Matrix4f pose, VertexConsumer consumer,
                                   float x0, float x1, float y0, float y1,
                                   float z0, float z1, float z2, float z3, Direction direction) {
        if (faces.contains(direction)) {
            consumer.addVertex(pose, x0, y0, z0);
            consumer.addVertex(pose, x1, y0, z1);
            consumer.addVertex(pose, x1, y1, z2);
            consumer.addVertex(pose, x0, y1, z3);
        }
    }

    protected float getOffsetUp() {
        return 1.0F - (1F / 16F);
    }

    protected float getOffsetDown() {
        return 0.375F;
    }

    protected RenderType renderType() {
        return RenderTypes.endPortal();
    }

    public static class EndAnchorRenderState extends BlockEntityRenderState {
        public boolean charged;
        public final Set<Direction> facesToShow = EnumSet.noneOf(Direction.class);
    }
}
