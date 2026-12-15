package com.aizistral.enigmaticlegacy.items;

import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.api.items.ICursed;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.helpers.ItemLoreHelper;
import com.aizistral.enigmaticlegacy.items.generic.ItemBase;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.packets.clients.PacketGenericParticleEffect;
import com.aizistral.enigmaticlegacy.packets.clients.PacketGenericParticleEffect.Effect;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.piglin.PiglinBruteAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

/**
 * 守卫者之心：吸引守卫者护卫并激怒被注视的怪物与周围敌对生物自相残杀。
 */
public class GuardianHeart extends ItemBase implements ICursed {
    public static final List<Class<? extends LivingEntity>> excludedMobs = Lists.newArrayList(
            AbstractPiglin.class, Guardian.class);
    public static Omniconfig.IntParameter abilityRange;
    public static Omniconfig.IntParameter enrageRange;
    public static Omniconfig.IntParameter abilityCooldown;

    @SubscribeConfig
    public static void onConfig(OmniconfigWrapper builder) {
        builder.pushPrefix("GuardianHeart");

        abilityRange = builder
                .comment("Range of active/passive abilities of Heart of the Guardian.")
                .getInt("AbilityRange", 24);

        enrageRange = builder
                .comment("Range in which monster enraged by active ability of Heart of the Guardian will seek new target. Monsters within this range will target enraged monster back.")
                .getInt("EnrageRange", 12);

        abilityCooldown = builder
                .comment("Cooldown of enraging ability of Heart of the Guardian. Measured in ticks.")
                .getInt("ActiveAbilityCooldown", 200);

        builder.popPrefix();
    }

    public GuardianHeart() {
        super(getDefaultProperties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag flagIn) {
        if (Minecraft.getInstance().hasShiftDown()) {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart1", ChatFormatting.GOLD, abilityRange);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart2");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart3");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart4");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart5", ChatFormatting.GOLD, abilityRange);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart6");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart7");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart8", ChatFormatting.GOLD, enrageRange);
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart9");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart10");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart11");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.guardianHeart12", ChatFormatting.GOLD, (abilityCooldown.getValue() / 20.0));
        } else {
            ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.holdShift");
        }

        ItemLoreHelper.addLocalizedString(list, "tooltip.enigmaticlegacy.void");
        ItemLoreHelper.indicateCursedOnesOnly(list);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, EquipmentSlot slot) {
        if (entity instanceof Player player && !world.isClientSide()) {
            List<Monster> genericMobs = player.level().getEntitiesOfClass(Monster.class, SuperpositionHandler.getBoundingBoxAroundEntity(player, abilityRange.getValue()));

            int foundSlot = player.getInventory().findSlotMatchingItem(stack);
            boolean inHotbar = slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND
                    || (foundSlot >= 0 && Inventory.isHotbarSlot(foundSlot));
            if (SuperpositionHandler.isTheCursedOne(player) && inHotbar && !player.getCooldowns().isOnCooldown(stack)) {
                Monster oneWatched = null;

                for (Monster monster : genericMobs) {
                    if (SuperpositionHandler.doesObserveEntity(player, monster) && !this.isExcluded(monster)) {
                        oneWatched = monster;
                        break;
                    }
                }

                if (oneWatched != null && oneWatched.isAlive()) {
                    final Monster theOne = oneWatched;
                    Vector3 vec = Vector3.fromEntityCenter(theOne);
                    List<Monster> surroundingMobs = player.level().getEntitiesOfClass(Monster.class,
                            SuperpositionHandler.getBoundingBoxAroundEntity(theOne, enrageRange.getValue()),
                            (living) -> living.isAlive() && theOne.hasLineOfSight(living));
                    Monster closestMonster = SuperpositionHandler.getClosestEntity(surroundingMobs, (monster) -> monster != theOne, vec.x, vec.y, vec.z);

                    if (closestMonster != null) {
                        this.setAttackTarget(theOne, closestMonster);
                        theOne.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 300, 0, false, true));
                        theOne.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 300, 1, false, false));
                        theOne.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 300, 1, false, false));

                        for (Monster otherMonster : surroundingMobs) {
                            this.setAttackTarget(otherMonster, theOne);
                        }

                        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.0F, 1.0F);

                        if (theOne.level() instanceof ServerLevel serverLevel) {
                            EnigmaticNetwork.sendToNear(serverLevel, theOne.getX(), theOne.getY(), theOne.getZ(), 64,
                                    new PacketGenericParticleEffect(theOne.getX(), theOne.getEyeY(), theOne.getZ(), 0, false, Effect.GUARDIAN_CURSE));
                        }

                        player.getCooldowns().addCooldown(stack, abilityCooldown.getValue());
                    }
                }
            }

            for (Monster monster : genericMobs) {
                if (monster instanceof Guardian guardian && monster.getClass() != ElderGuardian.class) {
                    if (guardian.getTarget() == null) {
                        List<Monster> surroundingMobs = player.level().getEntitiesOfClass(Monster.class,
                                SuperpositionHandler.getBoundingBoxAroundEntity(guardian, 12),
                                (living) -> living.isAlive() && guardian.hasLineOfSight(living));
                        Monster closestMonster = SuperpositionHandler.getClosestEntity(surroundingMobs, (checked) -> !(checked instanceof Guardian), guardian.getX(), guardian.getY(), guardian.getZ());

                        if (closestMonster != null) {
                            this.setAttackTarget(guardian, closestMonster);
                        }
                    }
                }
            }
        }
    }

    private boolean isExcluded(LivingEntity entity) {
        boolean excluded = false;
        for (Class<? extends LivingEntity> excludedClass : excludedMobs) {
            if (excludedClass.isInstance(entity)) {
                excluded = true;
            }
        }

        return excluded;
    }

    private void setAttackTarget(Monster monster, Monster otherMonster) {
        if (monster != null && otherMonster != null && monster != otherMonster) {
            if (monster instanceof AbstractPiglin piglin) {
                piglin.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, otherMonster);
                monster.setTarget(otherMonster);
                monster.setLastHurtByMob(otherMonster);

                if (monster instanceof PiglinBrute brute) {
                    if (brute.level() instanceof ServerLevel sl) { PiglinBruteAi.wasHurtBy(sl, brute, otherMonster); }
                } else if (monster instanceof Piglin p) {
                    if (p.level() instanceof ServerLevel sl) { PiglinAi.wasHurtBy(sl, p, otherMonster); }
                }
            } else if (monster instanceof NeutralMob neutralMob) {
                neutralMob.setTarget(otherMonster);
            } else {
                monster.setTarget(otherMonster);
                monster.setLastHurtByMob(otherMonster);
            }
        }
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        return super.use(worldIn, playerIn, handIn);
    }
}
