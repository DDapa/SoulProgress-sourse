package com.soulprogress;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncProgressPacket {
    public final int level, xp, requiredXp, points, strength, agility, endurance, intelligence;

    public SyncProgressPacket(int level, int xp, int requiredXp, int points,
                              int strength, int agility, int endurance, int intelligence) {
        this.level = level;
        this.xp = xp;
        this.requiredXp = requiredXp;
        this.points = points;
        this.strength = strength;
        this.agility = agility;
        this.endurance = endurance;
        this.intelligence = intelligence;
    }

    public static SyncProgressPacket from(ServerPlayer player) {
        return PlayerProgress.snapshot(player);
    }

    public static void encode(SyncProgressPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.level);
        buf.writeVarInt(msg.xp);
        buf.writeVarInt(msg.requiredXp);
        buf.writeVarInt(msg.points);
        buf.writeVarInt(msg.strength);
        buf.writeVarInt(msg.agility);
        buf.writeVarInt(msg.endurance);
        buf.writeVarInt(msg.intelligence);
    }

    public static SyncProgressPacket decode(FriendlyByteBuf buf) {
        return new SyncProgressPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SyncProgressPacket msg, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> ClientProgressCache.update(msg));
        context.get().setPacketHandled(true);
    }
}
