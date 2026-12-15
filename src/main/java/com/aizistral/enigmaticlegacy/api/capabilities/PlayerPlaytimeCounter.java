package com.aizistral.enigmaticlegacy.api.capabilities;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 玩家七咒时长统计组件实现，同步更新自定义统计项并在重生与存档间保留。
 */
public class PlayerPlaytimeCounter implements IPlaytimeCounter {
    public static final Identifier TIME_WITH_CURSES_STAT = EnigmaticLegacy.id("play_time_with_seven_curses");
    public static final Identifier TIME_WITHOUT_CURSES_STAT = EnigmaticLegacy.id("play_time_without_seven_curses");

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

    private void updateStat(Identifier stat, int value) {
        if (this.player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getStats().setValue(serverPlayer, Stats.CUSTOM.get(stat), value);
        }
    }

    @Override
    public void readData(ValueInput input) {
        this.timeWithCurses = input.getLongOr("timeWithCurses", 0L);
        this.timeWithoutCurses = input.getLongOr("timeWithoutCurses", 0L);
    }

    @Override
    public void writeData(ValueOutput output) {
        output.putLong("timeWithCurses", this.timeWithCurses);
        output.putLong("timeWithoutCurses", this.timeWithoutCurses);
    }
}
