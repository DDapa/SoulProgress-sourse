package com.soulprogress;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SkillUpgradePacket {
    private final int skillId;

    public SkillUpgradePacket(int skillId) { this.skillId = skillId; }

    public static void encode(SkillUpgradePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.skillId);
    }

    public static SkillUpgradePacket decode(FriendlyByteBuf buf) {
        return new SkillUpgradePacket(buf.readVarInt());
    }

    public static void handle(SkillUpgradePacket msg, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            PlayerProgress.upgradeSkill(player, msg.skillId);
            NetworkHandler.sync(player);
        });
        ctx.setPacketHandled(true);
    }
}