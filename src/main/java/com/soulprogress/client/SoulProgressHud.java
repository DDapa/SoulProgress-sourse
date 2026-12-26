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

    // Animated client-side values; server-authoritative health and Soul XP remain unchanged.
    private static float shownHealth = -1.0F;
    private static float shownXp = -1.0F;
    private static int previousLevel = -1;
    private static long levelUpStartedAt;
    private static long lastFrameAt;
    private static long lastDamageAt;
    private static long lastHealAt;
    private static float previousHealth = -1.0F;

    private SoulProgressHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        LocalPlayer player = mc.player;
        PoseStack pose = event.getMatrixStack();
        long now = System.currentTimeMillis();
        float delta = lastFrameAt == 0L ? 0.05F : Mth.clamp((now - lastFrameAt) / 1000.0F, 0.0F, 0.1F);
        lastFrameAt = now;

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        float xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);
        int level = ClientProgressCache.level;

        if (shownHealth < 0.0F) shownHealth = health;
        if (shownXp < 0.0F) shownXp = xp;
        if (previousHealth < 0.0F) previousHealth = health;
        if (previousLevel < 0) previousLevel = level;

        if (health < previousHealth - 0.01F) lastDamageAt = now;
        if (health > previousHealth + 0.01F) lastHealAt = now;
        previousHealth = health;

        if (level > previousLevel) levelUpStartedAt = now;
        previousLevel = level;

        // Exponential interpolation gives smooth, frame-rate-independent bar movement.
        shownHealth += (health - shownHealth) * (1.0F - (float) Math.exp(-delta * 12.0F));
        shownXp += (xp - shownXp) * (1.0F - (float) Math.exp(-delta * 7.0F));

        pose.pushPose();
        pose.translate(6.0D, 6.0D, 0.0D);
        pose.scale(HUD_SCALE, HUD_SCALE, 1.0F);

        RenderSystem.setShaderTexture(0, FRAME);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        GuiComponent.blit(pose, 0, 0, BASE_WIDTH, BASE_HEIGHT, 0, 0,
                TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);

        // A brief red pulse signals damage; healing gets a subtle green highlight.
        float damagePulse = pulse(now, lastDamageAt, 650L);
        float healPulse = pulse(now, lastHealAt, 650L);
        int hpColor = damagePulse > 0.0F ? blend(0xFFE12F2B, 0xFFFF7770, damagePulse * 0.65F)
                : healPulse > 0.0F ? blend(0xFFE12F2B, 0xFF71E58A, healPulse * 0.55F)
                : 0xFFE12F2B;
        drawBar(pose, 77, 22, 158, 9, shownHealth / maxHealth, hpColor);
        drawBar(pose, 77, 49, 158, 9, shownXp / requiredXp, 0xFF8738C9);

        RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        GuiComponent.blit(pose, 15, 13, 8, 8, 34, 34, 64, 64);
        GuiComponent.blit(pose, 15, 13, 40, 8, 34, 34, 64, 64);

        mc.font.drawShadow(pose, player.getGameProfile().getName(), 72, 8, 0xFFFFE8C2);
        drawCentered(mc, pose, format(health) + " / " + format(maxHealth),
                157, 21, 0xFFFFFFFF);
        drawCentered(mc, pose, ClientProgressCache.xp + " / " + requiredXp,
                157, 48, 0xFFFFFFFF);
        drawCentered(mc, pose, String.valueOf(level),
                31, 62, 0xFFFFFFFF);

        // Level-up celebration: short golden flash and floating caption above the HUD.
        float levelPulse = pulse(now, levelUpStartedAt, 1500L);
        if (levelPulse > 0.0F) {
            int alpha = Mth.clamp((int) (levelPulse * 255.0F), 0, 255);
            int gold = (alpha << 24) | 0x00FFD75A;
            GuiComponent.fill(pose, 0, 0, BASE_WIDTH, 3, gold);
            drawCentered(mc, pose, "LEVEL UP!", BASE_WIDTH / 2, -10,
                    0xFFFFE16B);
        }

        // Hover details for health and Soul XP. Coordinates are converted to HUD-local space.
        double mouseX = mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth()
                / mc.getWindow().getScreenWidth();
        double mouseY = mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight()
                / mc.getWindow().getScreenHeight();
        float localX = (float) ((mouseX - 6.0D) / HUD_SCALE);
        float localY = (float) ((mouseY - 6.0D) / HUD_SCALE);
        if (inside(localX, localY, 70, 17, 174, 19)) {
            drawTooltip(mc, pose, "Здоровье: " + format(health) + " / " + format(maxHealth),
                    "Текущее состояние персонажа", 70, 17);
        } else if (inside(localX, localY, 70, 44, 174, 19)) {
            drawTooltip(mc, pose, "Soul XP: " + ClientProgressCache.xp + " / " + requiredXp,
                    "До следующего уровня: " + Math.max(0, requiredXp - ClientProgressCache.xp),
                    70, 44);
        }

        pose.popPose();

        // Three dedicated ability cells sit directly above the vanilla hotbar.
        // They are intentionally empty until the ability system is implemented.
        renderAbilitySlots(mc, event.getMatrixStack());
    }

    private static void renderAbilitySlots(Minecraft mc, PoseStack pose) {
        int centerX = mc.getWindow().getGuiScaledWidth() / 2;
        int top = mc.getWindow().getGuiScaledHeight() - 53;
        int slotSize = 20;
        int gap = 5;
        int totalWidth = slotSize * 3 + gap * 2;
        int startX = centerX - totalWidth / 2;

        pose.pushPose();
        for (int i = 0; i < 3; i++) {
            int x = startX + i * (slotSize + gap);
            int y = top;

            // Dark inset with a restrained gold frame matching the SoulProgress UI.
            GuiComponent.fill(pose, x - 1, y - 1, x + slotSize + 1, y + slotSize + 1, 0xFF17131F);
            GuiComponent.fill(pose, x, y, x + slotSize, y + slotSize, 0xFFB88A42);
            GuiComponent.fill(pose, x + 1, y + 1, x + slotSize - 1, y + slotSize - 1, 0xFF282333);
            GuiComponent.fill(pose, x + 2, y + 2, x + slotSize - 2, y + slotSize - 2, 0xCC101018);

            String key = "F" + (i + 1);
            int labelWidth = mc.font.width(key);
            mc.font.drawShadow(pose, key, x + (slotSize - labelWidth) / 2.0F, y - 10, 0xFFFFD477);
        }
        pose.popPose();
    }

    private static void drawBar(PoseStack pose, int x, int y, int width, int height,
                                float progress, int color) {
        int filled = Mth.clamp(Math.round(width * Mth.clamp(progress, 0.0F, 1.0F)), 0, width);
        if (filled > 0) {
            GuiComponent.fill(pose, x, y, x + filled, y + height, color);
            GuiComponent.fill(pose, x, y, x + filled, y + 2, 0x55FFFFFF);
        }
    }

    private static void drawTooltip(Minecraft mc, PoseStack pose, String first, String second,
                                    int x, int y) {
        int width = Math.max(mc.font.width(first), mc.font.width(second)) + 12;
        int height = 28;
        GuiComponent.fill(pose, x, y - height - 4, x + width, y - 4, 0xEE101522);
        GuiComponent.fill(pose, x, y - height - 4, x + width, y - height - 3, 0xFFFFD36A);
        mc.font.drawShadow(pose, first, x + 6, y - height + 1, 0xFFFFFFFF);
        mc.font.drawShadow(pose, second, x + 6, y - 14, 0xFFCEBDEB);
    }

    private static boolean inside(float x, float y, int left, int top, int width, int height) {
        return x >= left && x <= left + width && y >= top && y <= top + height;
    }

    private static float pulse(long now, long started, long duration) {
        if (started <= 0L) return 0.0F;
        float progress = (now - started) / (float) duration;
        if (progress < 0.0F || progress >= 1.0F) return 0.0F;
        return 1.0F - progress;
    }

    private static int blend(int from, int to, float amount) {
        amount = Mth.clamp(amount, 0.0F, 1.0F);
        int a = (int) (((from >>> 24) & 255) * (1.0F - amount) + ((to >>> 24) & 255) * amount);
        int r = (int) (((from >>> 16) & 255) * (1.0F - amount) + ((to >>> 16) & 255) * amount);
        int g = (int) (((from >>> 8) & 255) * (1.0F - amount) + ((to >>> 8) & 255) * amount);
        int b = (int) ((from & 255) * (1.0F - amount) + (to & 255) * amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static void drawCentered(Minecraft mc, PoseStack pose, String value,
                                     int centerX, int y, int color) {
        mc.font.drawShadow(pose, value, centerX - mc.font.width(value) / 2.0F, y, color);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
