package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.SoulProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

/** Classic gold-framed HUD. The PNG is decorative; player values are rendered live. */
@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulProgressHud {
    private static final ResourceLocation FRAME = new ResourceLocation(
            SoulProgress.MOD_ID, "textures/gui/soulprogress_hud.png");
    private static final int WIDTH = 192;
    private static final int HEIGHT = 104;

    private SoulProgressHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.player instanceof AbstractClientPlayer player) || mc.options.hideGui) return;

        int x = event.getWindow().getGuiScaledWidth() - WIDTH - 8;
        int y = 8;
        PoseStack pose = event.getMatrixStack();

        // Portrait inside the round frame.
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, x + 12, y + 28, 8, 8, 32, 32, 64, 64);
        GuiComponent.blit(pose, x + 12, y + 28, 40, 8, 32, 32, 64, 64);

        // Draw the live bars inside the two recessed wells.
        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        int xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);

        drawBar(pose, x + 77, y + 30, 96, 11, health / maxHealth,
                0xFFE43D36, "HP " + format(health) + "/" + format(maxHealth));
        drawBar(pose, x + 77, y + 61, 96, 11, (float) xp / requiredXp,
                0xFF9B55E8, "SOUL XP " + xp + "/" + requiredXp);

        // The frame is drawn last to preserve its gold bevel and circular portrait border.
        RenderSystem.setShaderTexture(0, FRAME);
        GuiComponent.blit(pose, x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);

        // Repaint portrait over the transparent center of the frame.
        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, x + 12, y + 28, 8, 8, 32, 32, 64, 64);
        GuiComponent.blit(pose, x + 12, y + 28, 40, 8, 32, 32, 64, 64);

        mc.font.drawShadow(pose, player.getGameProfile().getName(), x + 77, y + 10, 0xFFFFE8C2);
        String level = String.valueOf(ClientProgressCache.level);
        mc.font.drawShadow(pose, level, x + 33 - mc.font.width(level) / 2.0F, y + 82, 0xFFFFFFFF);
        mc.font.drawShadow(pose, "УРОВЕНЬ", x + 76, y + 82, 0xFFFFD477);
    }

    private static void drawBar(PoseStack pose, int x, int y, int width, int height,
                                float progress, int color, String label) {
        GuiComponent.fill(pose, x, y, x + width, y + height, 0xE909101A);
        int filled = Mth.clamp(Math.round(width * progress), 0, width);
        if (filled > 0) {
            GuiComponent.fill(pose, x, y, x + filled, y + height, color);
            GuiComponent.fill(pose, x, y, x + filled, y + 2, 0x55FFFFFF);
        }
        Minecraft.getInstance().font.drawShadow(pose, label,
                x + 2, y + 1, 0xFFFFFFFF);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
