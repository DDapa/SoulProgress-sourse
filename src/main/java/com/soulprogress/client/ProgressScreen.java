package com.soulprogress.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.soulprogress.AllocateAttributePacket;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.NetworkHandler;
import com.soulprogress.RequestProgressPacket;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

public class ProgressScreen extends Screen {
    private static final int PANEL_WIDTH = 440;
    private static final int PANEL_HEIGHT = 270;

    public ProgressScreen() {
        super(new TextComponent("Характеристики персонажа"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        NetworkHandler.CHANNEL.sendToServer(new RequestProgressPacket());

        addAttributeButton(left, top, 0);
        addAttributeButton(left, top, 1);
        addAttributeButton(left, top, 2);
        addAttributeButton(left, top, 3);

        addRenderableWidget(new Button(left + 180, top + 240, 80, 20,
                new TextComponent("Закрыть"), button -> onClose()));
    }

    private void addAttributeButton(int left, int top, int id) {
        int y = top + 91 + id * 42;
        addRenderableWidget(new Button(left + 378, y, 42, 20,
                new TextComponent("+1"), button ->
                        NetworkHandler.CHANNEL.sendToServer(new AllocateAttributePacket(id))));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        // Main frame and header.
        GuiComponent.fill(pose, left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0101420);
        GuiComponent.fill(pose, left + 1, top + 1, left + PANEL_WIDTH - 1, top + 2, 0xFFD8B66A);
        GuiComponent.fill(pose, left + 1, top + 1, left + 2, top + PANEL_HEIGHT - 1, 0xFF8F7040);
        GuiComponent.fill(pose, left + PANEL_WIDTH - 2, top + 1, left + PANEL_WIDTH - 1,
                top + PANEL_HEIGHT - 1, 0xFF8F7040);
        GuiComponent.fill(pose, left + 1, top + PANEL_HEIGHT - 2, left + PANEL_WIDTH - 1,
                top + PANEL_HEIGHT - 1, 0xFF8F7040);
        GuiComponent.fill(pose, left + 10, top + 9, left + PANEL_WIDTH - 10, top + 35, 0xFF252D3D);
        drawCenteredString(pose, this.font, this.title, this.width / 2, top + 18, 0xFFFFE3A0);

        // Hero summary card.
        int cardLeft = left + 12;
        int cardTop = top + 45;
        GuiComponent.fill(pose, cardLeft, cardTop, cardLeft + 122, top + 226, 0xFF1C2432);
        GuiComponent.fill(pose, cardLeft, cardTop, cardLeft + 122, cardTop + 1, 0xFF8F7040);
        drawCenteredString(pose, this.font, "ПЕРСОНАЖ", cardLeft + 61, cardTop + 10, 0xFFD9BD7C);
        drawCenteredString(pose, this.font, "Уровень " + ClientProgressCache.level,
                cardLeft + 61, cardTop + 34, 0xFFFFFFFF);

        drawString(pose, this.font, "Soul XP", cardLeft + 10, cardTop + 62, 0xFFD6C7E8);
        drawRightAligned(pose, String.valueOf(ClientProgressCache.xp) + " / "
                + ClientProgressCache.requiredXp, cardLeft + 112, cardTop + 62, 0xFFBDB4CE);
        drawBar(pose, cardLeft + 10, cardTop + 76, 102, 7,
                ClientProgressCache.xp, ClientProgressCache.requiredXp, 0xFF9A64C7);
        drawString(pose, this.font, "Свободные очки", cardLeft + 10, cardTop + 101, 0xFFBFC9D9);
        drawCenteredString(pose, this.font, String.valueOf(ClientProgressCache.points),
                cardLeft + 61, cardTop + 119, 0xFFFFD778);
        GuiComponent.fill(pose, cardLeft + 10, cardTop + 145, cardLeft + 112, cardTop + 146, 0xFF46536A);
        drawCenteredString(pose, this.font, "Получай очки", cardLeft + 61, cardTop + 157, 0xFF9EABC0);
        drawCenteredString(pose, this.font, "за новые уровни", cardLeft + 61, cardTop + 169, 0xFF9EABC0);

        // Attribute list.
        int statsLeft = left + 145;
        GuiComponent.fill(pose, statsLeft, cardTop, left + PANEL_WIDTH - 12, top + 226, 0xFF1A202C);
        drawString(pose, this.font, "ХАРАКТЕРИСТИКИ", statsLeft + 12, cardTop + 10, 0xFFD9BD7C);
        drawRightAligned(pose, "ЗНАЧЕНИЕ", left + 410, cardTop + 10, 0xFF9EABC0);

        drawAttribute(pose, statsLeft, cardTop, 0, "Сила", ClientProgressCache.strength,
                "+1% физического урона за очко");
        drawAttribute(pose, statsLeft, cardTop, 1, "Ловкость", ClientProgressCache.agility,
                "+0,5% скорости передвижения за очко");
        drawAttribute(pose, statsLeft, cardTop, 2, "Выносливость", ClientProgressCache.endurance,
                "+1% максимального здоровья за очко");
        drawAttribute(pose, statsLeft, cardTop, 3, "Интеллект", ClientProgressCache.intelligence,
                "Потенциал магических способностей");

        drawCenteredString(pose, this.font, "Наведите на характеристику, чтобы изучить её бонус",
                this.width / 2, top + 226, 0xFF8997AC);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void drawAttribute(PoseStack pose, int left, int top, int id, String name,
                               int value, String description) {
        int y = top + 34 + id * 42;
        int rowColor = (id % 2 == 0) ? 0xFF222B3A : 0xFF1E2735;
        GuiComponent.fill(pose, left + 7, y - 4, left + 270, y + 34, rowColor);
        drawString(pose, this.font, name, left + 15, y + 1, 0xFFFFFFFF);
        drawString(pose, this.font, description, left + 15, y + 16, 0xFFADB8C9);
        drawRightAligned(pose, String.valueOf(value), left + 257, y + 8, 0xFFFFD778);
        if (id < 3) {
            GuiComponent.fill(pose, left + 15, y + 36, left + 260, y + 37, 0xFF394457);
        }
    }

    private void drawBar(PoseStack pose, int x, int y, int width, int height,
                         int value, int max, int color) {
        GuiComponent.fill(pose, x, y, x + width, y + height, 0xFF090D14);
        if (max > 0 && value > 0) {
            int filled = Math.max(1, Math.min(width, (int) (width * (value / (float) max))));
            GuiComponent.fill(pose, x, y, x + filled, y + height, color);
        }
        GuiComponent.fill(pose, x, y, x + width, y + 1, 0xFF596477);
    }

    private void drawRightAligned(PoseStack pose, String text, int right, int y, int color) {
        drawString(pose, this.font, text, right - this.font.width(text), y, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
