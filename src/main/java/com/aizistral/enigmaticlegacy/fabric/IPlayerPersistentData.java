package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.api.capabilities.EnigmaticCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import dev.onyxstudios.cca.api.v3.component.Component;

/**
 * 玩家跨死亡与跨维度持久化 NBT 数据接口，替代 Forge Player.PERSISTED_NBT_TAG 机制。
 */
public interface IPlayerPersistentData extends Component {
    CompoundTag getTag();

    void setTag(CompoundTag tag);

    static CompoundTag getOrCreate(Player player) {
        if (player == null) {
            return new CompoundTag();
        }
        return EnigmaticCapabilities.PERSISTENT_DATA.maybeGet(player)
                .map(IPlayerPersistentData::getTag)
                .orElseGet(CompoundTag::new);
    }
}
