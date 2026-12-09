package ru.memesis.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MemesisMenuScreen extends Screen {
    private static final int SHADOW = 0x66000000;
    private static final int BG = 0xF20A100C;
    private static final int SIDE = 0xFF0D1711;
    private static final int CARD = 0xFF121E16;
    private static final int CARD_HOVER = 0xFF19291E;
    private static final int GREEN = 0xFF61F58A;
    private static final int GREEN_DARK = 0xFF245D38;
    private static final int WHITE = 0xFFF1F8F2;
    private static final int MUTED = 0xFF91A99A;
    private static final int LINE = 0xFF263B2D;

    private int selectedTab = 0;
    private boolean neonGlow = true;
    private boolean compactPanel = false;
    private boolean hints = true;

    public MemesisMenuScreen() { super(Text.literal("Memesis Client")); }

    private int panelWidth() { return Math.min(880, this.width - 36); }
    private int panelHeight() { return Math.min(520, this.height - 36); }
    private int left() { return (this.width - panelWidth()) / 2; }
    private int top() { return (this.height - panelHeight()) / 2; }
    private int sideWidth() { return 188; }

    private void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int dy = Math.min(row, h - 1 - row);
            int inset = 0;
            if (dy < radius) {
                double d = radius - dy;
                inset = (int)Math.ceil(radius - Math.sqrt(radius * radius - d * d));
            }
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x99000000);
        int x = left(), y = top(), w = panelWidth(), h = panelHeight(), sw = sideWidth();
        round(ctx, x - 5, y - 5, w + 10, h + 10, 20, SHADOW);
        round(ctx, x, y, w, h, 17, BG);
        round(ctx, x + 1, y + 1, sw + 3, h - 2, 16, SIDE);
        round(ctx, x + 17, y + 16, 34, 34, 11, GREEN_DARK);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("M"), x + 34, y + 27, GREEN);
        ctx.drawText(this.textRenderer, Text.literal("MEMESIS"), x + 61, y + 19, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("CLIENT"), x + 61, y + 33, MUTED, false);
        round(ctx, x + 18, y + 61, sw - 36, 1, 1, LINE);

        String[] tabs = {"ГЛАВНАЯ", "ВНЕШНИЙ ВИД", "НАСТРОЙКИ"};
        String[] icons = {"H", "A", "S"};
        for (int i = 0; i < tabs.length; i++) {
            int ty = y + 82 + i * 49;
            boolean active = selectedTab == i;
            boolean hover = inside(mouseX, mouseY, x + 12, ty - 8, sw - 24, 40);
            if (active || hover) {
                round(ctx, x + 12, ty - 8, sw - 24, 40, 12, active ? 0xFF193322 : CARD_HOVER);
                if (active) round(ctx, x + 12, ty + 2, 3, 20, 2, GREEN);
            }
            round(ctx, x + 25, ty + 2, 25, 25, 8, active ? GREEN_DARK : 0xFF1B2A20);
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(icons[i]), x + 37, ty + 10, active ? GREEN : MUTED);
            ctx.drawText(this.textRenderer, Text.literal(tabs[i]), x + 60, ty + 10, active ? WHITE : MUTED, false);
        }

        round(ctx, x + 18, y + h - 58, sw - 36, 1, 1, LINE);
        round(ctx, x + 19, y + h - 43, 7, 7, 4, GREEN);
        ctx.drawText(this.textRenderer, Text.literal("1.21.1  /  FABRIC"), x + 34, y + h - 45, MUTED, false);

        int cx = x + sw + 30, right = x + w - 28, contentW = right - cx;
        ctx.drawText(this.textRenderer, Text.literal(selectedTab == 0 ? "Добро пожаловать" : selectedTab == 1 ? "Внешний вид" : "Настройки"), cx, y + 25, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("MEMESIS  /  BLACK & NEON"), cx, y + 43, MUTED, false);
        round(ctx, cx, y + 66, contentW, 1, 1, LINE);

        if (selectedTab == 0) drawHome(ctx, cx, y + 86, contentW);
        else if (selectedTab == 1) drawAppearance(ctx, cx, y + 86, contentW);
        else drawSettings(ctx, cx, y + 86, contentW);

        int closeX = right - 112, closeY = y + h - 46;
        boolean closeHover = inside(mouseX, mouseY, closeX, closeY, 112, 30);
        round(ctx, closeX, closeY, 112, 30, 10, closeHover ? GREEN_DARK : CARD);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("ЗАКРЫТЬ"), closeX + 56, closeY + 11, WHITE);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawHome(DrawContext ctx, int x, int y, int width) {
        round(ctx, x, y, width, 118, 16, CARD);
        round(ctx, x + 16, y + 17, 4, 84, 2, GREEN);
        ctx.drawText(this.textRenderer, Text.literal("ТВОЙ КЛИЕНТ. ТВОЙ СТИЛЬ."), x + 34, y + 22, GREEN, false);
        ctx.drawText(this.textRenderer, Text.literal("Добро пожаловать в Memesis"), x + 34, y + 46, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("Настраивай интерфейс и собирай свой набор инструментов."), x + 34, y + 69, MUTED, false);

        int gap = 14, cardW = (width - gap) / 2, cy = y + 134;
        infoCard(ctx, x, cy, cardW, 94, "ВИЗУАЛЬНЫЙ СТИЛЬ", "Black / Neon Green", GREEN);
        infoCard(ctx, x + cardW + gap, cy, cardW, 94, "УПРАВЛЕНИЕ", "Right Shift  /  панель", WHITE);
        ctx.drawText(this.textRenderer, Text.literal("СОСТОЯНИЕ"), x, cy + 116, GREEN, false);
        ctx.drawText(this.textRenderer, Text.literal("Memesis Client загружен и готов к настройке."), x, cy + 139, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("Следующий этап — новые клиентские инструменты."), x, cy + 160, MUTED, false);
    }

    private void drawAppearance(DrawContext ctx, int x, int y, int width) {
        ctx.drawText(this.textRenderer, Text.literal("Настрой внешний вид панели под себя."), x, y, MUTED, false);
        toggle(ctx, x, y + 32, width, "Неоновая подсветка", "Зелёные акценты интерфейса", neonGlow);
        toggle(ctx, x, y + 102, width, "Компактный интерфейс", "Более плотное расположение элементов", compactPanel);
        toggle(ctx, x, y + 172, width, "Подсказки", "Пояснения внутри панели", hints);
    }

    private void drawSettings(DrawContext ctx, int x, int y, int width) {
        infoCard(ctx, x, y, width, 84, "ГОРЯЧАЯ КЛАВИША", "Right Shift  /  открыть панель", GREEN);
        infoCard(ctx, x, y + 98, width, 84, "ВЕРСИЯ ИГРЫ", "Minecraft 1.21.1  /  Fabric", WHITE);
        infoCard(ctx, x, y + 196, width, 84, "ТЕМА", "Memesis Black / Neon Green", GREEN);
    }

    private void infoCard(DrawContext ctx, int x, int y, int w, int h, String title, String subtitle, int accent) {
        round(ctx, x, y, w, h, 14, CARD);
        round(ctx, x + 14, y + 17, 4, h - 34, 2, accent);
        ctx.drawText(this.textRenderer, Text.literal(title), x + 29, y + 20, accent, false);
        ctx.drawText(this.textRenderer, Text.literal(subtitle), x + 29, y + 47, WHITE, false);
    }

    private void toggle(DrawContext ctx, int x, int y, int w, String title, String subtitle, boolean enabled) {
        round(ctx, x, y, w, 58, 13, CARD);
        ctx.drawText(this.textRenderer, Text.literal(title), x + 16, y + 11, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal(subtitle), x + 16, y + 31, MUTED, false);
        int sx = x + w - 58, sy = y + 18;
        round(ctx, sx, sy, 42, 21, 11, enabled && neonGlow ? GREEN_DARK : 0xFF354139);
        round(ctx, enabled ? sx + 23 : sx + 3, sy + 3, 15, 15, 8, enabled ? GREEN : 0xFFB8CDBE);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int x = left(), y = top(), w = panelWidth(), sw = sideWidth();
        for (int i = 0; i < 3; i++) {
            int ty = y + 82 + i * 49;
            if (inside(mouseX, mouseY, x + 12, ty - 8, sw - 24, 40)) { selectedTab = i; return true; }
        }
        int cx = x + sw + 30, contentW = x + w - 28 - cx;
        if (selectedTab == 1) {
            if (inside(mouseX, mouseY, cx, y + 118, contentW, 58)) { neonGlow = !neonGlow; return true; }
            if (inside(mouseX, mouseY, cx, y + 188, contentW, 58)) { compactPanel = !compactPanel; return true; }
            if (inside(mouseX, mouseY, cx, y + 258, contentW, 58)) { hints = !hints; return true; }
        }
        int closeX = x + w - 28 - 112, closeY = y + panelHeight() - 46;
        if (inside(mouseX, mouseY, closeX, closeY, 112, 30)) { this.close(); return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
