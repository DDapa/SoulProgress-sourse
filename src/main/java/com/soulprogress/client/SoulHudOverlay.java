package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.SoulProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import com.mojang.math.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Locale;

@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulHudOverlay {
    private static final int X = 8, Y = 8, WIDTH = 252, HEIGHT = 70;
    private SoulHudOverlay() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        PoseStack pose = event.getMatrixStack();
        AbstractClientPlayer player = (AbstractClientPlayer) mc.player;

        // Swept, tapered dark-gold nameplate rather than a rectangular card.
        taperedPlate(pose, X + 35, Y + 10, WIDTH - 38, 55, 0xFF08070B);
        taperedPlate(pose, X + 39, Y + 12, WIDTH - 46, 51, 0xFF4A321D);
        taperedPlate(pose, X + 41, Y + 14, WIDTH - 50, 47, 0xE8171218);
        GuiComponent.fill(pose, X + 65, Y + 15, X + WIDTH - 20, Y + 16, 0xFFFFD783);
        GuiComponent.fill(pose, X + 70, Y + 62, X + WIDTH - 22, Y + 63, 0xFF80552D);
        GuiComponent.fill(pose, X + 42, Y + 11, X + 46, Y + 13, 0xFFFFE6A3);
        GuiComponent.fill(pose, X + WIDTH - 16, Y + 11, X + WIDTH - 12, Y + 13, 0xFFFFE6A3);
        ornament(pose, X + WIDTH - 19, Y + 31);

        // Circular portrait medallion with concentric antique-gold rings.
        disc(pose, X + 31, Y + 35, 33, 0xFF080609);
        disc(pose, X + 31, Y + 35, 31, 0xFF6D4826);
        disc(pose, X + 31, Y + 35, 29, 0xFFFFD783);
        disc(pose, X + 31, Y + 35, 26, 0xFF171018);
        disc(pose, X + 31, Y + 35, 23, 0xFF09070A);
        // Render the actual 3D player head model using the player's skin.
        renderPlayerHead(mc, pose, player, X + 31, Y + 35);

        // Small level seal hangs from the portrait medallion.
        disc(pose, X + 31, Y + 65, 12, 0xFF080609);
        disc(pose, X + 31, Y + 65, 10, 0xFFB88443);
        disc(pose, X + 31, Y + 65, 8, 0xFF171018);
        String level = String.valueOf(ClientProgressCache.level);
        mc.font.draw(pose, level, X + 31 - mc.font.width(level) / 2, Y + 61, 0xFFFFE7B0);

        int textX = X + 69, barWidth = 165, right = textX + barWidth;
        String name = player.getGameProfile().getName();
        if (mc.font.width(name) > 126) name = mc.font.plainSubstrByWidth(name, 118) + "...";
        mc.font.draw(pose, name, textX + 2, Y + 12, 0xFFFFEBD0);
        String levelLabel = "УРОВЕНЬ " + ClientProgressCache.level;
        mc.font.draw(pose, levelLabel, right - mc.font.width(levelLabel), Y + 12, 0xFFFFD477);
        GuiComponent.fill(pose, textX, Y + 23, right - 4, Y + 24, 0xFF654528);
        ornament(pose, textX + 79, Y + 21);

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        classicBar(pose, textX, Y + 29, barWidth, 12, health / maxHealth,
                0xFF64151B, 0xFFE13B3E, "❤  " + format(health) + " / " + format(maxHealth));
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);
        classicBar(pose, textX + 5, Y + 47, barWidth - 10, 10, (float) xp / requiredXp,
                0xFF392052, 0xFF9C4BD0, "✦  " + xp + " / " + requiredXp);
    }

    // Render the player's real 3D head model into the HUD portrait.
    @SuppressWarnings("unchecked")
    private static void renderPlayerHead(Minecraft mc, PoseStack guiPose,
                                         AbstractClientPlayer player, int centerX, int centerY) {
        if (!(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        model.setupAnim(player, 0.0F, 0.0F, player.tickCount, 0.0F, 0.0F);
        model.head.yRot = 0.0F;
        model.head.xRot = 0.0F;
        model.head.zRot = 0.0F;

        guiPose.pushPose();
        guiPose.translate(centerX, centerY - 120.0D, 120.0D);
        guiPose.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        guiPose.scale(30.0F, -30.0F, 30.0F);
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        VertexConsumer vertices = mc.renderBuffers().bufferSource()
                .getBuffer(RenderType.entityCutoutNoCull(player.getSkinTextureLocation()));
        model.head.render(guiPose, vertices, 15728880, OverlayTexture.NO_OVERLAY);
        model.hat.render(guiPose, vertices, 15728880, OverlayTexture.NO_OVERLAY);
        mc.renderBuffers().bufferSource().endBatch(RenderType.entityCutoutNoCull(player.getSkinTextureLocation()));
        guiPose.popPose();
        maskPortraitCorners(guiPose, centerX, centerY, 23);
    }

    // Mask the parts of the enlarged 3D head that extend beyond the circular portrait.
    private static void maskPortraitCorners(PoseStack pose, int cx, int cy, int radius) {
        for (int dy = -radius; dy <= radius; dy++) {
            int half = Mth.floor(Math.sqrt(radius * radius - dy * dy));
            GuiComponent.fill(pose, cx - radius - 1, cy + dy, cx - half, cy + dy + 1, 0xFF09070A);
            GuiComponent.fill(pose, cx + half + 1, cy + dy, cx + radius + 2, cy + dy + 1, 0xFF09070A);
        }
    }

    // Row-based circles create smooth stepped medallions using the game's pixel-art style.
    private static void disc(PoseStack pose, int cx, int cy, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int half = Mth.floor(Math.sqrt(radius * radius - dy * dy));
            GuiComponent.fill(pose, cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    // Tapered silhouette with pointed ends, built from narrow horizontal rows.
    private static void taperedPlate(PoseStack pose, int x, int y, int width, int height, int color) {
        int tip = 9;
        for (int row = 0; row < height; row++) {
            int inset = row < tip ? tip - row : (row >= height - tip ? row - (height - tip) + 1 : 0);
            GuiComponent.fill(pose, x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    private static void ornament(PoseStack pose, int x, int y) {
        GuiComponent.fill(pose, x + 2, y, x + 4, y + 2, 0xFFFFE6A3);
        GuiComponent.fill(pose, x + 1, y + 2, x + 5, y + 4, 0xFFB88443);
        GuiComponent.fill(pose, x + 2, y + 2, x + 4, y + 3, 0xFFFFF0C2);
    }

    private static void classicBar(PoseStack pose, int x, int y, int width, int height,
                                   float progress, int background, int fill, String label) {
        taperedPlate(pose, x - 2, y - 2, width + 4, height + 4, 0xFF070509);
        taperedPlate(pose, x - 1, y - 1, width + 2, height + 2, 0xFFB88443);
        taperedPlate(pose, x, y, width, height, background);
        int inset = 4;
        int filled = Mth.floor((width - inset * 2) * Mth.clamp(progress, 0.0F, 1.0F));
        if (filled > 0) {
            GuiComponent.fill(pose, x + inset, y + 1, x + inset + filled, y + height - 1, fill);
            GuiComponent.fill(pose, x + inset, y + 1, x + inset + filled, y + 3, 0x55FFFFFF);
        }
        int labelX = x + (width - Minecraft.getInstance().font.width(label)) / 2;
        Minecraft.getInstance().font.draw(pose, label, labelX, y + (height - 8) / 2, 0xFFFFF5E8);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
