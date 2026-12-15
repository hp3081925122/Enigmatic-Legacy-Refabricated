package com.aizistral.enigmaticlegacy.helpers;

import net.minecraft.world.entity.player.Player;

/**
 * 玩家经验值与等级互转及增减计算工具。
 */
public class ExperienceHelper {

    public static int getPlayerXP(Player player) {
        return (int) (getExperienceForLevel(player.experienceLevel) + player.experienceProgress * player.getXpNeededForNextLevel());
    }

    public static int getPlayerXPLevel(Player player) {
        return player.experienceLevel;
    }

    public static void drainPlayerXP(Player player, int amount) {
        addPlayerXP(player, -amount);
    }

    public static void addPlayerXP(Player player, int amount) {
        int experience = Math.max(0, getPlayerXP(player) + amount);

        player.totalExperience = experience;
        player.experienceLevel = getLevelForExperience(experience);
        int expForLevel = getExperienceForLevel(player.experienceLevel);
        player.experienceProgress = (float) (experience - expForLevel) / (float) player.getXpNeededForNextLevel();
    }

    public static int getExperienceForLevel(int level) {
        if (level <= 0) {
            return 0;
        }
        if (level < 17) {
            return level * level + 6 * level;
        } else if (level < 32) {
            return (int) (2.5 * level * level - 40.5 * level + 360);
        } else {
            return (int) (4.5 * level * level - 162.5 * level + 2220);
        }
    }

    public static int getLevelForExperience(int experience) {
        if (experience <= 0) {
            return 0;
        }

        int i = 0;
        while (getExperienceForLevel(i) <= experience) {
            i++;
        }

        return i - 1;
    }
}
