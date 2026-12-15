package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 佩戴无限贪婪契约（贪婪卷轴）时触发村民 35% 交易折扣。
 */
@Mixin(Villager.class)
public class MixinVillagerEntity {

    @Inject(at = @At("RETURN"), method = "updateSpecialPrices")
    private void onSpecialPrices(Player player, CallbackInfo info) {
        if ((Object) this instanceof Villager villager) {
            if (SuperpositionHandler.hasCurio(player, EnigmaticItems.AVARICE_SCROLL)) {
                for (MerchantOffer trade : villager.getOffers()) {
                    double discountValue = 0.35;
                    int discount = (int) Math.floor(discountValue * trade.getBaseCostA().getCount());
                    trade.addToSpecialPriceDiff(-Math.max(discount, 1));
                }
            }
        }
    }
}
