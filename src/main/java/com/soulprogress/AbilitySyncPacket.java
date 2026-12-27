package com.soulprogress;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class AbilitySyncPacket {
    private final int cooldownTicks;
    private final int castTicks;

    public AbilitySyncPacket(int cooldownTicks, int castTicks) {
        this.cooldownTicks = cooldownTicks;
        this.castTicks = castTicks;
    }

    public static void encode(AbilitySyncPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.cooldownTicks);
        buf.writeVarInt(msg.castTicks);
    }

    public static AbilitySyncPacket decode(FriendlyByteBuf buf) {
        return new AbilitySyncPacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(AbilitySyncPacket msg, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ClientProgressCache.abilityCooldownTicks = msg.cooldownTicks;
            ClientProgressCache.abilityCastTicks = msg.castTicks;
        });
        ctx.setPacketHandled(true);
    }
}
