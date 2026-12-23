package com.soulprogress;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RequestProgressPacket {
    public static void encode(RequestProgressPacket msg, FriendlyByteBuf buf) {}
    public static RequestProgressPacket decode(FriendlyByteBuf buf) { return new RequestProgressPacket(); }

    public static void handle(RequestProgressPacket msg, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) NetworkHandler.sync(player);
        });
        ctx.setPacketHandled(true);
    }
}
