package com.aizistral.enigmaticlegacy.client.renderers;

import com.aizistral.enigmaticlegacy.api.items.IPermanentCrystal;
import com.aizistral.enigmaticlegacy.entities.PermanentItemEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Random;

/**
 * 永久掉落物实体渲染器：复刻原版物品掉落物漂浮旋转效果，并对永久水晶放大至 1.25 倍。
 */
@Environment(EnvType.CLIENT)
@SuppressWarnings({"deprecation", "unused"})
public class PermanentItemRenderer extends EntityRenderer<PermanentItemEntity> {
    private final ItemRenderer itemRenderer;
    private final Random random = new Random();

    public PermanentItemRenderer(EntityRendererProvider.Context context, ItemRenderer itemRenderer) {
        super(context);
        this.itemRenderer = itemRenderer;
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    protected int getModelCount(ItemStack stack) {
        int i = 1;
        if (stack.getCount() > 48) {
            i = 5;
        } else if (stack.getCount() > 32) {
            i = 4;
        } else if (stack.getCount() > 16) {
            i = 3;
        } else if (stack.getCount() > 1) {
            i = 2;
        }
        return i;
    }

    @Override
    public void render(PermanentItemEntity entityIn, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
        if (Minecraft.getInstance().player != null && !Minecraft.getInstance().player.isAlive()
                && Math.sqrt(entityIn.distanceToSqr(
                Minecraft.getInstance().player.getX(),
                Minecraft.getInstance().player.getEyeY(),
                Minecraft.getInstance().player.getZ())) <= 1.0D) {
            return;
        }

        poseStack.pushPose();
        ItemStack itemstack = entityIn.getItem();

        if (itemstack.getItem() instanceof IPermanentCrystal) {
            poseStack.scale(1.25f, 1.25f, 1.25f);
            poseStack.translate(0, -0.1125d, 0);
        }

        int i = itemstack.isEmpty() ? 187 : Item.getId(itemstack.getItem()) + itemstack.getDamageValue();
        this.random.setSeed(i);
        BakedModel bakedModel = this.itemRenderer.getModel(itemstack, entityIn.level(), null, entityIn.getId());
        boolean isGui3d = bakedModel.isGui3d();
        int modelCount = this.getModelCount(itemstack);
        float bob = Mth.sin((entityIn.getAge() + partialTicks) / 10.0F + entityIn.hoverStart) * 0.1F + 0.1F;
        float groundScaleY = this.shouldBob() ? bakedModel.getTransforms().getTransform(ItemDisplayContext.GROUND).scale.y() : 0;
        poseStack.translate(0.0D, bob + 0.25F * groundScaleY, 0.0D);
        float spin = entityIn.getItemHover(partialTicks);
        poseStack.mulPose(Axis.YP.rotation(spin));

        if (!isGui3d) {
            float offsetX = -0.0F * (modelCount - 1) * 0.5F;
            float offsetY = -0.0F * (modelCount - 1) * 0.5F;
            float offsetZ = -0.09375F * (modelCount - 1) * 0.5F;
            poseStack.translate(offsetX, offsetY, offsetZ);
        }

        for (int k = 0; k < modelCount; ++k) {
            poseStack.pushPose();
            if (k > 0) {
                if (isGui3d) {
                    float dx = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float dy = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    float dz = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                    poseStack.translate(this.shouldSpreadItems() ? dx : 0, this.shouldSpreadItems() ? dy : 0,
                            this.shouldSpreadItems() ? dz : 0);
                } else {
                    float dx = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                    float dy = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                    poseStack.translate(this.shouldSpreadItems() ? dx : 0, this.shouldSpreadItems() ? dy : 0, 0.0D);
                }
            }

            this.itemRenderer.render(itemstack, ItemDisplayContext.GROUND, false, poseStack, bufferIn,
                    packedLightIn, OverlayTexture.NO_OVERLAY, bakedModel);
            poseStack.popPose();
            if (!isGui3d) {
                poseStack.translate(0.0, 0.0, 0.09375F);
            }
        }

        poseStack.popPose();
        super.render(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
    }

    @Override
    public ResourceLocation getTextureLocation(PermanentItemEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    public boolean shouldSpreadItems() {
        return true;
    }

    public boolean shouldBob() {
        return true;
    }
}
