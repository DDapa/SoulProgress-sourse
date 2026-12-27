package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.NetworkHandler;
import com.soulprogress.PlayerProgress;
import com.soulprogress.RequestProgressPacket;
import com.soulprogress.SkillUpgradePacket;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public class SkillTreeScreen extends Screen {
    // The background artwork is 1536x1024. We render it at half-size in GUI coordinates.
    private static final int PANEL_WIDTH = 768;
    private static final int PANEL_HEIGHT = 512;
    private static final float UI_SCALE = 0.5F;
    private static final int GOLD = 0xFFFFD477;
    private static final int LIGHT = 0xFFF0F4FA;
    private static final int MUTED = 0xFF9AA9B8;

    private static final ResourceLocation BACKGROUND =
            new ResourceLocation("soulprogress", "textures/gui/skills_menu.png");
    private static final ResourceLocation MIGHTY_STRIKE_ICON =
            new ResourceLocation("soulprogress", "textures/gui/mighty_strike.png");

    // Four actual square sockets in skills_menu.png.
    private static final int[] SLOT_X = {91, 242, 394, 546};
    private static final int SLOT_Y = 96;
    private static final int SLOT_SIZE = 135;

    private int selectedSkill = 0;

    public SkillTreeScreen() {
        super(new TextComponent("Древо умений"));
    }

    @Override
    protected void init() {
        NetworkHandler.CHANNEL.sendToServer(new RequestProgressPacket());
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);

        int drawWidth = Math.round(PANEL_WIDTH * UI_SCALE);
        int drawHeight = Math.round(PANEL_HEIGHT * UI_SCALE);
        int left = (this.width - drawWidth) / 2;
        int top = (this.height - drawHeight) / 2;

        pose.pushPose();
        pose.translate(left, top, 0);
        pose.scale(UI_SCALE, UI_SCALE, 1.0F);

        RenderSystem.setShaderTexture(0, BACKGROUND);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        blit(pose, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 0, 0, 1536, 1024, 1536, 1024);

        drawLargeBoldCentered(pose, "✦ ДРЕВО УМЕНИЙ ✦", 384, 29, 1.45F, GOLD);
        renderSkillSockets(pose);
        renderSelectedDetails(pose);
        renderFooter(pose);
        renderCloseButton(pose);

        pose.popPose();
        super.render(pose, mouseX, mouseY, partialTick);
    }


    private void drawBoldString(PoseStack pose, String text, int x, int y, int color) {
        drawString(pose, font, new TextComponent(text).withStyle(ChatFormatting.BOLD), x, y, color);
    }

    private void drawLargeBoldCentered(PoseStack pose, String text, int centerX, int y,
                                       float scale, int color) {
        pose.pushPose();
        pose.translate(centerX, y, 0);
        pose.scale(scale, scale, 1.0F);
        drawCenteredString(pose, font,
                new TextComponent(text).withStyle(ChatFormatting.BOLD), 0, 0, color);
        pose.popPose();
    }

    private void renderSkillSockets(PoseStack pose) {
        String[] names = {"Мощный удар", "Умение 2", "Умение 3", "Умение 4"};
        int[] unlockLevels = {1, 3, 6, 10};

        for (int id = 0; id < 4; id++) {
            int x = SLOT_X[id];
            boolean unlocked = ClientProgressCache.level >= unlockLevels[id];

            // Selection is indicated inside the socket, without covering its gold frame.
            if (selectedSkill == id) {
                GuiComponent.fill(pose, x + 12, SLOT_Y + 12, x + SLOT_SIZE - 12,
                        SLOT_Y + SLOT_SIZE - 12, 0x553F9DD0);
                GuiComponent.fill(pose, x + 12, SLOT_Y + 12, x + SLOT_SIZE - 12,
                        SLOT_Y + 15, 0xCC6ACBFF);
            }

            if (id == 0) {
                RenderSystem.setShaderTexture(0, MIGHTY_STRIKE_ICON);
                blit(pose, x + 43, SLOT_Y + 38, 0, 0, 0, 48, 48, 256, 256);
            } else {
                drawCenteredString(pose, font, "?", x + SLOT_SIZE / 2,
                        SLOT_Y + 53, unlocked ? GOLD : MUTED);
            }

            String levelText;
            if (!unlocked) {
                levelText = "Ур. " + unlockLevels[id];
            } else if (id == 0) {
                levelText = ClientProgressCache.mightyStrikeLevel + "/10";
            } else {
                levelText = "СКОРО";
            }
            drawCenteredString(pose, font, levelText, x + SLOT_SIZE / 2,
                    SLOT_Y + 105, unlocked ? LIGHT : MUTED);
        }
    }

    private void renderSelectedDetails(PoseStack pose) {
        // The large lower panel is the detail area in the supplied texture.
        int iconX = 105;
        int iconY = 274;

        if (selectedSkill == 0) {
            RenderSystem.setShaderTexture(0, MIGHTY_STRIKE_ICON);
            blit(pose, iconX + 16, iconY + 13, 0, 0, 0, 72, 72, 256, 256);
        } else {
            drawCenteredString(pose, font, "?", iconX + 52, iconY + 40, GOLD);
        }

        int requiredLevel = PlayerProgress.getSkillUnlockLevel(selectedSkill);
        boolean unlocked = ClientProgressCache.level >= requiredLevel;

        if (!unlocked) {
            drawBoldString(pose, "Умение закрыто", 225, 270, 0xFFFF7777);
            drawString(pose, font, "Откроется на " + requiredLevel + " уровне персонажа", 225, 290, LIGHT);
            return;
        }

        if (selectedSkill != 0) {
            drawBoldString(pose, "Умение " + (selectedSkill + 1), 225, 270, GOLD);
            drawString(pose, font, "Новое умение появится позже", 225, 292, LIGHT);
            return;
        }

        int skillLevel = Math.max(1, Math.min(10, ClientProgressCache.mightyStrikeLevel));
        double damage = PlayerProgress.getSkillDamagePercent(skillLevel);

        drawBoldString(pose, "МОЩНЫЙ УДАР", 225, 266, GOLD);
        drawString(pose, font, "Мощная электрическая атака", 225, 286, LIGHT);
        drawString(pose, font, "Уровень: " + skillLevel + " / 10", 225, 316, LIGHT);
        drawString(pose, font,
                String.format(Locale.ROOT, "Урон: %.2f%%", damage), 225, 336, 0xFFFFE6A6);

        if (skillLevel >= 10) {
            drawString(pose, font, "Максимальный уровень", 470, 316, 0xFF83E6A1);
        } else {
            double nextDamage = PlayerProgress.getSkillDamagePercent(skillLevel + 1);
            drawString(pose, font,
                    String.format(Locale.ROOT, "Следующий уровень: %.2f%%", nextDamage),
                    470, 286, LIGHT);
            drawString(pose, font,
                    "Стоимость: " + PlayerProgress.getSkillUpgradeCost(skillLevel) + " XP",
                    470, 310, GOLD);
        }
    }

    private void renderFooter(PoseStack pose) {
        drawCenteredString(pose, font,
                "Доступный опыт: " + ClientProgressCache.vanillaXpPoints + " XP",
                384, 398, 0xFFFFE6A6);

        int skillLevel = Math.max(1, Math.min(10, ClientProgressCache.mightyStrikeLevel));
        boolean unlocked = ClientProgressCache.level >= PlayerProgress.getSkillUnlockLevel(selectedSkill);
        boolean canUpgrade = selectedSkill == 0 && unlocked && skillLevel < 10
                && ClientProgressCache.vanillaXpPoints >= PlayerProgress.getSkillUpgradeCost(skillLevel);
        String label = skillLevel >= 10 && selectedSkill == 0 ? "МАКСИМУМ" : "УЛУЧШИТЬ";

        int width = 176, height = 38;
        int x = (PANEL_WIDTH - width) / 2;
        int y = 439;
        GuiComponent.fill(pose, x, y, x + width, y + height, canUpgrade ? 0xFFB87924 : 0xFF66502B);
        GuiComponent.fill(pose, x + 3, y + 3, x + width - 3, y + height - 3,
                canUpgrade ? 0xFF0B3151 : 0xFF182334);
        drawLargeBoldCentered(pose, label, x + width / 2, y + 12, 1.15F,
                canUpgrade ? GOLD : 0xFF9A927F);
    }

    private void renderCloseButton(PoseStack pose) {
        GuiComponent.fill(pose, 718, 15, 754, 51, 0xFFB87924);
        GuiComponent.fill(pose, 721, 18, 751, 48, 0xFF0B2542);
        drawCenteredString(pose, font, "X", 736, 28, GOLD);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int drawWidth = Math.round(PANEL_WIDTH * UI_SCALE);
        int drawHeight = Math.round(PANEL_HEIGHT * UI_SCALE);
        int left = (this.width - drawWidth) / 2;
        int top = (this.height - drawHeight) / 2;
        double localX = (mouseX - left) / UI_SCALE;
        double localY = (mouseY - top) / UI_SCALE;

        if (localX >= 718 && localX <= 754 && localY >= 15 && localY <= 51) {
            onClose();
            return true;
        }

        if (localY >= SLOT_Y && localY <= SLOT_Y + SLOT_SIZE) {
            for (int id = 0; id < 4; id++) {
                if (localX >= SLOT_X[id] && localX <= SLOT_X[id] + SLOT_SIZE) {
                    selectedSkill = id;
                    return true;
                }
            }
        }

        if (localX >= 296 && localX <= 472 && localY >= 439 && localY <= 477
                && selectedSkill == 0
                && ClientProgressCache.level >= PlayerProgress.getSkillUnlockLevel(0)
                && ClientProgressCache.mightyStrikeLevel < 10) {
            int cost = PlayerProgress.getSkillUpgradeCost(ClientProgressCache.mightyStrikeLevel);
            if (ClientProgressCache.vanillaXpPoints >= cost) {
                NetworkHandler.CHANNEL.sendToServer(new SkillUpgradePacket(0));
            }
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
