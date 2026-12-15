package com.aizistral.etherium.client;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.etherium.items.EtheriumArmor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ChargedProjectiles;

/**
 * 以太护盾能量光环渲染层：在玩家佩戴全套以太盔甲且生命值低于阈值时绘制能量旋涡护罩。
 */
@Environment(EnvType.CLIENT)
public class ShieldAuraLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WITHER_ARMOR =
            EnigmaticLegacy.id("textures/models/misc/ultimate_wither_armor.png");
    private static final int SHIELD_COLOR = FastColor.ARGB32.colorFromFloat(1.0F, 0.5F, 0.5F, 0.5F);
    private final PlayerModel<AbstractClientPlayer> witherModel;

    public ShieldAuraLayer(LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer,
                           EntityModelSet modelSet) {
        super(renderer);
        this.witherModel = new PlayerModel<>(modelSet.bakeLayer(ModelLayers.PLAYER), false);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer entity, float limbSwing, float limbSwingAmount, float partialTicks,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (EtheriumArmor.hasShield(entity)) {
            if (!Minecraft.getInstance().isPaused() && Minecraft.getInstance().player != null
                    && entity.getDisplayName().equals(Minecraft.getInstance().player.getDisplayName())) {
                partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            }

            float f = entity.tickCount + partialTicks;

            PlayerModel<AbstractClientPlayer> entityModel = this.model();
            entityModel.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);

            if (entity.isSpectator()) {
                this.witherModel.setAllVisible(false);
                this.witherModel.head.visible = true;
                this.witherModel.hat.visible = true;
            } else {
                ItemStack mainStack = entity.getMainHandItem();
                ItemStack offStack = entity.getOffhandItem();
                this.witherModel.setAllVisible(true);

                this.witherModel.crouching = entity.isCrouching();
                HumanoidModel.ArmPose mainPose = this.resolveArmPose(entity, mainStack, offStack, InteractionHand.MAIN_HAND);
                HumanoidModel.ArmPose offPose = this.resolveArmPose(entity, mainStack, offStack, InteractionHand.OFF_HAND);
                if (entity.getMainArm() == HumanoidArm.RIGHT) {
                    this.witherModel.rightArmPose = mainPose;
                    this.witherModel.leftArmPose = offPose;
                } else {
                    this.witherModel.rightArmPose = offPose;
                    this.witherModel.leftArmPose = mainPose;
                }
            }

            float scale = 1.05F;
            poseStack.pushPose();
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0, -(scale - 1F) / 2F, 0);

            this.getParentModel().copyPropertiesTo(entityModel);
            VertexConsumer vertexConsumer = buffer.getBuffer(
                    RenderType.energySwirl(ShieldAuraLayer.getTextureLocation(), ShieldAuraLayer.xOffset(f), f * 0.01F));
            entityModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            entityModel.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, SHIELD_COLOR);
            poseStack.popPose();
        }
    }

    private HumanoidModel.ArmPose resolveArmPose(AbstractClientPlayer player, ItemStack mainStack,
                                                 ItemStack offStack, InteractionHand hand) {
        HumanoidModel.ArmPose armPose = HumanoidModel.ArmPose.EMPTY;
        ItemStack stack = hand == InteractionHand.MAIN_HAND ? mainStack : offStack;
        if (!stack.isEmpty()) {
            armPose = HumanoidModel.ArmPose.ITEM;
            if (player.getUseItemRemainingTicks() > 0) {
                UseAnim useAction = stack.getUseAnimation();
                if (useAction == UseAnim.BLOCK) {
                    armPose = HumanoidModel.ArmPose.BLOCK;
                } else if (useAction == UseAnim.BOW) {
                    armPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
                } else if (useAction == UseAnim.SPEAR) {
                    armPose = HumanoidModel.ArmPose.THROW_SPEAR;
                } else if (useAction == UseAnim.CROSSBOW && hand == player.getUsedItemHand()) {
                    armPose = HumanoidModel.ArmPose.CROSSBOW_CHARGE;
                }
            } else {
                boolean mainIsCrossbow = mainStack.getItem() == Items.CROSSBOW;
                boolean mainCharged = !mainStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty();
                boolean offIsCrossbow = offStack.getItem() == Items.CROSSBOW;
                boolean offCharged = !offStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty();
                if (mainIsCrossbow && mainCharged) {
                    armPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
                }
                if (offIsCrossbow && offCharged && mainStack.getItem().getUseAnimation(mainStack) == UseAnim.NONE) {
                    armPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
                }
            }
        }
        return armPose;
    }

    public static float xOffset(float ticks) {
        return Mth.cos(ticks * 0.02F) * 2.0F;
    }

    public static ResourceLocation getTextureLocation() {
        return ShieldAuraLayer.WITHER_ARMOR;
    }

    protected PlayerModel<AbstractClientPlayer> model() {
        return this.witherModel;
    }
}
