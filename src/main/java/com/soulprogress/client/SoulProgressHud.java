package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.SoulProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Decorative SoulProgress HUD; all values and bar fills are rendered live. */
@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulProgressHud {
    private static final ResourceLocation FRAME = new ResourceLocation(
            SoulProgress.MOD_ID, "textures/gui/soulprogress_hud.png");
    private static final int PANEL_WIDTH = 220;
    private static final int PANEL_HEIGHT = 80;
    private static final int TEXTURE_WIDTH = 512;
    private static final int TEXTURE_HEIGHT = 186;

    private SoulProgressHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) return;

        int left = event.getWindow().getGuiScaledWidth() - PANEL_WIDTH - 8;
        int top = 8;
        drawPanel(event.getMatrixStack(), minecraft, player, left, top);
    }

    private static void drawPanel(PoseStack pose, Minecraft minecraft, Player player,
                                  int left, int top) {
        // Dynamic fills are drawn first so the PNG remains purely decorative.
        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Math.max(0.0F, Math.min(maxHealth, player.getHealth()));
        float healthProgress = health / maxHealth;
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        float xpProgress = Math.max(0.0F, Math.min(1.0F,
                ClientProgressCache.xp / (float) requiredXp));

        drawDynamicBar(pose, left + 59, top + 16, 155, 17,
                healthProgress, 0xFFE13D38, 0xFF142A3A);
        drawDynamicBar(pose, left + 59, top + 49, 155, 17,
                xpProgress, 0xFF9B55E8, 0xFF14243A);

        RenderSystem.setShaderTexture(0, FRAME);
        GuiComponent.blit(pose, left, top, 0, 0, PANEL_WIDTH, PANEL_HEIGHT,
                TEXTURE_WIDTH, TEXTURE_HEIGHT);

        String level = String.valueOf(ClientProgressCache.level);
        drawCentered(minecraft, pose, level, left + 73, top + 36, 0xFFFFE6A6);
        minecraft.font.drawShadow(pose, player.getName().getString(), left + 61, top + 4, 0xFFFFE8C2);

        String hpText = String.format(java.util.Locale.ROOT, "HP %.0f/%.0f",
                health, maxHealth);
        drawCentered(minecraft, pose, hpText, left + 136, top + 21, 0xFFFFFFFF);

        String xpText = "SOUL XP " + ClientProgressCache.xp + " / " + requiredXp;
        drawCentered(minecraft, pose, xpText, left + 136, top + 54, 0xFFF4E8FF);
    }

    private static void drawDynamicBar(PoseStack pose, int x, int y, int width, int height,
                                       float progress, int fill, int empty) {
        GuiComponent.fill(pose, x, y, x + width, y + height, empty);
        int filled = Math.max(0, Math.min(width, Math.round(width * progress)));
        if (filled > 0) {
            GuiComponent.fill(pose, x, y, x + filled, y + height, fill);
            GuiComponent.fill(pose, x, y, x + filled, y + 2, 0x55FFFFFF);
        }
    }

    private static void drawCentered(Minecraft minecraft, PoseStack pose, String value,
                                     int centerX, int y, int color) {
        minecraft.font.drawShadow(pose, value,
                centerX - minecraft.font.width(value) / 2.0F, y, color);
    }
}
