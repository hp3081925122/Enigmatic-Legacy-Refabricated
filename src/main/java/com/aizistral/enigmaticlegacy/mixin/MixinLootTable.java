package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.objects.SpecialLootModifier;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 挂载动态战利品修饰（莫测之眼、灵液瓶限次、天体果实、可疑方块大地之心），替代 Forge GlobalLootModifier。
 */
@Mixin(LootTable.class)
public class MixinLootTable {

    @Inject(
            method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
            at = @At("RETURN")
    )
    private void onGetRandomItems(LootContext context, CallbackInfoReturnable<ObjectArrayList<ItemStack>> info) {
        ObjectArrayList<ItemStack> generated = info.getReturnValue();
        if (generated == null || context == null || context.getLevel() == null || context.getLevel().getServer() == null) {
            return;
        }
        Identifier tableId = context.getLevel().getServer().reloadableRegistries().lookup()
                .lookupOrThrow(Registries.LOOT_TABLE).listElements()
                .filter(holder -> holder.value() == (Object) this)
                .map(holder -> holder.key().identifier())
                .findFirst()
                .orElse(null);
        SpecialLootModifier.apply(tableId, generated, context);
    }
}
