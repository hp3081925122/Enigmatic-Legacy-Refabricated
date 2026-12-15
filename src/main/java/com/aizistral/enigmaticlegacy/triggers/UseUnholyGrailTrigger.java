package com.aizistral.enigmaticlegacy.triggers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

import javax.annotation.Nullable;

/**
 * 饮用邪恶圣杯成就触发器。
 */
public class UseUnholyGrailTrigger extends SimpleCriterionTrigger<UseUnholyGrailTrigger.Instance> {
    public static final ResourceLocation ID = EnigmaticLegacy.id("unholy_grail_drink");
    public static final UseUnholyGrailTrigger INSTANCE = new UseUnholyGrailTrigger();

    private UseUnholyGrailTrigger() {
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        Boolean isTheWorthyOne = json.has("is_the_worthy_one") ? GsonHelper.getAsBoolean(json, "is_the_worthy_one") : null;
        return new Instance(player, isTheWorthyOne);
    }

    public void trigger(ServerPlayer player, boolean isTheWorthyOne) {
        this.trigger(player, instance -> instance.test(isTheWorthyOne));
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final Boolean isTheWorthyOne;

        public Instance(ContextAwarePredicate player, @Nullable Boolean isTheWorthyOne) {
            super(ID, player);
            this.isTheWorthyOne = isTheWorthyOne;
        }

        public boolean test(boolean worthy) {
            return this.isTheWorthyOne == null || this.isTheWorthyOne == worthy;
        }
    }
}
