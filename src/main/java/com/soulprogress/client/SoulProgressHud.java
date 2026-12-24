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
    private static final int WIDTH = 320, HEIGHT = 110;
    private static final int TEXTURE_WIDTH = 2048, TEXTURE_HEIGHT = 705;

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

        // Live fills are rendered below the ornamental PNG.
        drawBar(pose, x + 88, y + 28, 215, 15, health / maxHealth, 0xFFE12F2B);
        drawBar(pose, x + 88, y + 59, 215, 13, (float) xp / requiredXp, 0xFF8738C9);

        // Player skin in the large circular portrait opening.
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, x + 19, y + 20, 8, 8, 55, 49, 64, 64);
        GuiComponent.blit(pose, x + 19, y + 20, 40, 8, 55, 49, 64, 64);

        // Exact supplied image: 2048x705 source, scaled proportionally to 320x110.
        RenderSystem.setShaderTexture(0, FRAME);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        GuiComponent.blit(pose, x, y, WIDTH, HEIGHT, 0, 0, TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);

        mc.font.drawShadow(pose, player.getGameProfile().getName(), x + 91, y + 10, 0xFFFFE8C2);
        drawCentered(mc, pose, format(health) + " / " + format(maxHealth), x + 198, y + 29, 0xFFFFFFFF);
        drawCentered(mc, pose, xp + " / " + requiredXp, x + 198, y + 60, 0xFFFFFFFF);
        drawCentered(mc, pose, String.valueOf(ClientProgressCache.level), x + 38, y + 75, 0xFFFFFFFF);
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
