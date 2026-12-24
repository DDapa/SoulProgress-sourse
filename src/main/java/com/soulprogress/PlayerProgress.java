package com.soulprogress;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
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
            data.putInt("agility", 0);
            data.putInt("endurance", 0);
            data.putInt("intelligence", 0);
            persistent.put(ROOT, data);
        }
        CompoundTag data = persistent.getCompound(ROOT);
        if (!data.contains("agility")) {
            data.putInt("agility", data.getInt("speed"));
        }
        return data;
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
        long totalXp = (long) data.getInt("xp") + amount;
        while (data.getInt("level") < Integer.MAX_VALUE - 1
                && totalXp >= requiredXp(data.getInt("level"))) {
            totalXp -= requiredXp(data.getInt("level"));
            data.putInt("level", data.getInt("level") + 1);
            data.putInt("points", (int) Math.min(Integer.MAX_VALUE,
                    (long) data.getInt("points") + SoulConfig.POINTS_PER_LEVEL.get()));
        }
        data.putInt("xp", (int) Math.min(Integer.MAX_VALUE, totalXp));
        sync(player);
    }

    /** Grants whole SoulProgress levels and the configured attribute points for each level. */
    public static void addLevels(ServerPlayer player, int amount) {
        if (amount <= 0) return;
        CompoundTag data = get(player);
        int actual = Math.min(amount, Integer.MAX_VALUE - data.getInt("level"));
        if (actual <= 0) return;
        data.putInt("level", data.getInt("level") + actual);
        data.putInt("points", (int) Math.min(Integer.MAX_VALUE,
                (long) data.getInt("points") + (long) actual * SoulConfig.POINTS_PER_LEVEL.get()));
        sync(player);
    }

    public static boolean allocate(ServerPlayer player, String attribute) {
        CompoundTag data = get(player);
        if (data.getInt("points") <= 0) return false;
        int current = data.getInt(attribute);
        int cap = SoulConfig.MAX_ATTRIBUTE_POINTS.get();
        if (cap > 0 && current >= cap) return false;
        data.putInt(attribute, current + 1);
        data.putInt("points", data.getInt("points") - 1);
        sync(player);
        return true;
    }

    public static SyncProgressPacket snapshot(Player player) {
        CompoundTag data = get(player);
        int level = data.getInt("level");
        return new SyncProgressPacket(level, data.getInt("xp"), requiredXp(level), data.getInt("points"),
                data.getInt("strength"), data.getInt("agility"), data.getInt("endurance"),
                data.getInt("intelligence"));
    }

    public static void sync(Player player) {
        if (player instanceof ServerPlayer) NetworkHandler.sync((ServerPlayer) player);
    }
}
