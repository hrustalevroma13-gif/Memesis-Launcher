package ru.memesis.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class MemesisMenuScreen extends Screen {
    private static final int PANEL = 0xF20B100D;
    private static final int PANEL_EDGE = 0xFF263B2C;
    private static final int GREEN = 0xFF70C98A;
    private static final int MUTED = 0xFF9AA99E;

    public MemesisMenuScreen() {
        super(Text.literal("Memesis Client"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(430, this.width - 32);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(28, (this.height - 300) / 2);
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> this.client.setScreen(null))
                .dimensions(left + panelWidth - 104, top + 258, 88, 24)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Keep the world visible but remove Minecraft's heavy menu blur.
        context.fill(0, 0, this.width, this.height, 0x80000000);
        int panelWidth = Math.min(430, this.width - 32);
        int panelHeight = 300;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        context.fill(left - 1, top - 1, left + panelWidth + 1, top + panelHeight + 1, PANEL_EDGE);
        context.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        context.fill(left, top, left + panelWidth, top + 3, GREEN);
        context.drawTextWithShadow(this.textRenderer, Text.literal("MEMESIS"), left + 22, top + 20, GREEN);
        context.drawTextWithShadow(this.textRenderer, Text.literal("CLIENT  /  STEALTH"), left + 22, top + 39, MUTED);
        context.fill(left + 22, top + 61, left + panelWidth - 22, top + 62, PANEL_EDGE);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Панель Memesis Client"), left + 22, top + 82, 0xFFE7EEE9);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Меню открывается клавишей Right Shift"), left + 22, top + 103, MUTED);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Основа готова. Функции будут добавляться"), left + 22, top + 132, MUTED);
        context.drawTextWithShadow(this.textRenderer, Text.literal("по категориям без обхода античита."), left + 22, top + 151, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
