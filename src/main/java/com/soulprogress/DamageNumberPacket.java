package com.soulprogress;

import com.soulprogress.client.DamageNumberOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Sends combat result labels to clients tracking the damaged entity. */
public class DamageNumberPacket {
    public static final int NORMAL = 0;
    public static final int CRITICAL = 1;
    public static final int MISS = 2;

    private final int entityId;
    private final float amount;
    private final int resultType;

    public DamageNumberPacket(int entityId, float amount) {
        this(entityId, amount, NORMAL);
    }

    public DamageNumberPacket(int entityId, float amount, int resultType) {
        this.entityId = entityId;
        this.amount = amount;
        this.resultType = resultType;
    }

    public static void encode(DamageNumberPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId);
        buffer.writeFloat(message.amount);
        buffer.writeVarInt(message.resultType);
    }

    public static DamageNumberPacket decode(FriendlyByteBuf buffer) {
        return new DamageNumberPacket(buffer.readVarInt(), buffer.readFloat(), buffer.readVarInt());
    }

    public static void handle(DamageNumberPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> DamageNumberOverlay.add(message.entityId, message.amount, message.resultType)));
        context.setPacketHandled(true);
    }
}
