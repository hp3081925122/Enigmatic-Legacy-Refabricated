package com.aizistral.enigmaticlegacy.api.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.ladysnake.cca.api.v3.component.Component;

/**
 * 玩家佩戴七咒之戒与未佩戴七咒之戒累计游戏时间统计接口。
 */
public interface IPlaytimeCounter extends Component {
    IPlaytimeCounter DEFAULT = new IPlaytimeCounter() {
        @Override
        public void setTimeWithoutCurses(long time) {
            // 默认空实现
        }

        @Override
        public void setTimeWithCurses(long time) {
            // 默认空实现
        }

        @Override
        public void incrementTimeWithoutCurses() {
            // 默认空实现
        }

        @Override
        public void incrementTimeWithCurses() {
            // 默认空实现
        }

        @Override
        public long getTimeWithoutCurses() {
            return 0L;
        }

        @Override
        public long getTimeWithCurses() {
            return 1L;
        }

        @Override
        public void matchStats() {
            // 默认空实现
        }

        @Override
        public void readFromNbt(CompoundTag tag, HolderLookup.Provider registryLookup) {
            // 默认空实现
        }

        @Override
        public void writeToNbt(CompoundTag tag, HolderLookup.Provider registryLookup) {
            // 默认空实现
        }
    };

    static IPlaytimeCounter get(Player player) {
        if (player == null) {
            return DEFAULT;
        }
        return EnigmaticCapabilities.PLAYTIME_COUNTER.maybeGet(player).orElse(DEFAULT);
    }

    long getTimeWithoutCurses();

    long getTimeWithCurses();

    void setTimeWithoutCurses(long time);

    void setTimeWithCurses(long time);

    void incrementTimeWithoutCurses();

    void incrementTimeWithCurses();

    void matchStats();
}
