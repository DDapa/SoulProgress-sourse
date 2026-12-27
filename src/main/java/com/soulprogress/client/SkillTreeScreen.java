package com.soulprogress.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.NetworkHandler;
import com.soulprogress.PlayerProgress;
import com.soulprogress.RequestProgressPacket;
import com.soulprogress.SkillUpgradePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

public class SkillTreeScreen extends Screen {
    private static final int PANEL_WIDTH = 310;
    private static final int PANEL_HEIGHT = 218;

    private static final int BORDER = 0xFF777777;
    private static final int PANEL = 0xFFC6C6C6;
    private static final int INNER = 0xFF373737;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int SLOT_DARK = 0xFF555555;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int GOLD = 0xFFFFD76A;
    private static final int MUTED = 0xFFAAAAAA;

    private int selectedSkill = 0;
    private int left;
    private int top;

    public SkillTreeScreen() {
        super(new TextComponent("Древо умений"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        NetworkHandler.CHANNEL.sendToServer(new RequestProgressPacket());
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;

        // Vanilla-style inventory window: every surface is drawn with GUI primitives.
        GuiComponent.fill(pose, left - 1, top - 1, left + PANEL_WIDTH + 1, top + PANEL_HEIGHT + 1, 0xFF000000);
        GuiComponent.fill(pose, left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, BORDER);
        GuiComponent.fill(pose, left + 2, top + 2, left + PANEL_WIDTH - 2, top + PANEL_HEIGHT - 2, PANEL);
        GuiComponent.fill(pose, left + 4, top + 4, left + PANEL_WIDTH - 4, top + PANEL_HEIGHT - 4, INNER);

        drawCenteredString(pose, font,
                new TextComponent("ДРЕВО УМЕНИЙ").withStyle(ChatFormatting.BOLD),
                width / 2, top + 9, GOLD);

        renderSkillList(pose, mouseX, mouseY);
        renderSkillDetails(pose, mouseX, mouseY);
        renderCloseButton(pose, mouseX, mouseY);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void renderSkillList(PoseStack pose, int mouseX, int mouseY) {
        String[] names = {"Мощный удар", "Умение 2", "Умение 3", "Умение 4"};
        int[] unlockLevels = {1, 3, 6, 10};
        int listX = left + 10;
        int listY = top + 31;
        int rowHeight = 38;

        for (int id = 0; id < 4; id++) {
            int y = listY + id * (rowHeight + 3);
            boolean selected = selectedSkill == id;
            boolean unlocked = ClientProgressCache.level >= unlockLevels[id];
            boolean hovered = mouseX >= listX && mouseX <= listX + 96 && mouseY >= y && mouseY <= y + rowHeight;

            GuiComponent.fill(pose, listX, y, listX + 96, y + rowHeight, selected ? 0xFF6D879A : SLOT_DARK);
            GuiComponent.fill(pose, listX + 1, y + 1, listX + 95, y + rowHeight - 1, selected ? 0xFF344D60 : SLOT);
            if (hovered) {
                GuiComponent.fill(pose, listX + 1, y + 1, listX + 95, y + 2, 0xFFFFFFFF);
            }

            if (id == 0) {
                itemRenderer.renderAndDecorateItem(pose, new ItemStack(Items.IRON_SWORD), listX + 4, y + 10);
            } else {
                drawString(pose, font, "?", listX + 9, y + 13, unlocked ? GOLD : MUTED);
            }

            drawString(pose, font, names[id], listX + 27, y + 6, unlocked ? TEXT : MUTED);
            String level = id == 0 && unlocked
                    ? ClientProgressCache.mightyStrikeLevel + "/10"
                    : (unlocked ? "Скоро" : "Ур. " + unlockLevels[id]);
            drawString(pose, font, level, listX + 27, y + 20, unlocked ? GOLD : MUTED);
        }
    }

    private void renderSkillDetails(PoseStack pose, int mouseX, int mouseY) {
        int x = left + 114;
        int y = top + 31;
        int right = left + PANEL_WIDTH - 10;
        int bottom = top + PANEL_HEIGHT - 10;

        GuiComponent.fill(pose, x, y, right, bottom, 0xFF202020);
        GuiComponent.fill(pose, x + 1, y + 1, right - 1, bottom - 1, 0xFF3B3B3B);

        int requiredLevel = PlayerProgress.getSkillUnlockLevel(selectedSkill);
        boolean unlocked = ClientProgressCache.level >= requiredLevel;

        if (selectedSkill == 0) {
            itemRenderer.renderAndDecorateItem(pose, new ItemStack(Items.IRON_SWORD), x + 9, y + 9);
            drawString(pose, font, new TextComponent("МОЩНЫЙ УДАР").withStyle(ChatFormatting.BOLD),
                    x + 31, y + 10, GOLD);
            drawString(pose, font, "Мощная электрическая атака", x + 9, y + 34, TEXT);
            drawString(pose, font, "Требует меч в основной руке", x + 9, y + 47, MUTED);

            if (!unlocked) {
                drawString(pose, font, "Откроется на " + requiredLevel + " уровне", x + 9, y + 68, 0xFFFF7777);
                return;
            }

            int skillLevel = Math.max(1, Math.min(10, ClientProgressCache.mightyStrikeLevel));
            drawString(pose, font, "Уровень: " + skillLevel + " / 10", x + 9, y + 67, TEXT);
            drawString(pose, font,
                    String.format(Locale.ROOT, "Текущий урон: %.2f%%", PlayerProgress.getSkillDamagePercent(skillLevel)),
                    x + 9, y + 82, GOLD);

            if (skillLevel < 10) {
                drawString(pose, font,
                        String.format(Locale.ROOT, "Следующий: %.2f%% урона",
                                PlayerProgress.getSkillDamagePercent(skillLevel + 1)),
                        x + 9, y + 98, TEXT);
                drawString(pose, font,
                        "Цена: " + PlayerProgress.getSkillUpgradeCost(skillLevel) + " XP",
                        x + 9, y + 113, GOLD);
            } else {
                drawString(pose, font, "Максимальный уровень", x + 9, y + 103, 0xFF83E6A1);
            }

            renderUpgradeButton(pose, mouseX, mouseY, x, bottom - 31, unlocked, skillLevel);
        } else {
            drawString(pose, font,
                    new TextComponent("УМЕНИЕ " + (selectedSkill + 1)).withStyle(ChatFormatting.BOLD),
                    x + 9, y + 12, GOLD);
            if (unlocked) {
                drawString(pose, font, "Это умение появится позже.", x + 9, y + 42, TEXT);
            } else {
                drawString(pose, font, "Откроется на " + requiredLevel + " уровне", x + 9, y + 42, MUTED);
            }
        }
    }

    private void renderUpgradeButton(PoseStack pose, int mouseX, int mouseY,
                                     int panelX, int buttonY, boolean unlocked, int skillLevel) {
        int buttonWidth = 128;
        int buttonHeight = 20;
        int buttonX = panelX + ((PANEL_WIDTH - 114 - buttonWidth) / 2);
        int cost = skillLevel < 10 ? PlayerProgress.getSkillUpgradeCost(skillLevel) : Integer.MAX_VALUE;
        boolean canUpgrade = unlocked && skillLevel < 10 && ClientProgressCache.vanillaXpPoints >= cost;
        boolean hovered = mouseX >= buttonX && mouseX <= buttonX + buttonWidth
                && mouseY >= buttonY && mouseY <= buttonY + buttonHeight;

        int base = canUpgrade ? (hovered ? 0xFF789B78 : 0xFF557755) : 0xFF555555;
        GuiComponent.fill(pose, buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight, 0xFF111111);
        GuiComponent.fill(pose, buttonX + 1, buttonY + 1, buttonX + buttonWidth - 1,
                buttonY + buttonHeight - 1, base);
        String label = skillLevel >= 10 ? "МАКСИМУМ" : "УЛУЧШИТЬ";
        drawCenteredString(pose, font,
                new TextComponent(label).withStyle(ChatFormatting.BOLD),
                buttonX + buttonWidth / 2, buttonY + 6, canUpgrade ? TEXT : MUTED);
    }

    private void renderCloseButton(PoseStack pose, int mouseX, int mouseY) {
        int x = left + PANEL_WIDTH - 17;
        int y = top + 7;
        boolean hovered = mouseX >= x && mouseX <= x + 10 && mouseY >= y && mouseY <= y + 10;
        GuiComponent.fill(pose, x, y, x + 10, y + 10, hovered ? 0xFFAA5555 : 0xFF555555);
        drawCenteredString(pose, font, "x", x + 5, y + 1, TEXT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int closeX = left + PANEL_WIDTH - 17;
        int closeY = top + 7;
        if (mouseX >= closeX && mouseX <= closeX + 10 && mouseY >= closeY && mouseY <= closeY + 10) {
            onClose();
            return true;
        }

        int listX = left + 10;
        int listY = top + 31;
        int rowHeight = 38;
        for (int id = 0; id < 4; id++) {
            int y = listY + id * (rowHeight + 3);
            if (mouseX >= listX && mouseX <= listX + 96 && mouseY >= y && mouseY <= y + rowHeight) {
                selectedSkill = id;
                return true;
            }
        }

        if (selectedSkill == 0) {
            int panelX = left + 114;
            int buttonWidth = 128;
            int buttonX = panelX + ((PANEL_WIDTH - 114 - buttonWidth) / 2);
            int buttonY = top + PANEL_HEIGHT - 10 - 31;
            int skillLevel = Math.max(1, Math.min(10, ClientProgressCache.mightyStrikeLevel));
            int cost = PlayerProgress.getSkillUpgradeCost(skillLevel);
            if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth
                    && mouseY >= buttonY && mouseY <= buttonY + 20
                    && ClientProgressCache.level >= PlayerProgress.getSkillUnlockLevel(0)
                    && skillLevel < 10 && ClientProgressCache.vanillaXpPoints >= cost) {
                NetworkHandler.CHANNEL.sendToServer(new SkillUpgradePacket(0));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
