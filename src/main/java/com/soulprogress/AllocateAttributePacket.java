package com.soulprogress;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AllocateAttributePacket {
    private final int attributeId;

    public AllocateAttributePacket(int attributeId) {
        this.attributeId = attributeId;
    }

    public static void encode(AllocateAttributePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.attributeId);
    }

    public static AllocateAttributePacket decode(FriendlyByteBuf buf) {
        return new AllocateAttributePacket(buf.readVarInt());
    }

    public static void handle(AllocateAttributePacket msg, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            String key;
            switch (msg.attributeId) {
                case 0: key = "strength"; break;
                case 1: key = "agility"; break;
                case 2: key = "endurance"; break;
                case 3: key = "intelligence"; break;
                default: return;
            }
            PlayerProgress.allocate(player, key);
        });
        ctx.setPacketHandled(true);
    }
}
