package com.soulprogress;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SoulConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue POINTS_PER_LEVEL;
    public static final ForgeConfigSpec.IntValue MAX_ATTRIBUTE_POINTS;
    public static final ForgeConfigSpec.IntValue BASE_XP;
    public static final ForgeConfigSpec.IntValue XP_PER_LEVEL;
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
        SPEC = BUILDER.build();
    }

    private SoulConfig() {}
}
