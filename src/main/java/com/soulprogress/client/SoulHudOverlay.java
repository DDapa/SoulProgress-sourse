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
    private static final int WIDTH = 202;
    private static final int HEIGHT = 62;

    private SoulHudOverlay() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        PoseStack pose = event.getMatrixStack();
        AbstractClientPlayer player = (AbstractClientPlayer) minecraft.player;

        // Layered dark metal backing and a fine double gold frame.
        GuiComponent.fill(pose, X - 2, Y - 2, X + WIDTH + 2, Y + HEIGHT + 2, 0xB8000000);
        GuiComponent.fill(pose, X, Y, X + WIDTH, Y + HEIGHT, 0xF20B0A10);
        GuiComponent.fill(pose, X + 1, Y + 1, X + WIDTH - 1, Y + HEIGHT - 1, 0xFF49321F);
        GuiComponent.fill(pose, X + 2, Y + 2, X + WIDTH - 2, Y + HEIGHT - 2, 0xF21A1720);
        GuiComponent.fill(pose, X + 4, Y + 3, X + WIDTH - 4, Y + 4, 0xFFFFD783);
        GuiComponent.fill(pose, X + 4, Y + HEIGHT - 4, X + WIDTH - 4, Y + HEIGHT - 3, 0xFF76502A);
        GuiComponent.fill(pose, X + 3, Y + 5, X + 4, Y + HEIGHT - 5, 0xFF76502A);
        GuiComponent.fill(pose, X + WIDTH - 4, Y + 5, X + WIDTH - 3, Y + HEIGHT - 5, 0xFF76502A);

        // Tiny ornamental corner studs.
        drawGem(pose, X + 5, Y + 5);
        drawGem(pose, X + WIDTH - 7, Y + 5);
        drawGem(pose, X + 5, Y + HEIGHT - 7);
        drawGem(pose, X + WIDTH - 7, Y + HEIGHT - 7);

        // Compact portrait with a beveled bronze frame.
        GuiComponent.fill(pose, X + 6, Y + 7, X + 49, Y + 56, 0xFF070609);
        GuiComponent.fill(pose, X + 7, Y + 8, X + 48, Y + 55, 0xFFB88A45);
        GuiComponent.fill(pose, X + 8, Y + 9, X + 47, Y + 54, 0xFF17131A);
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, X + 13, Y + 12, 0, 8, 8, 8, 8, 64, 64);
        GuiComponent.blit(pose, X + 13, Y + 12, 0, 40, 8, 8, 8, 64, 64);

        int textX = X + 55;
        int right = X + WIDTH - 9;
        String playerName = player.getGameProfile().getName();
        int maxNameWidth = 91;
        if (minecraft.font.width(playerName) > maxNameWidth) {
            playerName = minecraft.font.plainSubstrByWidth(playerName, maxNameWidth - 8) + "...";
        }
        minecraft.font.draw(pose, playerName, textX, Y + 7, 0xFFF4E8D0);

        String levelText = "LV " + ClientProgressCache.level;
        int levelWidth = minecraft.font.width(levelText);
        minecraft.font.draw(pose, levelText, right - levelWidth, Y + 7, 0xFFFFD477);

        GuiComponent.fill(pose, textX, Y + 17, right, Y + 18, 0xFF57412D);
        GuiComponent.fill(pose, textX, Y + 17, textX + 28, Y + 18, 0xFFE0B45C);

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        drawBar(pose, textX, Y + 22, 135, 9,
                health / maxHealth, 0xFF57151D, 0xFFD83A43,
                "HP  " + format(health) + " / " + format(maxHealth));

        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);
        drawBar(pose, textX, Y + 39, 135, 9,
                (float) xp / requiredXp, 0xFF321B4C, 0xFF9D50D0,
                "SOUL  " + xp + " / " + requiredXp);
    }

    private static void drawGem(PoseStack pose, int x, int y) {
        GuiComponent.fill(pose, x, y, x + 2, y + 2, 0xFFFFE6A3);
        GuiComponent.fill(pose, x + 1, y + 1, x + 2, y + 2, 0xFF9A632F);
    }

    private static void drawBar(PoseStack pose, int x, int y, int width, int height,
                                float progress, int background, int fill, String label) {
        GuiComponent.fill(pose, x - 1, y - 1, x + width + 1, y + height + 1, 0xFF050407);
        GuiComponent.fill(pose, x, y, x + width, y + height, background);
        int filled = Mth.floor((width - 2) * Mth.clamp(progress, 0.0F, 1.0F));
        if (filled > 0) {
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + height - 1, fill);
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + 3, 0x55FFFFFF);
        }
        Minecraft.getInstance().font.draw(pose, label, x + 3, y + 1, 0xFFF8F0E4);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
