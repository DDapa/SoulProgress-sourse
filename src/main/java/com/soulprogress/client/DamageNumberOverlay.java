package com.soulprogress.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.soulprogress.SoulProgress;
import com.soulprogress.DamageNumberPacket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Renders short-lived floating combat labels above entities. */
@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT)
public final class DamageNumberOverlay {
    private static final Map<Integer, DamageNumber> NUMBERS = new ConcurrentHashMap<>();
    private static final long LIFETIME_MS = 900L;

    private DamageNumberOverlay() {}

    public static void add(int entityId, float amount, int resultType) {
        if (resultType != DamageNumberPacket.MISS && (amount <= 0.0F || !Float.isFinite(amount))) return;
        NUMBERS.put(entityId, new DamageNumber(amount, resultType, System.currentTimeMillis()));
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        int id = event.getEntity().getId();
        DamageNumber number = NUMBERS.get(id);
        if (number == null) return;

        long age = System.currentTimeMillis() - number.createdAt;
        if (age >= LIFETIME_MS || event.getEntity().isRemoved()) {
            NUMBERS.remove(id);
            return;
        }

        float progress = age / (float) LIFETIME_MS;
        float rise = progress * 0.65F;
        float alpha = 1.0F - progress;
        String label;
        int baseColor;
        if (number.resultType == DamageNumberPacket.MISS) {
            label = "Промах";
            baseColor = 0x00B8B8B8;
        } else if (number.resultType == DamageNumberPacket.CRITICAL) {
            label = String.format(java.util.Locale.ROOT, "КРИТ! %.1f", number.amount);
            baseColor = 0x00FF4545;
        } else {
            label = String.format(java.util.Locale.ROOT, "%.1f", number.amount);
            baseColor = 0x00FFD45A;
        }

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0.0D, event.getEntity().getBbHeight() + 0.35D + rise, 0.0D);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(-0.025F, -0.025F, 0.025F);

        int color = ((int)(alpha * 255.0F) << 24) | baseColor;
        float x = -mc.font.width(label) / 2.0F;
        MultiBufferSource buffer = event.getMultiBufferSource();
        mc.font.drawInBatch(label, x, 0.0F, color, false, pose.last().pose(),
                buffer, false, 0, event.getPackedLight());
        pose.popPose();
    }

    private static final class DamageNumber {
        private final float amount;
        private final int resultType;
        private final long createdAt;

        private DamageNumber(float amount, int resultType, long createdAt) {
            this.amount = amount;
            this.resultType = resultType;
            this.createdAt = createdAt;
        }
    }
}
