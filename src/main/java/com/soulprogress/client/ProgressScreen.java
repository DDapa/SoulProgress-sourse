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
    public ProgressScreen() {
        super(new TextComponent("Характеристики персонажа"));
    }

    @Override
    protected void init() {
        int left = (this.width - 360) / 2;
        int top = (this.height - 230) / 2;
        NetworkHandler.CHANNEL.sendToServer(new RequestProgressPacket());

        addRenderableWidget(new Button(left + 140, top + 194, 80, 20,
                new TextComponent("Закрыть"), button -> onClose()));

        addAttributeButton(left, top, 0);
        addAttributeButton(left, top, 1);
        addAttributeButton(left, top, 2);
        addAttributeButton(left, top, 3);
    }

    private void addAttributeButton(int left, int top, int id) {
        int y = top + 72 + id * 30;
        addRenderableWidget(new Button(left + 292, y - 4, 42, 20,
                new TextComponent("+1"), button ->
                        NetworkHandler.CHANNEL.sendToServer(new AllocateAttributePacket(id))));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        int left = (this.width - 360) / 2;
        int top = (this.height - 230) / 2;
        GuiComponent.fill(pose, left, top, left + 360, top + 230, 0xF0181C28);
        GuiComponent.fill(pose, left + 8, top + 8, left + 352, top + 40, 0xFF293449);
        drawCenteredString(pose, this.font, this.title, this.width / 2, top + 17, 0xFFFFFF);

        drawString(pose, this.font, "Уровень: " + ClientProgressCache.level, left + 18, top + 50, 0xFFFFFF);
        drawString(pose, this.font, "Soul XP: " + ClientProgressCache.xp + " / " + ClientProgressCache.requiredXp,
                left + 145, top + 50, 0xD6DCE8);
        drawString(pose, this.font, "Свободные очки: " + ClientProgressCache.points, left + 18, top + 62, 0xFFE08A);

        drawAttribute(pose, left, top, 0, "Сила", ClientProgressCache.strength,
                "+1% к физическому урону за очко");
        drawAttribute(pose, left, top, 1, "Ловкость", ClientProgressCache.agility,
                "+0,5% к скорости передвижения за очко");
        drawAttribute(pose, left, top, 2, "Выносливость", ClientProgressCache.endurance,
                "+1% к максимальному здоровью за очко");
        drawAttribute(pose, left, top, 3, "Интеллект", ClientProgressCache.intelligence,
                "Будущие магические способности");

        GuiComponent.fill(pose, left + 18, top + 190, left + 342, top + 191, 0xFF46536A);
        drawCenteredString(pose, this.font, "Распределяй очки по своему усмотрению", this.width / 2,
                top + 178, 0xAAB8CC);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private void drawAttribute(PoseStack pose, int left, int top, int id, String name,
                               int value, String description) {
        int y = top + 72 + id * 30;
        drawString(pose, this.font, name + ": " + value, left + 18, y, 0xFFFFFF);
        drawString(pose, this.font, description, left + 112, y, 0xAEB9C9);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
