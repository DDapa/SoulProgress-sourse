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
    private static final float UI_SCALE = 0.75F;
    private final int[] pending = new int[4];

    public ProgressScreen() {
        super(new TextComponent("Характеристики персонажа"));
    }

    @Override
    protected void init() {
        int scaledWidth = (int) (PANEL_WIDTH * UI_SCALE);
        int scaledHeight = (int) (PANEL_HEIGHT * UI_SCALE);
        int left = (this.width - scaledWidth) / 2;
        int top = (this.height - scaledHeight) / 2;
        NetworkHandler.CHANNEL.sendToServer(new RequestProgressPacket());
        for (int id = 0; id < 4; id++) addAttributeButton(left, top, id);
        addRenderableWidget(new Button(left + (int)(408 * UI_SCALE), top + (int)(8 * UI_SCALE), 16, 16,
                new TextComponent("X"), button -> onClose()));
        addRenderableWidget(new Button(left + (int)(170 * UI_SCALE), top + (int)(241 * UI_SCALE), 75, 17,
                new TextComponent("Подтвердить"), button -> {
                    for (int id = 0; id < pending.length; id++) {
                        for (int i = 0; i < pending[id]; i++) {
                            NetworkHandler.CHANNEL.sendToServer(new AllocateAttributePacket(id));
                        }
                        pending[id] = 0;
                    }
                    NetworkHandler.CHANNEL.sendToServer(new RequestProgressPacket());
                }));
    }

    private void addAttributeButton(int left, int top, int id) {
        int y = top + (int)((75 + id * 43) * UI_SCALE);
        addRenderableWidget(new Button(left + (int)(390 * UI_SCALE), y, 21, 19, new TextComponent("+"), button -> {
            int used = pending[0] + pending[1] + pending[2] + pending[3];
            if (used < ClientProgressCache.points) pending[id]++;
        }));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        GuiComponent.fill(pose, 0, 0, this.width, this.height, 0x66070D18);
        int scaledWidth = (int) (PANEL_WIDTH * UI_SCALE);
        int scaledHeight = (int) (PANEL_HEIGHT * UI_SCALE);
        pose.pushPose();
        pose.translate((this.width - scaledWidth) / 2.0F, (this.height - scaledHeight) / 2.0F, 0);
        pose.scale(UI_SCALE, UI_SCALE, 1.0F);
        int left = 0;
        int top = 0;

        GuiComponent.fill(pose, left - 3, top - 3, left + PANEL_WIDTH + 3, top + PANEL_HEIGHT + 3, 0xFF60451F);
        GuiComponent.fill(pose, left - 1, top - 1, left + PANEL_WIDTH + 1, top + PANEL_HEIGHT + 1, 0xFFE0B85F);
        GuiComponent.fill(pose, left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF00D1421);
        GuiComponent.fill(pose, left + 2, top + 2, left + PANEL_WIDTH - 2, top + PANEL_HEIGHT - 2, 0xF019202D);
        GuiComponent.fill(pose, left + 10, top + 8, left + PANEL_WIDTH - 10, top + 39, 0xFF222A3A);
        GuiComponent.fill(pose, left + 10, top + 8, left + PANEL_WIDTH - 10, top + 9, 0xFFFFD477);
        drawCenteredString(pose, this.font, "✦ ХАРАКТЕРИСТИКИ ✦", this.width / 2, top + 19, 0xFFFFE2A0);

        int cardLeft = left + 12;
        int cardTop = top + 48;
        GuiComponent.fill(pose, cardLeft, cardTop, cardLeft + 116, top + 231, 0xFF202A3A);
        GuiComponent.fill(pose, cardLeft, cardTop, cardLeft + 116, cardTop + 2, 0xFFD4A94F);
        drawCenteredString(pose, this.font, "ГЕРОЙ", cardLeft + 58, cardTop + 10, 0xFFFFD477);
        drawCenteredString(pose, this.font, "Уровень", cardLeft + 58, cardTop + 31, 0xFFBFCADD);
        drawCenteredString(pose, this.font, String.valueOf(ClientProgressCache.level), cardLeft + 58, cardTop + 44, 0xFFFFE6B0);
        GuiComponent.fill(pose, cardLeft + 9, cardTop + 66, cardLeft + 107, cardTop + 67, 0xFF75603D);
        drawCenteredString(pose, this.font, "SOUL XP", cardLeft + 58, cardTop + 77, 0xFFD7C7E9);
        drawCenteredString(pose, this.font, ClientProgressCache.xp + " / " + ClientProgressCache.requiredXp, cardLeft + 58, cardTop + 91, 0xFFFFFFFF);
        drawBar(pose, cardLeft + 9, cardTop + 108, 98, 7, ClientProgressCache.xp, ClientProgressCache.requiredXp, 0xFF9A64D5);
        drawCenteredString(pose, this.font, "СВОБОДНЫЕ ОЧКИ", cardLeft + 58, cardTop + 132, 0xFFBFCADD);
        int remaining = Math.max(0, ClientProgressCache.points - pending[0] - pending[1] - pending[2] - pending[3]);
        drawCenteredString(pose, this.font, String.valueOf(remaining), cardLeft + 58, cardTop + 150, 0xFFFFD477);
        drawCenteredString(pose, this.font, "За каждый уровень", cardLeft + 58, cardTop + 177, 0xFF9EABC0);
        drawCenteredString(pose, this.font, "получай 5 очков", cardLeft + 58, cardTop + 189, 0xFF9EABC0);

        int statsLeft = left + 137;
        GuiComponent.fill(pose, statsLeft, cardTop, left + PANEL_WIDTH - 12, top + 231, 0xFF171F2C);
        drawString(pose, this.font, "ТВОИ СПОСОБНОСТИ", statsLeft + 9, cardTop + 8, 0xFFFFD477);
        drawRightAligned(pose, "УРОВЕНЬ", left + 380, cardTop + 8, 0xFF9EABC0);
        drawAttribute(pose, statsLeft, cardTop, 0, "Сила", ClientProgressCache.strength + pending[0], "Увеличивает физический урон", "+1% урона за очко", 0xFFB94D43);
        drawAttribute(pose, statsLeft, cardTop, 1, "Выносливость", ClientProgressCache.endurance + pending[1], "Повышает максимальное здоровье", "+1% здоровья за очко", 0xFF55A65D);
        drawAttribute(pose, statsLeft, cardTop, 2, "Ловкость", ClientProgressCache.agility + pending[2], "Ускоряет передвижение персонажа", "+0,5% скорости за очко", 0xFF4B91D0);
        drawAttribute(pose, statsLeft, cardTop, 3, "Интеллект", ClientProgressCache.intelligence + pending[3], "Основа будущих магических умений", "Магические бонусы появятся позже", 0xFF9C65C8);
        pose.popPose();
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void drawAttribute(PoseStack pose, int left, int top, int id, String name,
                               int value, String description, String bonus, int accent) {
        int y = top + 27 + id * 43;
        GuiComponent.fill(pose, left + 5, y, left + 278, y + 39, 0xFF242E3E);
        GuiComponent.fill(pose, left + 5, y, left + 8, y + 39, accent);
        drawString(pose, this.font, name, left + 14, y + 4, 0xFFFFE4AE);
        drawString(pose, this.font, description, left + 14, y + 17, 0xFFD0D8E5);
        drawString(pose, this.font, bonus, left + 14, y + 29, 0xFFB7C4D7);
        drawRightAligned(pose, String.valueOf(value), left + 270, y + 11, 0xFFFFFFFF);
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
    public void onClose() {
        for (int i = 0; i < pending.length; i++) pending[i] = 0;
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
