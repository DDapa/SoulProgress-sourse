package com.soulprogress;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class PlayerProgress {
    private static final String ROOT = "SoulProgressData";
    private static final String MIGHTY_STRIKE_LEVEL = "skill_mighty_strike";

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
            data.putDouble("mana", SoulConfig.BASE_MANA.get());
            data.putInt(MIGHTY_STRIKE_LEVEL, 1);
            persistent.put(ROOT, data);
        }
        CompoundTag data = persistent.getCompound(ROOT);
        if (!data.contains("agility")) data.putInt("agility", data.getInt("speed"));
        if (!data.contains("mana")) data.putDouble("mana", getMaxMana(data));
        if (!data.contains(MIGHTY_STRIKE_LEVEL)) data.putInt(MIGHTY_STRIKE_LEVEL, 1);
        clampMana(data);
        return data;
    }

    private static float getMaxMana(CompoundTag data) {
        long maximum = (long) SoulConfig.BASE_MANA.get()
                + (long) data.getInt("intelligence") * SoulConfig.MANA_PER_INTELLIGENCE.get();
        return (float) Math.max(1L, Math.min(Integer.MAX_VALUE, maximum));
    }

    private static void clampMana(CompoundTag data) {
        double current = data.getDouble("mana");
        double maximum = getMaxMana(data);
        if (!Double.isFinite(current)) current = maximum;
        data.putDouble("mana", Math.max(0.0D, Math.min(maximum, current)));
    }

    public static float getMana(Player player) { return (float) get(player).getDouble("mana"); }
    public static float getMaxMana(Player player) { return getMaxMana(get(player)); }
    public static boolean hasMana(Player player, float amount) {
        return amount >= 0.0F && getMana(player) >= amount;
    }

    public static boolean consumeMana(Player player, float amount) {
        if (player.level.isClientSide || !Float.isFinite(amount) || amount < 0.0F) return false;
        CompoundTag data = get(player);
        double current = data.getDouble("mana");
        if (current + 0.0001D < amount) return false;
        data.putDouble("mana", Math.max(0.0D, current - amount));
        sync(player);
        return true;
    }

    public static float restoreMana(Player player, float amount) {
        if (player.level.isClientSide || !Float.isFinite(amount) || amount <= 0.0F) return 0.0F;
        CompoundTag data = get(player);
        double before = data.getDouble("mana");
        double after = Math.min(getMaxMana(data), before + amount);
        data.putDouble("mana", after);
        float restored = (float) (after - before);
        if (restored > 0.0F) sync(player);
        return restored;
    }

    public static void tickMana(Player player) {
        if (player.level.isClientSide) return;
        CompoundTag data = get(player);
        if (player.tickCount % 20 != 0) return;
        float regeneration = SoulConfig.MANA_REGEN_PER_SECOND.get().floatValue();
        if (regeneration > 0.0F) {
            double before = data.getDouble("mana");
            double after = Math.min(getMaxMana(data), before + regeneration);
            if (after > before) {
                data.putDouble("mana", after);
                sync(player);
            }
        }
    }

    public static void copy(Player from, Player to) {
        CompoundTag source = from.getPersistentData();
        if (source.contains(ROOT)) to.getPersistentData().put(ROOT, source.getCompound(ROOT).copy());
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

    public static boolean setLevel(ServerPlayer player, int targetLevel) {
        if (targetLevel < 1) return false;
        CompoundTag data = get(player);
        int currentLevel = data.getInt("level");
        if (targetLevel == currentLevel) return true;
        int pointsPerLevel = SoulConfig.POINTS_PER_LEVEL.get();
        if (targetLevel > currentLevel) {
            long gainedLevels = (long) targetLevel - currentLevel;
            data.putInt("points", (int) Math.min(Integer.MAX_VALUE,
                    (long) data.getInt("points") + gainedLevels * pointsPerLevel));
        } else {
            data.putInt("strength", 0);
            data.putInt("agility", 0);
            data.putInt("endurance", 0);
            data.putInt("intelligence", 0);
            long availablePoints = (long) (targetLevel - 1) * pointsPerLevel;
            data.putInt("points", (int) Math.min(Integer.MAX_VALUE, availablePoints));
            data.putInt("xp", Math.min(data.getInt("xp"), Math.max(0, requiredXp(targetLevel) - 1)));
        }
        data.putInt("level", targetLevel);
        clampMana(data);
        sync(player);
        return true;
    }

    public static boolean allocate(ServerPlayer player, String attribute) {
        CompoundTag data = get(player);
        if (data.getInt("points") <= 0) return false;
        int current = data.getInt(attribute);
        int cap = SoulConfig.MAX_ATTRIBUTE_POINTS.get();
        if (cap > 0 && current >= cap) return false;
        data.putInt(attribute, current + 1);
        data.putInt("points", data.getInt("points") - 1);
        clampMana(data);
        sync(player);
        return true;
    }

    public static int getSkillLevel(Player player, int skillId) {
        if (skillId == 0) return Math.max(1, Math.min(10, get(player).getInt(MIGHTY_STRIKE_LEVEL)));
        return 0;
    }

    public static int getSkillUnlockLevel(int skillId) {
        switch (skillId) {
            case 0: return 1;
            case 1: return 3;
            case 2: return 6;
            case 3: return 10;
            default: return Integer.MAX_VALUE;
        }
    }

    /** XP-point price for buying the next Mighty Strike level. */
    public static int getSkillUpgradeCost(int currentLevel) {
        if (currentLevel < 1 || currentLevel >= 10) return 0;
        int cost = 150;
        for (int level = 2; level < currentLevel + 1; level++) {
            cost = (int) Math.round(cost * 1.10D);
        }
        return cost;
    }

    public static double getNextSkillDamagePercent(int currentLevel) {
        if (currentLevel < 1) return 200.0D;
        return 200.0D * Math.pow(1.10D, currentLevel);
    }

    /** Exact cumulative damage percentage; no rounding is applied to combat damage. */
    public static double getSkillDamagePercent(int level) {
        if (level <= 1) return 200.0D;
        return 200.0D * Math.pow(1.10D, level - 1);
    }

    public static double getMightyStrikeDamageMultiplier(Player player) {
        return getSkillDamagePercent(getSkillLevel(player, 0)) / 100.0D;
    }

    /**
     * Returns the player's currently spendable vanilla XP points (level bar + progress).
     * Player.totalExperience is lifetime-earned XP and must never be used as a wallet.
     */
    public static int getAvailableVanillaXp(Player player) {
        int level = Math.max(0, player.experienceLevel);
        long total;
        if (level <= 16) {
            total = (long) level * level + 6L * level;
        } else if (level <= 31) {
            total = Math.round(2.5D * level * level - 40.5D * level + 360.0D);
        } else {
            total = Math.round(4.5D * level * level - 162.5D * level + 2220.0D);
        }
        int nextLevelCost = level >= 30 ? 112 + (level - 30) * 9
                : level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
        total += (long) Math.floor(player.experienceProgress * nextLevelCost);
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, total));
    }

    /** Purchases are validated and charged only on the server using currently spendable XP points. */
    public static boolean upgradeSkill(ServerPlayer player, int skillId) {
        CompoundTag data = get(player);
        int soulLevel = data.getInt("level");
        if (skillId != 0 || soulLevel < getSkillUnlockLevel(skillId)) return false;
        int currentLevel = getSkillLevel(player, skillId);
        if (currentLevel >= 10) return false;
        int cost = getSkillUpgradeCost(currentLevel);
        if (getAvailableVanillaXp(player) < cost) return false;
        player.giveExperiencePoints(-cost);
        data.putInt(MIGHTY_STRIKE_LEVEL, currentLevel + 1);
        sync(player);
        return true;
    }

    public static SyncProgressPacket snapshot(Player player) {
        CompoundTag data = get(player);
        int level = data.getInt("level");
        return new SyncProgressPacket(level, data.getInt("xp"), requiredXp(level), data.getInt("points"),
                data.getInt("strength"), data.getInt("agility"), data.getInt("endurance"),
                data.getInt("intelligence"), (float) data.getDouble("mana"), getMaxMana(data),
                getSkillLevel(player, 0), getAvailableVanillaXp(player));
    }

    public static void sync(Player player) {
        if (player instanceof ServerPlayer) NetworkHandler.sync((ServerPlayer) player);
    }
}