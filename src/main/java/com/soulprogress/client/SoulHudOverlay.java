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
    private static final int X = 8, Y = 8, WIDTH = 248, HEIGHT = 72;
    private SoulHudOverlay() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        PoseStack pose = event.getMatrixStack();
        AbstractClientPlayer player = (AbstractClientPlayer) mc.player;

        // Dark lacquer plate, raised title rail and layered antique-gold trim.
        GuiComponent.fill(pose, X - 3, Y - 3, X + WIDTH + 3, Y + HEIGHT + 3, 0x90000000);
        GuiComponent.fill(pose, X, Y + 5, X + WIDTH, Y + HEIGHT - 3, 0xFF3B2818);
        GuiComponent.fill(pose, X + 2, Y + 7, X + WIDTH - 2, Y + HEIGHT - 5, 0xE909080C);
        GuiComponent.fill(pose, X + 42, Y, X + WIDTH - 7, Y + 24, 0xFF9A6A32);
        GuiComponent.fill(pose, X + 44, Y + 2, X + WIDTH - 9, Y + 22, 0xFF171018);
        GuiComponent.fill(pose, X + 48, Y + 4, X + WIDTH - 13, Y + 5, 0xFF6D4A2A);
        GuiComponent.fill(pose, X + 3, Y + 8, X + 4, Y + HEIGHT - 7, 0xFFFFD783);
        GuiComponent.fill(pose, X + WIDTH - 4, Y + 8, X + WIDTH - 3, Y + HEIGHT - 7, 0xFF8A5B2C);
        GuiComponent.fill(pose, X + 48, Y + HEIGHT - 5, X + WIDTH - 8, Y + HEIGHT - 4, 0xFFB88443);
        ornament(pose, X + 43, Y + 2);
        ornament(pose, X + WIDTH - 12, Y + 2);
        ornament(pose, X + WIDTH - 12, Y + HEIGHT - 10);

        // Character portrait in a layered medallion frame.
        GuiComponent.fill(pose, X + 2, Y + 8, X + 59, Y + 66, 0xFF080609);
        GuiComponent.fill(pose, X + 4, Y + 6, X + 57, Y + 64, 0xFF76502A);
        GuiComponent.fill(pose, X + 6, Y + 8, X + 55, Y + 62, 0xFFFFD783);
        GuiComponent.fill(pose, X + 8, Y + 10, X + 53, Y + 60, 0xFF171018);
        GuiComponent.fill(pose, X + 10, Y + 12, X + 51, Y + 58, 0xFF080609);
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, X + 18, Y + 16, 0, 8, 8, 8, 8, 64, 64);
        GuiComponent.blit(pose, X + 18, Y + 16, 0, 40, 8, 8, 8, 64, 64);

        // Overlapping level medallion.
        GuiComponent.fill(pose, X + 19, Y + 52, X + 43, Y + 69, 0xFF09070A);
        GuiComponent.fill(pose, X + 20, Y + 51, X + 42, Y + 67, 0xFFB88443);
        GuiComponent.fill(pose, X + 22, Y + 53, X + 40, Y + 65, 0xFF171018);
        String level = String.valueOf(ClientProgressCache.level);
        mc.font.draw(pose, level, X + 31 - mc.font.width(level) / 2, Y + 55, 0xFFFFE7B0);

        int textX = X + 68, barWidth = 169, right = X + 68 + 169;
        String name = player.getGameProfile().getName();
        if (mc.font.width(name) > 130) name = mc.font.plainSubstrByWidth(name, 122) + "...";
        mc.font.draw(pose, name, textX + 2, Y + 7, 0xFFFFEBD0);
        String levelLabel = "УРОВЕНЬ " + ClientProgressCache.level;
        mc.font.draw(pose, levelLabel, right - mc.font.width(levelLabel), Y + 7, 0xFFFFD477);
        GuiComponent.fill(pose, textX, Y + 19, right, Y + 20, 0xFF634528);
        GuiComponent.fill(pose, textX + 72, Y + 19, textX + 96, Y + 20, 0xFFE0B45C);
        ornament(pose, textX + 82, Y + 17);

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        classicBar(pose, textX, Y + 25, barWidth, 13, health / maxHealth,
                0xFF6B151B, 0xFFE13B3E, "❤  " + format(health) + " / " + format(maxHealth));
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);
        classicBar(pose, textX, Y + 45, barWidth, 11, (float) xp / requiredXp,
                0xFF392052, 0xFF9C4BD0, "✦  " + xp + " / " + requiredXp);
    }

    private static void ornament(PoseStack pose, int x, int y) {
        GuiComponent.fill(pose, x + 2, y, x + 4, y + 2, 0xFFFFE6A3);
        GuiComponent.fill(pose, x + 1, y + 2, x + 5, y + 4, 0xFFB88443);
        GuiComponent.fill(pose, x + 2, y + 2, x + 4, y + 3, 0xFFFFF0C2);
    }

    private static void classicBar(PoseStack pose, int x, int y, int width, int height,
                                   float progress, int background, int fill, String label) {
        GuiComponent.fill(pose, x - 2, y - 2, x + width + 2, y + height + 2, 0xFF070509);
        GuiComponent.fill(pose, x - 1, y - 1, x + width + 1, y + height + 1, 0xFF9B6B38);
        GuiComponent.fill(pose, x, y, x + width, y + height, background);
        int filled = Mth.floor((width - 2) * Mth.clamp(progress, 0.0F, 1.0F));
        if (filled > 0) {
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + height - 1, fill);
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + 3, 0x55FFFFFF);
            GuiComponent.fill(pose, x + 1, y + height - 2, x + 1 + filled, y + height - 1, 0x55300000);
        }
        int labelX = x + (width - Minecraft.getInstance().font.width(label)) / 2;
        Minecraft.getInstance().font.draw(pose, label, labelX, y + (height - 8) / 2, 0xFFFFF5E8);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
