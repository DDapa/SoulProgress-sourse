package com.soulprogress.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

public class ProgressScreen extends Screen {
    public ProgressScreen() {
        super(new TextComponent("SoulProgress"));
    }

    @Override
    protected void init() {
        int left = (this.width - 240) / 2;
        int top = (this.height - 150) / 2;
        addRenderableWidget(new Button(left + 80, top + 116, 80, 20,
                new TextComponent("Закрыть"), button -> onClose()));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        int left = (this.width - 240) / 2;
        int top = (this.height - 150) / 2;
        GuiComponent.fill(pose, left, top, left + 240, top + 150, 0xE0202028);
        drawCenteredString(pose, this.font, this.title, this.width / 2, top + 12, 0xFFFFFF);
        drawCenteredString(pose, this.font, "SoulProgress: интерфейс прокачки", this.width / 2, top + 42, 0xD8D8D8);
        drawCenteredString(pose, this.font, "Серверная система опыта уже подключена.", this.width / 2, top + 62, 0xAAAAAA);
        drawCenteredString(pose, this.font, "Следующий этап: синхронизация и кнопки навыков.", this.width / 2, top + 80, 0xAAAAAA);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
