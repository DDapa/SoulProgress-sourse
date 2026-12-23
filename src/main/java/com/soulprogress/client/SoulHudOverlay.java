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

        // Dark backing, layered bronze/gold frame and portrait plate.
        GuiComponent.fill(pose, X - 2, Y - 2, X + WIDTH + 2, Y + HEIGHT + 2, 0xD908080B);
        GuiComponent.fill(pose, X, Y, X + WIDTH, Y + HEIGHT, 0xE91A1720);
        GuiComponent.fill(pose, X + 2, Y + 2, X + WIDTH - 2, Y + 3, 0xFFE0B45C);
        GuiComponent.fill(pose, X + 2, Y + HEIGHT - 3, X + WIDTH - 2, Y + HEIGHT - 2, 0xFF76502A);
        GuiComponent.fill(pose, X + 2, Y + 3, X + 3, Y + HEIGHT - 3, 0xFF76502A);
        GuiComponent.fill(pose, X + WIDTH - 3, Y + 3, X + WIDTH - 2, Y + HEIGHT - 3, 0xFF76502A);

        // Player portrait with a gold inset.
        GuiComponent.fill(pose, X + 5, Y + 5, X + 55, Y + 71, 0xFFB88A45);
        GuiComponent.fill(pose, X + 7, Y + 7, X + 53, Y + 69, 0xFF17131A);
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, X + 15, Y + 12, 0, 8, 8, 8, 8, 64, 64);
        GuiComponent.blit(pose, X + 15, Y + 12, 0, 40, 8, 8, 8, 64, 64);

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
        GuiComponent.fill(pose, x - 1, y - 1, x + width + 1, y + height + 1, 0xFF070609);
        GuiComponent.fill(pose, x, y, x + width, y + height, background);
        int filled = Mth.floor((width - 2) * Mth.clamp(progress, 0.0F, 1.0F));
        if (filled > 0) {
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + height - 1, fill);
            GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + 3, 0x55FFFFFF);
        }
        Minecraft.getInstance().font.draw(pose, label, x + 4, y + 3, 0xFFFFFFFF);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
