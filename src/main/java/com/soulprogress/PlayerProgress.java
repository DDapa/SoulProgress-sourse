package com.soulprogress;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class PlayerProgress {
    private static final String ROOT = "SoulProgressData";

    private PlayerProgress() {}

    public static CompoundTag get(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT)) {
            CompoundTag data = new CompoundTag();
            data.putInt("level", 1);
            data.putInt("xp", 0);
            data.putInt("points", 0);
            data.putInt("strength", 0);
            data.putInt("endurance", 0);
            data.putInt("intelligence", 0);
            data.putInt("speed", 0);
            persistent.put(ROOT, data);
        }
        return persistent.getCompound(ROOT);
    }

    public static void copy(Player from, Player to) {
        CompoundTag source = from.getPersistentData();
        if (source.contains(ROOT)) {
            to.getPersistentData().put(ROOT, source.getCompound(ROOT).copy());
        }
    }

    public static int requiredXp(int level) {
        return SoulConfig.BASE_XP.get() + SoulConfig.XP_PER_LEVEL.get() * level;
    }

    public static void addXp(Player player, int amount) {
        if (amount <= 0) return;
        CompoundTag data = get(player);
        data.putInt("xp", data.getInt("xp") + amount);
        while (data.getInt("xp") >= requiredXp(data.getInt("level"))) {
            data.putInt("xp", data.getInt("xp") - requiredXp(data.getInt("level")));
            data.putInt("level", data.getInt("level") + 1);
            data.putInt("points", data.getInt("points") + SoulConfig.POINTS_PER_LEVEL.get());
        }
    }
}
