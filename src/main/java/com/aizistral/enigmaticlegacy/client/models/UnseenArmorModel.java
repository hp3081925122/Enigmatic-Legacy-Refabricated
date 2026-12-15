package com.aizistral.enigmaticlegacy.client.models;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collections;

/**
 * 隐形盔甲模型包装器：抑制原版盔甲几何体渲染（配合 unseen_armor 与盾牌光环层使用）。
 */
@Environment(EnvType.CLIENT)
public class UnseenArmorModel<T extends LivingEntity> extends HumanoidModel<T> {

    private static ModelPart copyOf(HumanoidModel<?> base) {
        ImmutableMap.Builder<String, ModelPart> mapBuilder = ImmutableMap.builder();
        mapBuilder.put("head", base.head);
        mapBuilder.put("hat", base.hat);
        mapBuilder.put("body", base.body);
        mapBuilder.put("right_arm", base.rightArm);
        mapBuilder.put("left_arm", base.leftArm);
        mapBuilder.put("right_leg", base.rightLeg);
        mapBuilder.put("left_leg", base.leftLeg);
        return new ModelPart(Collections.emptyList(), mapBuilder.build());
    }

    public UnseenArmorModel(HumanoidModel<T> base) {
        super(copyOf(base), base::renderType);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        // 隐形盔甲不输出任何顶点
    }
}
