package com.aizistral.enigmaticlegacy.triggers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.items.RevelationTome;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * 吸收启示点数成就触发器。
 */
public class RevelationGainTrigger extends SimpleCriterionTrigger<RevelationGainTrigger.Instance> {
    public static final ResourceLocation ID = EnigmaticLegacy.id("embrace_revelation");
    public static final RevelationGainTrigger INSTANCE = new RevelationGainTrigger();

    private RevelationGainTrigger() {
    }

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, RevelationTome.TomeType type, int amount) {
        this.trigger(player, instance -> instance.test(type, amount));
    }

    public record Instance(
            Optional<ContextAwarePredicate> player,
            String pointType,
            int pointAmount
    ) implements SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Codec.STRING.fieldOf("point_type").forGetter(Instance::pointType),
                Codec.INT.fieldOf("point_amount").forGetter(Instance::pointAmount)
        ).apply(inst, Instance::new));

        public boolean test(RevelationTome.TomeType type, int count) {
            return RevelationTome.TomeType.resolveType(this.pointType).equals(type) && count >= this.pointAmount;
        }
    }
}
