package com.aizistral.enigmaticlegacy.api.capabilities;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;

/**
 * 玩家七咒时长统计组件实现，同步更新自定义统计项并在重生与存档间保留。
 */
public class PlayerPlaytimeCounter implements IPlaytimeCounter {
    public static final ResourceLocation TIME_WITH_CURSES_STAT = EnigmaticLegacy.id("play_time_with_seven_curses");
    public static final ResourceLocation TIME_WITHOUT_CURSES_STAT = EnigmaticLegacy.id("play_time_without_seven_curses");

    private final Player player;
    private long timeWithCurses;
    private long timeWithoutCurses;

    public PlayerPlaytimeCounter(Player player) {
        this.player = player;
    }

    @Override
    public long getTimeWithoutCurses() {
        return this.timeWithoutCurses;
    }

    @Override
    public long getTimeWithCurses() {
        return this.timeWithCurses;
    }

    @Override
    public void setTimeWithoutCurses(long time) {
        if (time != this.timeWithoutCurses) {
            this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) time);
        }
        this.timeWithoutCurses = time;
    }

    @Override
    public void setTimeWithCurses(long time) {
        if (time != this.timeWithCurses) {
            this.updateStat(TIME_WITH_CURSES_STAT, (int) time);
        }
        this.timeWithCurses = time;
    }

    @Override
    public void incrementTimeWithoutCurses() {
        this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) ++this.timeWithoutCurses);
    }

    @Override
    public void incrementTimeWithCurses() {
        this.updateStat(TIME_WITH_CURSES_STAT, (int) ++this.timeWithCurses);
    }

    @Override
    public void matchStats() {
        this.updateStat(TIME_WITH_CURSES_STAT, (int) this.timeWithCurses);
        this.updateStat(TIME_WITHOUT_CURSES_STAT, (int) this.timeWithoutCurses);
    }

    private void updateStat(ResourceLocation stat, int value) {
        if (this.player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getStats().setValue(serverPlayer, Stats.CUSTOM.get(stat), value);
        }
    }

    @Override
    public void readFromNbt(CompoundTag tag, HolderLookup.Provider registryLookup) {
        this.timeWithCurses = tag.getLong("timeWithCurses");
        this.timeWithoutCurses = tag.getLong("timeWithoutCurses");
    }

    @Override
    public void writeToNbt(CompoundTag tag, HolderLookup.Provider registryLookup) {
        tag.putLong("timeWithCurses", this.timeWithCurses);
        tag.putLong("timeWithoutCurses", this.timeWithoutCurses);
    }
}
