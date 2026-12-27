package com.soulprogress;

public final class ClientProgressCache {
    public static int level = 1;
    public static int xp;
    public static int requiredXp = 150;
    public static int points;
    public static int strength;
    public static int agility;
    public static int endurance;
    public static int intelligence;
    public static float mana = 100.0F;
    public static float maxMana = 100.0F;
    public static int mightyStrikeLevel = 1;
    public static int vanillaXpPoints;
    public static float abilityCooldownTicks;
    public static float abilityCastTicks;

    private ClientProgressCache() {}

    public static void update(SyncProgressPacket msg) {
        level = msg.level;
        xp = msg.xp;
        requiredXp = msg.requiredXp;
        points = msg.points;
        strength = msg.strength;
        agility = msg.agility;
        endurance = msg.endurance;
        intelligence = msg.intelligence;
        mana = msg.mana;
        maxMana = msg.maxMana;
        mightyStrikeLevel = msg.mightyStrikeLevel;
        vanillaXpPoints = msg.vanillaXpPoints;
    }
}