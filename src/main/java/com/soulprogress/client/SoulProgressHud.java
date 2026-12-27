package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.MightyStrike;
import com.soulprogress.SoulProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = SoulProgress.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SoulProgressHud {
    private static final float UI_SCALE = 0.78F;
    private static final int BAR_WIDTH = 126;
    private static final int BAR_HEIGHT = 18;
    // 26 logical pixels at UI_SCALE 0.78 render as ~20 GUI pixels, matching vanilla slots.
    private static final int SLOT_SIZE = 26;
    private static final int SLOT_GAP = 4;
    private static final ResourceLocation XP_FRAME =
            new ResourceLocation(SoulProgress.MOD_ID, "textures/gui/soulprogress_xp_frame.png");
    private static final ResourceLocation HEALTH_FRAME =
            new ResourceLocation(SoulProgress.MOD_ID, "textures/gui/soulprogress_health_frame.png");
    private static final ResourceLocation MANA_FRAME =
            new ResourceLocation(SoulProgress.MOD_ID, "textures/gui/soulprogress_mana_frame.png");
    private static final int XP_TEXTURE_WIDTH = 2172;
    private static final int XP_TEXTURE_HEIGHT = 725;
    private static final int XP_FRAME_WIDTH = 210;
    private static final int XP_FRAME_HEIGHT = 70;
    private static final int SIDE_FRAME_TEXTURE_WIDTH = 2172;
    private static final int SIDE_FRAME_TEXTURE_HEIGHT = 724;
    private static final int SIDE_FRAME_WIDTH = 170;
    private static final int SIDE_FRAME_HEIGHT = 57;

    private static float shownHealth = -1.0F;
    private static float shownXp = -1.0F;
    private static float shownMana = -1.0F;
    private static int previousLevel = -1;
    private static long levelUpStartedAt;
    private static long lastFrameAt;
    private static long lastDamageAt;
    private static long lastHealAt;
    private static float previousHealth = -1.0F;

    private SoulProgressHud() {}

    @SubscribeEvent
    public static void onHideVanillaHudBars(RenderGameOverlayEvent.PreLayer event) {
        // Forge 1.18.2 exposes each vanilla HUD bar as an IIngameOverlay.
        if (event.getOverlay() == ForgeIngameGui.PLAYER_HEALTH_ELEMENT
                || event.getOverlay() == ForgeIngameGui.ARMOR_LEVEL_ELEMENT
                || event.getOverlay() == ForgeIngameGui.FOOD_LEVEL_ELEMENT
                || event.getOverlay() == ForgeIngameGui.EXPERIENCE_BAR_ELEMENT) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        LocalPlayer player = mc.player;
        long now = System.currentTimeMillis();
        float delta = lastFrameAt == 0L ? 0.05F
                : Mth.clamp((now - lastFrameAt) / 1000.0F, 0.0F, 0.1F);

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        int requiredXp = Math.max(1, ClientProgressCache.requiredXp);
        float xp = Mth.clamp(ClientProgressCache.xp, 0, requiredXp);
        float maxMana = Math.max(1.0F, ClientProgressCache.maxMana);
        float mana = Mth.clamp(ClientProgressCache.mana, 0.0F, maxMana);
        int level = ClientProgressCache.level;

        if (shownHealth < 0.0F) shownHealth = health;
        if (shownXp < 0.0F) shownXp = xp;
        if (shownMana < 0.0F) shownMana = mana;
        if (previousHealth < 0.0F) previousHealth = health;
        if (previousLevel < 0) previousLevel = level;

        if (health < previousHealth - 0.01F) lastDamageAt = now;
        if (health > previousHealth + 0.01F) lastHealAt = now;
        previousHealth = health;
        if (level > previousLevel) levelUpStartedAt = now;
        previousLevel = level;

        shownHealth += (health - shownHealth) * (1.0F - (float) Math.exp(-delta * 12.0F));
        shownXp += (xp - shownXp) * (1.0F - (float) Math.exp(-delta * 7.0F));
        shownMana += (mana - shownMana) * (1.0F - (float) Math.exp(-delta * 9.0F));
        ClientProgressCache.abilityCooldownTicks = Math.max(0.0F,
                ClientProgressCache.abilityCooldownTicks - delta * 20.0F);
        ClientProgressCache.abilityCastTicks = Math.max(0.0F,
                ClientProgressCache.abilityCastTicks - delta * 20.0F);
        drawBottomHud(mc, player, event.getMatrixStack(), now, health, maxHealth,
                shownHealth, shownXp, requiredXp, mana, maxMana, shownMana, level);
        lastFrameAt = now;
    }

    private static void drawBottomHud(Minecraft mc, LocalPlayer player, PoseStack pose,
                                      long now, float health, float maxHealth,
                                      float animatedHealth, float animatedXp,
                                      int requiredXp, float mana, float maxMana,
                                      float animatedMana, int level) {
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int centerX = screenWidth / 2;

        pose.pushPose();
        // Keep the RPG panel centered just above the vanilla hotbar.
        pose.translate(centerX, screenHeight - 34.0D, 0.0D);
        pose.scale(UI_SCALE, UI_SCALE, 1.0F);

        // Draw dynamic Soul XP inside the transparent opening of the supplied PNG frame.
        int frameX = -XP_FRAME_WIDTH / 2;
        int frameY = -80;
        // Keep the fill fully within the inner window of the PNG frame.
        // The previous oversized height let its upper edge peek above the gold rim.
        int xpFillX = frameX + 12;
        int xpFillY = frameY + 31;
        int xpFillWidth = XP_FRAME_WIDTH - 24;
        int xpFillHeight = 10;
        int filledXpWidth = Mth.clamp(Math.round(xpFillWidth
                * Mth.clamp(animatedXp / requiredXp, 0.0F, 1.0F)), 0, xpFillWidth);
        GuiComponent.fill(pose, xpFillX, xpFillY,
                xpFillX + xpFillWidth, xpFillY + xpFillHeight, 0xFF21162D);
        if (filledXpWidth > 0) {
            GuiComponent.fill(pose, xpFillX, xpFillY,
                    xpFillX + filledXpWidth, xpFillY + xpFillHeight, 0xFF9B4DEB);
            GuiComponent.fill(pose, xpFillX, xpFillY,
                    xpFillX + filledXpWidth, xpFillY + 4, 0x77E9C9FF);
            GuiComponent.fill(pose, xpFillX, xpFillY + xpFillHeight - 3,
                    xpFillX + filledXpWidth, xpFillY + xpFillHeight, 0x554A167F);
        }

        // The PNG supplies only the frame and blank level plaque; the number is live game data.
        RenderSystem.setShaderTexture(0, XP_FRAME);
        GuiComponent.blit(pose, frameX, frameY, XP_FRAME_WIDTH, XP_FRAME_HEIGHT,
                0.0F, 0.0F, XP_TEXTURE_WIDTH, XP_TEXTURE_HEIGHT,
                XP_TEXTURE_WIDTH, XP_TEXTURE_HEIGHT);
        drawCenteredBold(mc, pose, Integer.toString(level), 0, frameY + 19, 0xFFFFE6A0);
        // Show current Soul XP and the threshold for the next level on the XP bar.
        drawCentered(mc, pose, ClientProgressCache.xp + " / " + requiredXp,
                0, xpFillY + 2, 0xFFFFFFFF);

        // Draw the live bars slightly oversized and behind their PNG frames.
        // The frame artwork masks the fill edges, preventing transparent gaps.
        int sideFrameY = -31;
        int healthFrameX = -222;
        int healthFillX = healthFrameX + 35;
        int healthFillY = sideFrameY + 22;
        int healthFillWidth = 124;
        int healthFillHeight = 12;
        drawDynamicFill(pose, healthFillX, healthFillY, healthFillWidth, healthFillHeight,
                0xFF301019, 0xFFE12F2B, animatedHealth / maxHealth);
        drawCentered(mc, pose, format(health) + " / " + format(maxHealth),
                healthFillX + healthFillWidth / 2, healthFillY + 2, 0xFFFFFFFF);
        drawSideFrame(pose, HEALTH_FRAME, healthFrameX, sideFrameY);

        // Bind the existing right-side mana bar to the synchronized player mana values.
        int manaFrameX = 52;
        int manaFillX = manaFrameX + 11;
        int manaFillY = sideFrameY + 19;
        int manaFillWidth = 153;
        int manaFillHeight = 15;
        drawDynamicFill(pose, manaFillX, manaFillY, manaFillWidth, manaFillHeight,
                0xFF101D32, 0xFF168DE8, animatedMana / maxMana);
        drawCentered(mc, pose, format(mana) + " / " + format(maxMana),
                manaFillX + manaFillWidth / 2, manaFillY + 4, 0xFFFFFFFF);
        drawSideFrame(pose, MANA_FRAME, manaFrameX, sideFrameY);

        // Three empty ability cells, centered above the vanilla hotbar.
        int slotsLeft = -(3 * SLOT_SIZE + 2 * SLOT_GAP) / 2;
        for (int i = 0; i < 3; i++) {
            int x = slotsLeft + i * (SLOT_SIZE + SLOT_GAP);
            GuiComponent.fill(pose, x, -20, x + SLOT_SIZE, 0, 0xFF08070B);
            GuiComponent.fill(pose, x + 1, -19, x + SLOT_SIZE - 1, -1, 0xFFD6A64D);
            GuiComponent.fill(pose, x + 2, -18, x + SLOT_SIZE - 2, -2, 0xFF292333);
            GuiComponent.fill(pose, x + 3, -17, x + SLOT_SIZE - 3, -3, 0xCC101018);
            if (i == 0) {
                // Custom pixel-art icon: a bright sword cutting through an energy arc.
                drawMightyStrikeIcon(pose, x + 4, -18);
                float cooldown = ClientProgressCache.abilityCooldownTicks;
                float casting = ClientProgressCache.abilityCastTicks;
                if (cooldown > 0.0F) {
                    int coverHeight = Mth.clamp(Math.round(16.0F
                            * cooldown / MightyStrike.COOLDOWN_TICKS), 0, 16);
                    GuiComponent.fill(pose, x + 2, -2 - coverHeight,
                            x + SLOT_SIZE - 2, -2, 0x99000000);
                    drawCentered(mc, pose, String.format(Locale.ROOT, "%.1f",
                            cooldown / 20.0F), x + SLOT_SIZE / 2, -13, 0xFFFFFFFF);
                }
                if (casting > 0.0F) {
                    GuiComponent.fill(pose, x + 1, -19, x + SLOT_SIZE - 1, -18, 0xFFFFE078);
                    GuiComponent.fill(pose, x + 1, -2, x + SLOT_SIZE - 1, -1, 0xFFFFE078);
                }
                drawCentered(mc, pose, "F1", x + SLOT_SIZE / 2, -29, 0xFFFFE6A0);
            }
        }

        float damagePulse = pulse(now, lastDamageAt, 650L);
        float healPulse = pulse(now, lastHealAt, 650L);
        if (damagePulse > 0.0F || healPulse > 0.0F) {
            int color = damagePulse > 0.0F ? 0x99FF5148 : 0x9971E58A;
            GuiComponent.fill(pose, healthFillX, healthFillY, healthFillX + healthFillWidth, healthFillY + healthFillHeight, color);
        }
        // Repaint both PNG frames last so their rims cover every fill edge.
        drawSideFrame(pose, HEALTH_FRAME, healthFrameX, sideFrameY);
        drawSideFrame(pose, MANA_FRAME, manaFrameX, sideFrameY);

        float levelPulse = pulse(now, levelUpStartedAt, 1500L);
        if (levelPulse > 0.0F) {
            drawCentered(mc, pose, "LEVEL UP!", 0, -170, 0xFFFFE16B);
        }
        pose.popPose();
    }

    private static void drawMightyStrikeIcon(PoseStack pose, int x, int y) {
        // Blue-white blade, gold hilt and a violet energy trail make this a distinct skill icon.
        GuiComponent.fill(pose, x + 14, y + 1, x + 18, y + 4, 0xFFB8F4FF);
        GuiComponent.fill(pose, x + 12, y + 3, x + 16, y + 7, 0xFF70DFFF);
        GuiComponent.fill(pose, x + 9, y + 6, x + 13, y + 10, 0xFFE6FAFF);
        GuiComponent.fill(pose, x + 6, y + 9, x + 10, y + 13, 0xFF72CFFF);
        GuiComponent.fill(pose, x + 4, y + 10, x + 14, y + 12, 0xFFFFD36B);
        GuiComponent.fill(pose, x + 5, y + 12, x + 8, y + 16, 0xFFB87937);
        GuiComponent.fill(pose, x + 3, y + 14, x + 7, y + 17, 0xFFFFD36B);
        GuiComponent.fill(pose, x + 1, y + 4, x + 3, y + 11, 0xFF8A4DFF);
        GuiComponent.fill(pose, x + 3, y + 3, x + 5, y + 6, 0xFFCB8CFF);
        GuiComponent.fill(pose, x + 1, y + 12, x + 3, y + 15, 0xFF5C9BFF);
        GuiComponent.fill(pose, x + 11, y + 4, x + 13, y + 6, 0xFFFFFFFF);
    }

    private static void drawSideFrame(PoseStack pose, ResourceLocation texture, int x, int y) {
        RenderSystem.setShaderTexture(0, texture);
        GuiComponent.blit(pose, x, y, SIDE_FRAME_WIDTH, SIDE_FRAME_HEIGHT,
                0.0F, 0.0F, SIDE_FRAME_TEXTURE_WIDTH, SIDE_FRAME_TEXTURE_HEIGHT,
                SIDE_FRAME_TEXTURE_WIDTH, SIDE_FRAME_TEXTURE_HEIGHT);
    }

    private static void drawDynamicFill(PoseStack pose, int x, int y, int width, int height,
                                         int background, int fill, float progress) {
        GuiComponent.fill(pose, x, y, x + width, y + height, background);
        int filled = Mth.clamp(Math.round(width * Mth.clamp(progress, 0.0F, 1.0F)), 0, width);
        if (filled > 0) {
            GuiComponent.fill(pose, x, y, x + filled, y + height, fill);
            GuiComponent.fill(pose, x, y, x + filled, y + 3, 0x55FFFFFF);
        }
    }

    private static void drawOrnateBar(PoseStack pose, int x, int y, int width, int height,
                                      int color, float progress) {
        GuiComponent.fill(pose, x - 3, y - 3, x + width + 3, y + height + 3, 0xFF09070D);
        GuiComponent.fill(pose, x - 2, y - 2, x + width + 2, y + height + 2, 0xFFD6A64D);
        GuiComponent.fill(pose, x - 1, y - 1, x + width + 1, y + height + 1, 0xFF382719);
        GuiComponent.fill(pose, x, y, x + width, y + height, 0xFF17131D);
        int filled = Mth.clamp(Math.round(width * Mth.clamp(progress, 0.0F, 1.0F)), 0, width);
        if (filled > 0) {
            GuiComponent.fill(pose, x, y, x + filled, y + height, color);
            GuiComponent.fill(pose, x, y, x + filled, 3, 0x55FFFFFF);
        }
    }

    private static void drawHeart(PoseStack pose, int x, int y) {
        GuiComponent.fill(pose, x + 2, y, x + 8, y + 3, 0xFFFF3045);
        GuiComponent.fill(pose, x, y + 2, x + 10, y + 8, 0xFFFF3045);
        GuiComponent.fill(pose, x + 2, y + 8, x + 8, y + 11, 0xFFFF3045);
        GuiComponent.fill(pose, x + 4, y + 2, x + 7, y + 4, 0xFFFFA0A8);
    }

    // The mana droplet is intentionally mirrored horizontally at the right edge.
    private static void drawMirroredManaDrop(PoseStack pose, int x, int y) {
        GuiComponent.fill(pose, x + 5, y, x + 10, y + 3, 0xFF48BFFF);
        GuiComponent.fill(pose, x + 2, y + 3, x + 10, y + 7, 0xFF168DE8);
        GuiComponent.fill(pose, x, y + 7, x + 9, y + 11, 0xFF0871D0);
        GuiComponent.fill(pose, x + 2, y + 11, x + 8, y + 13, 0xFF0756A8);
        GuiComponent.fill(pose, x + 5, y + 3, x + 8, y + 6, 0xFF9BE5FF);
    }

    private static void drawCentered(Minecraft mc, PoseStack pose, String value,
                                     int centerX, int y, int color) {
        mc.font.drawShadow(pose, value, centerX - mc.font.width(value) / 2.0F, y, color);
    }

    private static void drawCenteredBold(Minecraft mc, PoseStack pose, String value,
                                         int centerX, int y, int color) {
        float x = centerX - mc.font.width(value) / 2.0F;
        mc.font.drawShadow(pose, value, x, y, color);
        mc.font.drawShadow(pose, value, x + 0.65F, y, color);
    }

    private static float pulse(long now, long started, long duration) {
        if (started <= 0L) return 0.0F;
        float progress = (now - started) / (float) duration;
        if (progress < 0.0F || progress >= 1.0F) return 0.0F;
        return 1.0F - progress;
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.0f", value);
    }
}
