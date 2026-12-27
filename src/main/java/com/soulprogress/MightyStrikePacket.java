package com.soulprogress;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class MightyStrikePacket {
    public static void encode(MightyStrikePacket msg, FriendlyByteBuf buf) { }

    public static MightyStrikePacket decode(FriendlyByteBuf buf) {
        return new MightyStrikePacket();
    }

    public static void handle(MightyStrikePacket msg, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) MightyStrike.activate(player);
        });
        ctx.setPacketHandled(true);
    }
}
