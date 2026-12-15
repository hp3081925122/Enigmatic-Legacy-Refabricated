package com.aizistral.enigmaticlegacy.triggers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.items.RevelationTome;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

/**
 * 吸收启示点数成就触发器。
 */
public class RevelationGainTrigger extends SimpleCriterionTrigger<RevelationGainTrigger.Instance> {
    public static final ResourceLocation ID = EnigmaticLegacy.id("embrace_revelation");
    public static final RevelationGainTrigger INSTANCE = new RevelationGainTrigger();

    private RevelationGainTrigger() {
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        String pointType = GsonHelper.getAsString(json, "point_type");
        int pointAmount = GsonHelper.getAsInt(json, "point_amount");
        return new Instance(player, pointType, pointAmount);
    }

    public void trigger(ServerPlayer player, RevelationTome.TomeType type, int amount) {
        this.trigger(player, instance -> instance.test(type, amount));
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final String pointType;
        private final int pointAmount;

        public Instance(ContextAwarePredicate player, String pointType, int pointAmount) {
            super(ID, player);
            this.pointType = pointType;
            this.pointAmount = pointAmount;
        }

        public boolean test(RevelationTome.TomeType type, int count) {
            return RevelationTome.TomeType.resolveType(this.pointType).equals(type) && count >= this.pointAmount;
        }
    }
}
