package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.SoulProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulProgressHud {
    private static final ResourceLocation FRAME = new ResourceLocation(
            SoulProgress.MOD_ID, "textures/gui/soulprogress_hud.png");

    // Compact top-left HUD; source art keeps its original 2048:705 aspect ratio.
    private static final int WIDTH = 256;
    private static final int HEIGHT = 88;
    private static final int TEXTURE_WIDTH = 2048;
    private static final int TEXTURE_HEIGHT = 705;

    private SoulProgressHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        LocalPlayer player = mc.player;
        PoseStack pose = event.getMatrixStack();
        int x = 6;
        int y = 6;

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);

        // Draw the complete frame first, then draw live bars and player data over it.
        RenderSystem.setShaderTexture(0, FRAME);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        GuiComponent.blit(pose, x, y, WIDTH, HEIGHT, 0, 0,
                TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);

        // Inner channels of the two ornamental bars.
        drawBar(pose, x + 72, y + 23, 174, 11, health / maxHealth, 0xFFE12F2B);
        drawBar(pose, x + 72, y + 51, 174, 10, (float) xp / requiredXp, 0xFF8738C9);

        // Player face, clipped visually to the portrait medallion.
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, x + 28, y + 18, 8, 8, 34, 34, 64, 64);

        // Text is drawn last so it stays legible above the fills and frame.
        mc.font.drawShadow(pose, player.getGameProfile().getName(),
                x + 92, y + 9, 0xFFFFE8C2);
        drawCentered(mc, pose, format(health) + " / " + format(maxHealth),
                x + 160, y + 23, 0xFFFFFFFF);
        drawCentered(mc, pose, xp + " / " + requiredXp,
                x + 160, y + 50, 0xFFFFFFFF);
        drawCentered(mc, pose, String.valueOf(ClientProgressCache.level),
                x + 59, y + 70, 0xFFFFFFFF);
    }

    private static void drawBar(PoseStack pose, int x, int y, int width, int height,
                                float progress, int color) {
        int filled = Mth.clamp(Math.round(width * progress), 0, width);
        if (filled <= 0) return;
        GuiComponent.fill(pose, x, y, x + filled, y + height, color);
        GuiComponent.fill(pose, x, y, x + filled, y + 2, 0x55FFFFFF);
    }

    private static void drawCentered(Minecraft mc, PoseStack pose, String value,
                                     int centerX, int y, int color) {
        mc.font.drawShadow(pose, value, centerX - mc.font.width(value) / 2.0F, y, color);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
