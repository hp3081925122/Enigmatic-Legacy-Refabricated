package com.aizistral.enigmaticlegacy.mixin;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 与 Quark 自动配方解锁模块兼容，避免跳过 Enigmatic Legacy 渐进式配方进度解锁。
 */
@Pseudo
@Mixin(targets = "vazkii.quark.content.tweaks.module.AutomaticRecipeUnlockModule", remap = false)
public class MixinAutomaticRecipeUnlockModule {

    @Redirect(
            method = "onPlayerLoggedIn",
            remap = false,
            require = 0,
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/world/entity/player/Player;awardRecipes(Ljava/util/Collection;)I"
            )
    )
    private int onAwardRecipes(Player player, Collection<RecipeHolder<?>> collection) {
        return player.awardRecipes(collection.stream()
                .filter(recipe -> !EnigmaticLegacy.MODID.equals(recipe.id().getNamespace()))
                .collect(Collectors.toList()));
    }

    @Redirect(
            method = "removeRecipeAdvancements",
            remap = false,
            require = 0,
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/resources/ResourceLocation;getPath()Ljava/lang/String;"
            )
    )
    private static String onGetPath(ResourceLocation location) {
        if (EnigmaticLegacy.MODID.equals(location.getNamespace())) {
            return "OfF_YoU_fUcK_dAmNaBlE_pIeCe_Of_MoD";
        }
        return location.getPath();
    }
}
