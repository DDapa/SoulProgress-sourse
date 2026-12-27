package com.soulprogress.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.NetworkHandler;
import com.soulprogress.RequestProgressPacket;
import com.soulprogress.PlayerProgress;
import com.soulprogress.SkillUpgradePacket;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;

public class SkillTreeScreen extends Screen {
    private static final int PANEL_WIDTH = 440;
    private static final int PANEL_HEIGHT = 293;
    private static final float UI_SCALE = 0.75F;
    private static final int TEXT_GOLD = 0xFFFFD477;
    private static final int TEXT_LIGHT = 0xFFF0F4FA;
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation("soulprogress", "textures/gui/skills_menu.png");
    private static final ResourceLocation MIGHTY_STRIKE_ICON =
            new ResourceLocation("soulprogress", "textures/gui/mighty_strike.png");

    private int selectedSkill = 0;

    public SkillTreeScreen() {
        super(new TextComponent("Прокачка умений"));
    }

    @Override
    protected void init() {
        NetworkHandler.CHANNEL.sendToServer(new RequestProgressPacket());
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(pose);
        int scaledWidth = (int) (PANEL_WIDTH * UI_SCALE);
        int scaledHeight = (int) (PANEL_HEIGHT * UI_SCALE);
        int left = (this.width - scaledWidth) / 2;
        int top = (this.height - scaledHeight) / 2;

        pose.pushPose();
        pose.translate(left, top, 0);
        pose.scale(UI_SCALE, UI_SCALE, 1.0F);

        RenderSystem.setShaderTexture(0, BACKGROUND);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        blit(pose, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 0, 0, 1536, 1024, 1536, 1024);

        drawCenteredString(pose, this.font, "✦ ДРЕВО УМЕНИЙ ✦", 220, 22, TEXT_GOLD);
        drawCenteredString(pose, this.font, "Уровень персонажа: " + ClientProgressCache.level,
                94, 151, TEXT_LIGHT);
        drawCenteredString(pose, this.font, "Обычный опыт: " + ClientProgressCache.vanillaXpPoints,
                94, 239, 0xFFFFE6A6);

        String[] names = {"Мощный удар", "Умение 2", "Умение 3", "Умение 4"};
        String[] descriptions = {
                "Мощная электрическая атака",
                "Новое умение появится позже",
                "Новое умение появится позже",
                "Новое умение появится позже"
        };
        int[] unlockLevels = {1, 3, 6, 10};

        for (int id = 0; id < 4; id++) {
            int rowY = 58 + id * 43;
            boolean selected = selectedSkill == id;
            boolean unlocked = ClientProgressCache.level >= unlockLevels[id];
            if (selected) {
                GuiComponent.fill(pose, 157, rowY - 2, 423, rowY + 37, 0x553F9DD0);
                GuiComponent.fill(pose, 157, rowY - 2, 423, rowY - 1, 0xCC6ACBFF);
            }

            if (id == 0) {
                RenderSystem.setShaderTexture(0, MIGHTY_STRIKE_ICON);
                blit(pose, 164, rowY + 3, 0, 0, 0, 24, 24, 256, 256);
            } else {
                GuiComponent.fill(pose, 164, rowY + 3, 188, rowY + 27, 0xFF101D31);
                GuiComponent.fill(pose, 165, rowY + 4, 187, rowY + 26, 0xFF7C633A);
                drawCenteredString(pose, this.font, "?", 176, rowY + 10, 0xFFFFD477);
            }

            int nameColor = unlocked ? (selected ? 0xFFFFFFFF : TEXT_GOLD) : 0xFF8C8C8C;
            drawString(pose, this.font, names[id], 198, rowY + 3, nameColor);
            drawString(pose, this.font, descriptions[id], 198, rowY + 17,
                    unlocked ? TEXT_LIGHT : 0xFF9A9A9A);
            String state;
            if (!unlocked) state = "Уровень " + unlockLevels[id];
            else if (id == 0) state = "Ур. " + ClientProgressCache.mightyStrikeLevel + "/10";
            else state = "Скоро";
            drawRightAligned(pose, state, 414, rowY + 10,
                    unlocked ? 0xFFFFE6A6 : 0xFF9A9A9A);
        }

        renderSelectedDetails(pose);
        drawCloseButton(pose);
        pose.popPose();

        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void renderSelectedDetails(PoseStack pose) {
        int requiredLevel = PlayerProgress.getSkillUnlockLevel(selectedSkill);
        if (ClientProgressCache.level < requiredLevel) {
            drawCenteredString(pose, this.font, "Умение закрыто", 94, 178, 0xFFFF7777);
            drawCenteredString(pose, this.font, "Откроется на " + requiredLevel + " уровне", 94, 194, TEXT_LIGHT);
            return;
        }
        if (selectedSkill != 0) {
            drawCenteredString(pose, this.font, "Умение пока", 94, 181, TEXT_LIGHT);
            drawCenteredString(pose, this.font, "не добавлено", 94, 195, TEXT_LIGHT);
            return;
        }

        int skillLevel = Math.max(1, Math.min(10, ClientProgressCache.mightyStrikeLevel));
        double damage = PlayerProgress.getSkillDamagePercent(skillLevel);
        double nextDamage = PlayerProgress.getSkillDamagePercent(skillLevel + 1);
        int cost = PlayerProgress.getSkillUpgradeCost(skillLevel);
        drawCenteredString(pose, this.font, "МОЩНЫЙ УДАР", 94, 174, TEXT_GOLD);
        drawCenteredString(pose, this.font, "Уровень: " + skillLevel + " / 10", 94, 190, TEXT_LIGHT);
        drawCenteredString(pose, this.font, String.format(java.util.Locale.ROOT, "Урон: %.2f%%", damage), 94, 205, 0xFFFFE6A6);

        if (skillLevel >= 10) {
            drawCenteredString(pose, this.font, "Максимальный уровень", 220, 245, 0xFF83E6A1);
            drawButton(pose, "МАКСИМУМ", false);
        } else {
            drawCenteredString(pose, this.font, String.format(java.util.Locale.ROOT, "Следующий: %.2f%%", nextDamage), 220, 237, TEXT_LIGHT);
            drawCenteredString(pose, this.font, "Стоимость: " + cost + " XP", 220, 250, TEXT_GOLD);
            drawButton(pose, "УЛУЧШИТЬ", ClientProgressCache.vanillaXpPoints >= cost);
        }
    }

    private void drawButton(PoseStack pose, String label, boolean enabled) {
        int x = 170, y = 260, width = 100, height = 22;
        int outer = enabled ? 0xFFB87924 : 0xFF66502B;
        int face = enabled ? 0xFF0B3151 : 0xFF182334;
        GuiComponent.fill(pose, x, y, x + width, y + height, outer);
        GuiComponent.fill(pose, x + 2, y + 2, x + width - 2, y + height - 2, face);
        GuiComponent.fill(pose, x + 4, y + 3, x + width - 4, y + 4,
                enabled ? 0xFF4A83A8 : 0xFF403A32);
        drawCenteredString(pose, this.font, label, x + width / 2, y + 7,
                enabled ? TEXT_GOLD : 0xFF9A927F);
    }

    private void drawCloseButton(PoseStack pose) {
        GuiComponent.fill(pose, 395, 18, 421, 44, 0xFFB87924);
        GuiComponent.fill(pose, 397, 20, 419, 42, 0xFF0B2542);
        drawCenteredString(pose, this.font, "X", 408, 27, TEXT_GOLD);
    }

    private void drawRightAligned(PoseStack pose, String text, int right, int y, int color) {
        drawString(pose, this.font, text, right - this.font.width(text), y, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int scaledWidth = (int) (PANEL_WIDTH * UI_SCALE);
        int scaledHeight = (int) (PANEL_HEIGHT * UI_SCALE);
        int left = (this.width - scaledWidth) / 2;
        int top = (this.height - scaledHeight) / 2;
        double localX = (mouseX - left) / UI_SCALE;
        double localY = (mouseY - top) / UI_SCALE;

        if (localX >= 395 && localX <= 421 && localY >= 18 && localY <= 44) {
            onClose();
            return true;
        }
        for (int id = 0; id < 4; id++) {
            int rowY = 58 + id * 43;
            if (localX >= 157 && localX <= 423 && localY >= rowY - 2 && localY <= rowY + 37) {
                selectedSkill = id;
                return true;
            }
        }
        if (localX >= 170 && localX <= 270 && localY >= 260 && localY <= 282
                && selectedSkill == 0 && ClientProgressCache.level >= 1
                && ClientProgressCache.mightyStrikeLevel < 10) {
            int cost = PlayerProgress.getSkillUpgradeCost(ClientProgressCache.mightyStrikeLevel);
            if (ClientProgressCache.vanillaXpPoints >= cost) {
                NetworkHandler.CHANNEL.sendToServer(new SkillUpgradePacket(selectedSkill));
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}