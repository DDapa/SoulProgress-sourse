package com.soulprogress;

import com.soulprogress.client.DamageNumberOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Sends actual post-mitigation damage to clients tracking the damaged entity. */
public class DamageNumberPacket {
    private final int entityId;
    private final float amount;

    public DamageNumberPacket(int entityId, float amount) {
        this.entityId = entityId;
        this.amount = amount;
    }

    public static void encode(DamageNumberPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId);
        buffer.writeFloat(message.amount);
    }

    public static DamageNumberPacket decode(FriendlyByteBuf buffer) {
        return new DamageNumberPacket(buffer.readVarInt(), buffer.readFloat());
    }

    public static void handle(DamageNumberPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> DamageNumberOverlay.add(message.entityId, message.amount)));
        context.setPacketHandled(true);
    }
}
