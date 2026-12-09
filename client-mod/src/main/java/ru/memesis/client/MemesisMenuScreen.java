package ru.memesis.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class MemesisMenuScreen extends Screen {
    private static final int PANEL = 0xFF080D0A;
    private static final int EDGE = 0xFF39D353;
    private static final int GREEN = 0xFF70FF91;
    private static final int WHITE = 0xFFF2FFF5;
    private static final int MUTED = 0xFFB8CDBE;

    public MemesisMenuScreen() {
        super(Text.literal("Memesis Client"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(600, this.width - 32);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - 360) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("ЗАКРЫТЬ"), button -> this.client.setScreen(null))
                .dimensions(left + panelWidth - 142, top + 310, 118, 30)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Clear, sharp world background: dark overlay only, no blur.
        context.fill(0, 0, this.width, this.height, 0x99000000);
        int panelWidth = Math.min(600, this.width - 32);
        int panelHeight = 360;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        context.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, EDGE);
        context.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        context.fill(left, top, left + panelWidth, top + 5, GREEN);

        context.getMatrices().push();
        context.getMatrices().translate(left + 28, top + 25, 0);
        context.getMatrices().scale(1.7f, 1.7f, 1.0f);
        context.drawText(this.textRenderer, Text.literal("MEMESIS"), 0, 0, GREEN, false);
        context.getMatrices().pop();

        context.drawText(this.textRenderer, Text.literal("CLIENT  /  BLACK • GREEN EDITION"), left + 29, top + 66, MUTED, false);
        context.fill(left + 28, top + 91, left + panelWidth - 28, top + 93, EDGE);
        context.drawText(this.textRenderer, Text.literal("ПАНЕЛЬ УПРАВЛЕНИЯ"), left + 29, top + 117, WHITE, false);
        context.drawText(this.textRenderer, Text.literal("Меню успешно открыто клавишей RIGHT SHIFT."), left + 29, top + 145, MUTED, false);
        context.drawText(this.textRenderer, Text.literal("Здесь будут собраны настройки и визуальные функции клиента."), left + 29, top + 174, MUTED, false);
        context.fill(left + 28, top + 215, left + panelWidth - 28, top + 216, 0xFF263B2C);
        context.drawText(this.textRenderer, Text.literal("СТАТУС"), left + 29, top + 239, GREEN, false);
        context.drawText(this.textRenderer, Text.literal("Клиент активен  •  Minecraft 1.21.1  •  Fabric"), left + 29, top + 264, WHITE, false);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
