package com.aizistral.enigmaticlegacy.mixin;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.AdvancementCommands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问原版进度指令自动补全建议提供器。
 */
@Mixin(AdvancementCommands.class)
public interface AccessorAdvancementCommands {

    @Accessor("SUGGEST_ADVANCEMENTS")
    static SuggestionProvider<CommandSourceStack> getAdvancementSuggestions() {
        throw new IllegalStateException("Mixin accessor stub");
    }
}
