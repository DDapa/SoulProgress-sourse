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

    private static final float HUD_SCALE = 0.70F;
    private static final int BASE_WIDTH = 256;
    private static final int BASE_HEIGHT = 88;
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

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);

        pose.pushPose();
        pose.translate(6.0D, 6.0D, 0.0D);
        pose.scale(HUD_SCALE, HUD_SCALE, 1.0F);

        // Render the complete supplied frame at its native design ratio.
        RenderSystem.setShaderTexture(0, FRAME);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        GuiComponent.blit(pose, 0, 0, BASE_WIDTH, BASE_HEIGHT, 0, 0,
                TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);

        // Fill the two long recessed channels, leaving a small inset from the gold edges.
        drawBar(pose, 70, 19, 173, 15, health / maxHealth, 0xFFE12F2B);
        drawBar(pose, 69, 46, 173, 15, (float) xp / requiredXp, 0xFF8738C9);

        // Draw only the face and hat portions of the skin in the large round portrait.
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, 15, 13, 8, 8, 34, 34, 64, 64);
        GuiComponent.blit(pose, 15, 13, 40, 8, 34, 34, 64, 64);

        // Labels are positioned inside the matching areas and rendered above the bars.
        mc.font.drawShadow(pose, player.getGameProfile().getName(), 72, 8, 0xFFFFE8C2);
        drawCentered(mc, pose, format(health) + " / " + format(maxHealth),
                157, 21, 0xFFFFFFFF);
        drawCentered(mc, pose, xp + " / " + requiredXp,
                157, 48, 0xFFFFFFFF);
        drawCentered(mc, pose, String.valueOf(ClientProgressCache.level),
                31, 62, 0xFFFFFFFF);

        pose.popPose();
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
