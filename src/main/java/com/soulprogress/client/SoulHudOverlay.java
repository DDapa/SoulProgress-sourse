package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.SoulProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulHudOverlay {
    private static final int X = 8;
    private static final int Y = 8;
    private static final int WIDTH = 246;
    private static final int HEIGHT = 76;

    private SoulHudOverlay() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        PoseStack pose = event.getMatrixStack();
        AbstractClientPlayer player = (AbstractClientPlayer) minecraft.player;

        // Original compact HUD layout, refreshed with smooth rounded gold contours.
        roundedRect(pose, X - 2, Y - 2, WIDTH + 4, HEIGHT + 4, 8, 0xD908080B);
        roundedRect(pose, X, Y, WIDTH, HEIGHT, 7, 0xE91A1720);
        roundedRect(pose, X + 2, Y + 2, WIDTH - 4, HEIGHT - 4, 6, 0xFF76502A);
        roundedRect(pose, X + 3, Y + 3, WIDTH - 6, HEIGHT - 6, 5, 0xE91A1720);
        roundedRect(pose, X + 5, Y + 5, 50, 66, 6, 0xFFE0B45C);
        roundedRect(pose, X + 7, Y + 7, 46, 62, 4, 0xFF17131A);
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, X + 14, Y + 21, 0, 8, 8, 32, 32, 64, 64);
        GuiComponent.blit(pose, X + 14, Y + 21, 0, 40, 8, 32, 32, 64, 64);

        int textX = X + 62;
        minecraft.font.draw(pose, player.getGameProfile().getName(), textX, Y + 7, 0xFFF2E5C8);
        String levelText = "УРОВЕНЬ " + ClientProgressCache.level;
        minecraft.font.draw(pose, levelText, X + WIDTH - 78, Y + 7, 0xFFFFD477);

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        drawBar(pose, textX, Y + 23, 174, 13,
                health / maxHealth, 0xFF8F2028, 0xFFE33D43,
                "HP " + format(health) + "/" + format(maxHealth));

        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);
        drawBar(pose, textX, Y + 43, 174, 13,
                (float) xp / requiredXp, 0xFF4A286D, 0xFFB45BE8,
                "SOUL XP " + xp + "/" + requiredXp);

        minecraft.font.draw(pose, (xp * 100 / requiredXp) + "%", X + WIDTH - 27, Y + 59, 0xFFE5C8FF);
    }

    private static void drawBar(PoseStack pose, int x, int y, int width, int height,
                                float progress, int background, int fill, String label) {
        roundedRect(pose, x - 1, y - 1, width + 2, height + 2, 5, 0xFF070609);
        roundedRect(pose, x, y, width, height, 4, background);
        int filled = Mth.floor((width - 4) * Mth.clamp(progress, 0.0F, 1.0F));
        if (filled > 0) {
            roundedRect(pose, x + 2, y + 2, filled, height - 4, 3, fill);
            roundedRect(pose, x + 3, y + 2, Math.max(0, filled - 2), 2, 2, 0x55FFFFFF);
        }
        Minecraft.getInstance().font.draw(pose, label, x + 4, y + 3, 0xFFFFFFFF);
    }

    // Draw a rounded rectangle from horizontal scanlines for crisp GUI rendering.
    private static void roundedRect(PoseStack pose, int x, int y, int width, int height,
                                    int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.min(radius, Math.min(width, height) / 2);
        for (int row = 0; row < height; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5D;
                inset = r - Mth.floor(Math.sqrt(Math.max(0.0D, r * r - dy * dy)));
            } else if (row >= height - r) {
                double dy = row - (height - r) + 0.5D;
                inset = r - Mth.floor(Math.sqrt(Math.max(0.0D, r * r - dy * dy)));
            }
            GuiComponent.fill(pose, x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
