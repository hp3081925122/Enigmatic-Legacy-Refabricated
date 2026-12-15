package com.aizistral.enigmaticlegacy.client.renderers;

import com.aizistral.enigmaticlegacy.api.items.IPermanentCrystal;
import com.aizistral.enigmaticlegacy.entities.PermanentItemEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * 永久掉落物实体渲染器：复刻原版物品掉落物漂浮旋转效果，并对永久水晶放大至 1.25 倍。
 */
@Environment(EnvType.CLIENT)
public class PermanentItemRenderer extends EntityRenderer<PermanentItemEntity, PermanentItemRenderer.PermanentItemRenderState> {
    private final ItemModelResolver itemModelResolver;
    private final RandomSource random = RandomSource.create();

    public PermanentItemRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    @Override
    public PermanentItemRenderState createRenderState() {
        return new PermanentItemRenderState();
    }

    @Override
    public void extractRenderState(PermanentItemEntity entity, PermanentItemRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ItemStack stack = entity.getItem();
        state.extractItemGroupRenderState(entity, stack, this.itemModelResolver);
        state.isCrystal = stack.getItem() instanceof IPermanentCrystal;
        state.bobOffset = entity.hoverStart;
        state.spin = entity.getItemHover(partialTick);
        state.ageForBob = entity.getAge() + partialTick;
        state.skipRender = Minecraft.getInstance().player != null
                && !Minecraft.getInstance().player.isAlive()
                && Math.sqrt(entity.distanceToSqr(
                        Minecraft.getInstance().player.getX(),
                        Minecraft.getInstance().player.getEyeY(),
                        Minecraft.getInstance().player.getZ())) <= 1.0D;
    }

    @Override
    public void submit(PermanentItemRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector,
                       CameraRenderState cameraRenderState) {
        if (state.skipRender || state.item.isEmpty()) {
            return;
        }

        poseStack.pushPose();

        if (state.isCrystal) {
            poseStack.scale(1.25F, 1.25F, 1.25F);
            poseStack.translate(0.0D, -0.1125D, 0.0D);
        }

        AABB box = state.item.getModelBoundingBox();
        float halfHeight = -((float) box.minY) + 0.0625F;
        float bob = Mth.sin(state.ageForBob / 10.0F + state.bobOffset) * 0.1F + 0.1F;
        poseStack.translate(0.0F, bob + halfHeight, 0.0F);
        poseStack.mulPose(Axis.YP.rotation(state.spin));

        ItemEntityRenderer.submitMultipleFromCount(poseStack, nodeCollector, state.lightCoords, state, this.random, box);

        poseStack.popPose();
        super.submit(state, poseStack, nodeCollector, cameraRenderState);
    }

    public static class PermanentItemRenderState extends ItemClusterRenderState {
        public float bobOffset;
        public float spin;
        public float ageForBob;
        public boolean isCrystal;
        public boolean skipRender;
    }
}
