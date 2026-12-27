package com.soulprogress;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SoulConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue POINTS_PER_LEVEL;
    public static final ForgeConfigSpec.IntValue MAX_ATTRIBUTE_POINTS;
    public static final ForgeConfigSpec.IntValue BASE_XP;
    public static final ForgeConfigSpec.IntValue XP_PER_LEVEL;
    public static final ForgeConfigSpec.IntValue BASE_MANA;
    public static final ForgeConfigSpec.IntValue MANA_PER_INTELLIGENCE;
    public static final ForgeConfigSpec.DoubleValue MANA_REGEN_PER_SECOND;
    public static final ForgeConfigSpec.IntValue HIT_CHANCE;
    public static final ForgeConfigSpec.IntValue CRITICAL_CHANCE;
    public static final ForgeConfigSpec.DoubleValue CRITICAL_MULTIPLIER;
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("progression");
        POINTS_PER_LEVEL = BUILDER.comment("Character attribute points awarded for each Soul level.")
                .defineInRange("pointsPerLevel", 5, 0, 1000);
        BASE_XP = BUILDER.comment("Base Soul XP required for the next level.")
                .defineInRange("baseXp", 100, 1, 1000000);
        XP_PER_LEVEL = BUILDER.comment("Additional XP requirement per current level.")
                .defineInRange("xpPerLevel", 50, 0, 1000000);
        BUILDER.pop();

        BUILDER.push("attributes");
        MAX_ATTRIBUTE_POINTS = BUILDER.comment("Maximum allocated points per attribute; 0 means unlimited.")
                .defineInRange("maxAttributePoints", 0, 0, 1000000);
        BUILDER.pop();

        BUILDER.push("mana");
        BASE_MANA = BUILDER.comment("Base maximum mana before Intelligence bonuses.")
                .defineInRange("baseMana", 100, 1, 1000000);
        MANA_PER_INTELLIGENCE = BUILDER.comment("Maximum mana gained for each Intelligence point.")
                .defineInRange("manaPerIntelligence", 5, 0, 1000000);
        MANA_REGEN_PER_SECOND = BUILDER.comment("Mana restored every second. Set to 0 to disable natural regeneration.")
                .defineInRange("manaRegenPerSecond", 1.0D, 0.0D, 100000.0D);
        BUILDER.pop();

        BUILDER.push("combat");
        HIT_CHANCE = BUILDER.comment("Chance for a player attack to hit, in percent.")
                .defineInRange("hitChance", 95, 0, 100);
        CRITICAL_CHANCE = BUILDER.comment("Chance for a successful player attack to be critical, in percent.")
                .defineInRange("criticalChance", 10, 0, 100);
        CRITICAL_MULTIPLIER = BUILDER.comment("Damage multiplier applied to critical hits.")
                .defineInRange("criticalMultiplier", 1.5D, 1.0D, 10.0D);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private SoulConfig() {}
}
