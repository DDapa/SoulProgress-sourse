package com.soulprogress;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SoulProgress.MOD_ID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals
    );
    private static int packetId = 0;

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.registerMessage(packetId++, SyncProgressPacket.class,
                SyncProgressPacket::encode, SyncProgressPacket::decode, SyncProgressPacket::handle);
        CHANNEL.registerMessage(packetId++, AllocateAttributePacket.class,
                AllocateAttributePacket::encode, AllocateAttributePacket::decode, AllocateAttributePacket::handle);
        CHANNEL.registerMessage(packetId++, RequestProgressPacket.class,
                RequestProgressPacket::encode, RequestProgressPacket::decode, RequestProgressPacket::handle);
        CHANNEL.registerMessage(packetId++, DamageNumberPacket.class,
                DamageNumberPacket::encode, DamageNumberPacket::decode, DamageNumberPacket::handle);
        CHANNEL.registerMessage(packetId++, MightyStrikePacket.class,
                MightyStrikePacket::encode, MightyStrikePacket::decode, MightyStrikePacket::handle);
        CHANNEL.registerMessage(packetId++, AbilitySyncPacket.class,
                AbilitySyncPacket::encode, AbilitySyncPacket::decode, AbilitySyncPacket::handle);
        CHANNEL.registerMessage(packetId++, SkillUpgradePacket.class,
                SkillUpgradePacket::encode, SkillUpgradePacket::decode, SkillUpgradePacket::handle);
    }

    public static void sync(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), SyncProgressPacket.from(player));
    }
}
