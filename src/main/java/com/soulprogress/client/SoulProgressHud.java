package com.soulprogress.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.SoulProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Compact SoulProgress status panel, styled to match the sapphire-and-gold
 * attribute screen while leaving the vanilla hotbar untouched.
 */
@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulProgressHud {
    private static final int PANEL_WIDTH = 198;
    private static final int PANEL_HEIGHT = 36;
    private static final int GOLD = 0xFFFFC34D;
    private static final int PALE_GOLD = 0xFFFFE6A6;
    private static final int NAVY = 0xF0081930;

    private SoulProgressHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) return;

        PoseStack pose = event.getMatrixStack();
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int left = (screenWidth - PANEL_WIDTH) / 2;
        // Keep the panel just above the vanilla hotbar and status bars.
        int top = screenHeight - 76;

        drawPanel(pose, minecraft, player, left, top);
    }

    private static void drawPanel(PoseStack pose, Minecraft minecraft, Player player,
                                  int left, int top) {
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        // Dark sapphire plaque with the same layered gold edging as the menus.
        GuiComponent.fill(pose, left, top, right, bottom, 0xEFB87924);
        GuiComponent.fill(pose, left + 1, top + 1, right - 1, bottom - 1, 0xFF392B20);
        GuiComponent.fill(pose, left + 2, top + 2, right - 2, bottom - 2, NAVY);
        GuiComponent.fill(pose, left + 4, top + 3, right - 4, top + 4, 0x884A83A8);

        drawLevelMedallion(pose, minecraft, left + 5, top + 5);

        int barLeft = left + 42;
        int barRight = right - 7;
        int barWidth = barRight - barLeft;

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Math.max(0.0F, Math.min(maxHealth, player.getHealth()));
        drawBar(pose, barLeft, top + 7, barWidth, 9,
                health / maxHealth, 0xFFB9363E, 0xFF5C1D2A);
        String hpText = String.format(java.util.Locale.ROOT, "%.0f / %.0f HP", health, maxHealth);
        int hpTextX = barLeft + (barWidth - minecraft.font.width(hpText)) / 2;
        minecraft.font.drawShadow(pose, hpText, hpTextX, top + 7, 0xFFFFFFFF);

        int required = Math.max(1, ClientProgressCache.requiredXp);
        float xpProgress = Math.max(0.0F, Math.min(1.0F,
                ClientProgressCache.xp / (float) required));
        drawBar(pose, barLeft, top + 22, barWidth, 6,
                xpProgress, 0xFF9661D0, 0xFF34214D);
        String xpText = "SOUL XP  " + ClientProgressCache.xp + " / " + ClientProgressCache.requiredXp;
        minecraft.font.drawShadow(pose, xpText, barLeft + 2, top + 14, 0xFFE9DDF7);
    }

    private static void drawLevelMedallion(PoseStack pose, Minecraft minecraft, int x, int y) {
        GuiComponent.fill(pose, x, y, x + 31, y + 27, 0xFFFFC34D);
        GuiComponent.fill(pose, x + 1, y + 1, x + 30, y + 26, 0xFF72502A);
        GuiComponent.fill(pose, x + 3, y + 2, x + 28, y + 24, 0xFF0B2542);
        GuiComponent.fill(pose, x + 5, y + 3, x + 26, y + 4, 0xFF4A83A8);
        String level = String.valueOf(ClientProgressCache.level);
        int textX = x + (31 - minecraft.font.width(level)) / 2;
        minecraft.font.drawShadow(pose, level, textX, y + 6, PALE_GOLD);
        String label = "УР.";
        int labelX = x + (31 - minecraft.font.width(label)) / 2;
        minecraft.font.drawShadow(pose, label, labelX, y + 17, 0xFFBFD8F5);
    }

    private static void drawBar(PoseStack pose, int x, int y, int width, int height,
                                float progress, int fill, int empty) {
        GuiComponent.fill(pose, x, y, x + width, y + height, 0xFF050A12);
        GuiComponent.fill(pose, x + 1, y + 1, x + width - 1, y + height - 1, empty);
        int innerWidth = width - 2;
        int filled = Math.max(0, Math.min(innerWidth, Math.round(innerWidth * progress)));
        if (filled > 0) {
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + height - 1, fill);
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + 2, 0x66FFFFFF);
        }
        GuiComponent.fill(pose, x, y, x + width, y + 1, GOLD);
        GuiComponent.fill(pose, x, y + height - 1, x + width, y + height, 0xFF80521F);
    }
}
