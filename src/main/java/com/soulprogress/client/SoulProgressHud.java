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
    private static final int WIDTH = 256;
    private static final int HEIGHT = 88;
    private static final int TEXTURE_WIDTH = 256;
    private static final int TEXTURE_HEIGHT = 88;

    private SoulProgressHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        LocalPlayer player = mc.player;

        int x = event.getWindow().getGuiScaledWidth() - WIDTH - 8;
        int y = 8;
        PoseStack pose = event.getMatrixStack();

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);

        // Fill only the recessed wells; the decorative frame is drawn over them.
        drawBar(pose, x + 70, y + 22, 165, 13, health / maxHealth, 0xFFE23B32);
        drawBar(pose, x + 70, y + 49, 165, 13, (float) xp / requiredXp, 0xFF9B55E8);

        // Player skin sits in the round portrait opening. The frame overlays its edges.
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, x + 12, y + 8, 8, 8, 48, 48, 64, 64);
        GuiComponent.blit(pose, x + 12, y + 8, 40, 8, 48, 48, 64, 64);

        // Correct source texture dimensions are essential: the asset is 256x88.
        RenderSystem.setShaderTexture(0, FRAME);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        GuiComponent.blit(pose, x, y, 0, 0, WIDTH, HEIGHT,
                TEXTURE_WIDTH, TEXTURE_HEIGHT);

        mc.font.drawShadow(pose, player.getGameProfile().getName(), x + 70, y + 8, 0xFFFFE8C2);
        String hp = "HP " + format(health) + "/" + format(maxHealth);
        String soulXp = "SOUL XP " + xp + "/" + requiredXp;
        drawCentered(mc, pose, hp, x + 152, y + 24, 0xFFFFFFFF);
        drawCentered(mc, pose, soulXp, x + 152, y + 51, 0xFFFFFFFF);

        String level = String.valueOf(ClientProgressCache.level);
        drawCentered(mc, pose, level, x + 31, y + 62, 0xFFFFFFFF);
    }

    private static void drawBar(PoseStack pose, int x, int y, int width, int height,
                                float progress, int color) {
        int filled = Mth.clamp(Math.round(width * progress), 0, width);
        if (filled > 0) {
            GuiComponent.fill(pose, x, y, x + filled, y + height, color);
            GuiComponent.fill(pose, x, y, x + filled, y + 2, 0x55FFFFFF);
        }
    }

    private static void drawCentered(Minecraft mc, PoseStack pose, String value,
                                     int centerX, int y, int color) {
        mc.font.drawShadow(pose, value, centerX - mc.font.width(value) / 2.0F, y, color);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
