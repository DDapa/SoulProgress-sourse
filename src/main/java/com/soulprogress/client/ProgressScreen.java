package com.soulprogress.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.soulprogress.AllocateAttributePacket;
import com.soulprogress.ClientProgressCache;
import com.soulprogress.NetworkHandler;
import com.soulprogress.RequestProgressPacket;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;

public class ProgressScreen extends Screen {
    private static final int PANEL_WIDTH = 440;
    private static final int PANEL_HEIGHT = 293;
    private static final float UI_SCALE = 0.75F;
    private static final ResourceLocation FANTASY_BACKGROUND = new ResourceLocation("soulprogress", "textures/gui/attributes_frame.png");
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
        // Widgets render in screen coordinates, so their sizes must use the same UI scale as the texture.
        addRenderableWidget(new FantasyButton(left + (int)(392 * UI_SCALE), top + (int)(20 * UI_SCALE),
                (int)(24 * UI_SCALE), (int)(24 * UI_SCALE),
                new TextComponent("X"), button -> onClose()));
        // Match the wide recessed plaque at the bottom-center of the PNG frame.
        addRenderableWidget(new FantasyButton(left + (int)(164 * UI_SCALE), top + (int)(238 * UI_SCALE),
                (int)(112 * UI_SCALE), (int)(22 * UI_SCALE),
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
        int y = top + (int)((64 + id * 43) * UI_SCALE);
        addRenderableWidget(new FantasyButton(left + (int)(374 * UI_SCALE), y,
                (int)(24 * UI_SCALE), (int)(23 * UI_SCALE), new TextComponent("+"), button -> {
            int used = pending[0] + pending[1] + pending[2] + pending[3];
            if (used < ClientProgressCache.points) pending[id]++;
        }));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        GuiComponent.fill(pose, 0, 0, this.width, this.height, 0xFF080D18);
        int scaledWidth = (int) (PANEL_WIDTH * UI_SCALE);
        int scaledHeight = (int) (PANEL_HEIGHT * UI_SCALE);
        int screenLeft = (this.width - scaledWidth) / 2;
        int screenTop = (this.height - scaledHeight) / 2;

        pose.pushPose();
        pose.translate(screenLeft, screenTop, 0);
        pose.scale(UI_SCALE, UI_SCALE, 1.0F);
        RenderSystem.setShaderTexture(0, FANTASY_BACKGROUND);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        blit(pose, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 0, 0, 256, 171, 256, 171);

        drawCenteredString(pose, this.font, "✦ ХАРАКТЕРИСТИКИ ✦", 220, 25, 0xFFFFE08A);
        String playerName = this.minecraft != null && this.minecraft.player != null
                ? this.minecraft.player.getName().getString() : "Игрок";
        drawCenteredString(pose, this.font, playerName, 98, 147, 0xFFFFD477);
        drawCenteredString(pose, this.font, "Уровень", 98, 166, 0xFFF0E6D2);
        drawCenteredString(pose, this.font, String.valueOf(ClientProgressCache.level), 98, 184, 0xFFFFE6A6);
        drawCenteredString(pose, this.font, "Soul XP", 98, 204, 0xFFE5D9F5);
        drawCenteredString(pose, this.font, ClientProgressCache.xp + " / " + ClientProgressCache.requiredXp, 98, 218, 0xFFFFFFFF);
        drawBar(pose, 48, 235, 100, 7, ClientProgressCache.xp, ClientProgressCache.requiredXp, 0xFF9A64D5);
        int remaining = Math.max(0, ClientProgressCache.points - pending[0] - pending[1] - pending[2] - pending[3]);
        drawCenteredString(pose, this.font, "Свободные очки: " + remaining, 98, 239, 0xFFFFE7A0);
        drawCenteredString(pose, this.font, "За уровень: +5 очков", 98, 258, 0xFFE5EAF4);

        drawString(pose, this.font, "ТВОИ СПОСОБНОСТИ", 205, 43, 0xFFFFD477);
        drawRightAligned(pose, "УРОВЕНЬ", 365, 43, 0xFFBFD8F5);
        drawAttribute(pose, 0, 0, 0, "Сила", ClientProgressCache.strength + pending[0], "Увеличивает физический урон", "+1% урона за очко", 0xFFB94D43);
        drawAttribute(pose, 0, 0, 1, "Выносливость", ClientProgressCache.endurance + pending[1], "Увеличивает запас здоровья", "+1% здоровья за очко", 0xFF55A65D);
        drawAttribute(pose, 0, 0, 2, "Ловкость", ClientProgressCache.agility + pending[2], "Ускоряет передвижение", "+0,5% скорости за очко", 0xFF4B91D0);
        drawAttribute(pose, 0, 0, 3, "Интеллект", ClientProgressCache.intelligence + pending[3], "Основа будущей магии", "Магические бонусы появятся позже", 0xFF9C65C8);
        pose.popPose();
        super.render(pose, mouseX, mouseY, partialTick);
        renderAttributeTooltip(pose, mouseX, mouseY, screenLeft, screenTop);
    }

    private void drawAttribute(PoseStack pose, int left, int top, int id, String name,
                               int value, String description, String bonus, int accent) {
        int y = 57 + id * 43;
        drawAttributeIcon(pose, 165, y + 8, id);
        drawString(pose, this.font, name, 207, y + 2, 0xFFFFE4AE);
        drawString(pose, this.font, description, 207, y + 15, 0xFFF0F4FA);
        drawString(pose, this.font, bonus, 207, y + 28, 0xFFFFD84D);
        drawRightAligned(pose, String.valueOf(value), 366, y + 9, 0xFFFFFFFF);
    }

    // Jewel-like emblems with layered shading and a soft colored halo.
    private void drawAttributeIcon(PoseStack pose, int x, int y, int id) {
        int[] glow = {0x66F07845, 0x6659E879, 0x6654BFFF, 0x66C36BFF};
        int[] jewel = {0xFFB94732, 0xFF258A55, 0xFF286DB5, 0xFF813BB4};
        String[] glyphs = {"⚔", "♥", "❧", "✦"};
        GuiComponent.fill(pose, x - 5, y - 5, x + 23, y + 23, glow[id]);
        GuiComponent.fill(pose, x - 3, y - 3, x + 21, y + 21, 0xFF080D18);
        GuiComponent.fill(pose, x - 2, y - 2, x + 20, y + 20, jewel[id]);
        GuiComponent.fill(pose, x, y, x + 18, y + 18, 0x55303040);
        GuiComponent.fill(pose, x + 2, y + 1, x + 9, y + 3, 0x88FFFFFF);
        drawCenteredString(pose, this.font, glyphs[id], x + 9, y + 4, 0xFFFFF2D0);
    }
    /** Displays live stats when hovering an attribute icon; pending points are included. */
    private void renderAttributeTooltip(PoseStack pose, int mouseX, int mouseY, int screenLeft, int screenTop) {
        int hovered = -1;
        for (int id = 0; id < 4; id++) {
            int iconX = screenLeft + (int)(160 * UI_SCALE);
            int iconY = screenTop + (int)((60 + id * 43) * UI_SCALE);
            int iconSize = (int)(28 * UI_SCALE);
            if (mouseX >= iconX && mouseX < iconX + iconSize
                    && mouseY >= iconY && mouseY < iconY + iconSize) {
                hovered = id;
                break;
            }
        }
        if (hovered < 0 || this.minecraft == null || this.minecraft.player == null) return;

        net.minecraft.world.entity.player.Player player = this.minecraft.player;
        java.util.List<String> lines = new java.util.ArrayList<>();
        int strength = ClientProgressCache.strength + pending[0];
        int agility = ClientProgressCache.agility + pending[2];
        int endurance = ClientProgressCache.endurance + pending[1];
        int intelligence = ClientProgressCache.intelligence + pending[3];

        switch (hovered) {
            case 0: {
                double multiplier = 1.0D + strength * 0.01D;
                double bareHandDamage = multiplier;
                double heldDamage = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue() * multiplier;
                lines.add("Текущий физический урон");
                lines.add(String.format(java.util.Locale.ROOT, "Без оружия: %.1f", bareHandDamage));
                lines.add(String.format(java.util.Locale.ROOT, "С предметом в руке: %.1f", heldDamage));
                lines.add(String.format(java.util.Locale.ROOT, "Бонус Силы: +%d%%", strength));
                lines.add("Итог зависит от брони цели и критов.");
                break;
            }
            case 1: {
                double maxHealth = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).getBaseValue()
                        * (1.0D + endurance * 0.01D);
                lines.add("Запас здоровья");
                lines.add(String.format(java.util.Locale.ROOT, "Максимум: %.1f HP", maxHealth));
                lines.add(String.format(java.util.Locale.ROOT, "Бонус Выносливости: +%d%%", endurance));
                lines.add(String.format(java.util.Locale.ROOT, "Сейчас: %.1f HP", player.getHealth()));
                break;
            }
            case 2: {
                double baseSpeed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).getBaseValue();
                double effectiveSpeed = baseSpeed * (1.0D + agility * 0.005D);
                lines.add("Скорость передвижения");
                lines.add(String.format(java.util.Locale.ROOT, "Базовая: %.4f", baseSpeed));
                lines.add(String.format(java.util.Locale.ROOT, "С бонусом: %.4f", effectiveSpeed));
                lines.add(String.format(java.util.Locale.ROOT, "Бонус Ловкости: +%.1f%%", agility * 0.5D));
                break;
            }
            case 3:
                lines.add("Интеллект: " + intelligence);
                lines.add("Магические бонусы появятся");
                lines.add("в будущих обновлениях.");
                break;
            default:
                return;
        }

        int width = 0;
        for (String line : lines) width = Math.max(width, this.font.width(line));
        width += 12;
        int height = lines.size() * 11 + 8;
        int x = Math.max(4, Math.min(mouseX + 12, this.width - width - 4));
        int y = Math.max(4, Math.min(mouseY + 10, this.height - height - 4));
        GuiComponent.fill(pose, x, y, x + width, y + height, 0xF0081930);
        GuiComponent.fill(pose, x, y, x + width, y + 1, 0xFFFFD477);
        GuiComponent.fill(pose, x, y + height - 1, x + width, y + height, 0xFFB87924);
        GuiComponent.fill(pose, x, y, x + 1, y + height, 0xFFB87924);
        GuiComponent.fill(pose, x + width - 1, y, x + width, y + height, 0xFFB87924);
        for (int i = 0; i < lines.size(); i++) {
            drawString(pose, this.font, lines.get(i), x + 6, y + 5 + i * 11,
                    i == 0 ? 0xFFFFD477 : 0xFFF0F4FA);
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

    /** Custom gold-and-sapphire button skin matching the menu frame. */
    private static class FantasyButton extends Button {
        FantasyButton(int x, int y, int width, int height, net.minecraft.network.chat.Component message, OnPress onPress) {
            super(x, y, width, height, message, onPress);
        }

        @Override
        public void renderButton(PoseStack pose, int mouseX, int mouseY, float partialTick) {
            boolean hovered = this.isHoveredOrFocused();
            int outer = !this.active ? 0xFF66502B : hovered ? 0xFFFFE18A : 0xFFB87924;
            int edge = !this.active ? 0xFF403A32 : hovered ? 0xFFFFF0B0 : 0xFFFFC34D;
            int face = !this.active ? 0xFF182334 : hovered ? 0xFF17436A : 0xFF0B2542;
            int highlight = hovered ? 0xFF4A83A8 : 0xFF244C70;

            GuiComponent.fill(pose, this.x, this.y, this.x + this.width, this.y + this.height, outer);
            GuiComponent.fill(pose, this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, edge);
            GuiComponent.fill(pose, this.x + 2, this.y + 2, this.x + this.width - 2, this.y + this.height - 2, face);
            GuiComponent.fill(pose, this.x + 3, this.y + 3, this.x + this.width - 3, this.y + 4, highlight);
            GuiComponent.fill(pose, this.x + 3, this.y + this.height - 4, this.x + this.width - 3, this.y + this.height - 3, 0xAA050D19);

            int textColor = !this.active ? 0xFF9A927F : hovered ? 0xFFFFFFD0 : 0xFFFFD978;
            drawCenteredString(pose, Minecraft.getInstance().font, this.getMessage(),
                    this.x + this.width / 2, this.y + (this.height - 8) / 2, textColor);
        }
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
