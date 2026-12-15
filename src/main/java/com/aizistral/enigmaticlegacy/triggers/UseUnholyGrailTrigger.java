package com.aizistral.enigmaticlegacy.triggers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * 饮用邪恶圣杯成就触发器。
 */
public class UseUnholyGrailTrigger extends SimpleCriterionTrigger<UseUnholyGrailTrigger.Instance> {
    public static final ResourceLocation ID = EnigmaticLegacy.id("unholy_grail_drink");
    public static final UseUnholyGrailTrigger INSTANCE = new UseUnholyGrailTrigger();

    private UseUnholyGrailTrigger() {
    }

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, boolean isTheWorthyOne) {
        this.trigger(player, instance -> instance.test(isTheWorthyOne));
    }

    public record Instance(
            Optional<ContextAwarePredicate> player,
            Optional<Boolean> isTheWorthyOne
    ) implements SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Codec.BOOL.optionalFieldOf("is_the_worthy_one").forGetter(Instance::isTheWorthyOne)
        ).apply(inst, Instance::new));

        public boolean test(boolean worthy) {
            return this.isTheWorthyOne.map(req -> req == worthy).orElse(true);
        }
    }
}
