package ru.memesis.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MemesisMenuScreen extends Screen {
    private static final int BG = 0xF2080D0A;
    private static final int SIDE = 0xFF0B120D;
    private static final int CARD = 0xFF101A13;
    private static final int CARD_HOVER = 0xFF17251B;
    private static final int GREEN = 0xFF55F27A;
    private static final int GREEN_DARK = 0xFF1E7137;
    private static final int WHITE = 0xFFF1F8F2;
    private static final int MUTED = 0xFF9AAF9E;
    private static final int LINE = 0xFF203528;

    private int selectedTab = 0;
    private boolean neonGlow = true;
    private boolean compactPanel = false;
    private boolean hints = true;

    public MemesisMenuScreen() {
        super(Text.literal("Memesis Client"));
    }

    private int panelWidth() { return Math.min(900, this.width - 36); }
    private int panelHeight() { return Math.min(540, this.height - 36); }
    private int left() { return (this.width - panelWidth()) / 2; }
    private int top() { return (this.height - panelHeight()) / 2; }
    private int sideWidth() { return 190; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x99000000);
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, GREEN_DARK);
        ctx.fill(x, y, x + w, y + h, BG);
        ctx.fill(x, y, x + w, y + 4, GREEN);
        ctx.fill(x, y + 4, x + sideWidth(), y + h, SIDE);
        ctx.fill(x + sideWidth(), y + 4, x + sideWidth() + 1, y + h - 1, LINE);

        ctx.drawText(this.textRenderer, Text.literal("M"), x + 22, y + 22, GREEN, false);
        ctx.drawText(this.textRenderer, Text.literal("MEMESIS"), x + 44, y + 21, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("CLIENT"), x + 44, y + 34, MUTED, false);
        ctx.fill(x + 18, y + 58, x + sideWidth() - 18, y + 59, LINE);

        String[] tabs = {"ГЛАВНАЯ", "ВНЕШНИЙ ВИД", "НАСТРОЙКИ"};
        String[] icons = {"⌂", "◇", "⚙"};
        for (int i = 0; i < tabs.length; i++) {
            int ty = y + 78 + i * 48;
            boolean active = selectedTab == i;
            boolean hover = inside(mouseX, mouseY, x + 12, ty - 8, sideWidth() - 24, 38);
            if (active) {
                ctx.fill(x + 12, ty - 8, x + sideWidth() - 12, ty + 30, 0xFF14291A);
                ctx.fill(x + 12, ty - 8, x + 15, ty + 30, GREEN);
            } else if (hover) {
                ctx.fill(x + 12, ty - 8, x + sideWidth() - 12, ty + 30, CARD_HOVER);
            }
            ctx.drawText(this.textRenderer, Text.literal(icons[i]), x + 25, ty + 3, active ? GREEN : MUTED, false);
            ctx.drawText(this.textRenderer, Text.literal(tabs[i]), x + 48, ty + 4, active ? WHITE : MUTED, false);
        }

        ctx.fill(x + 18, y + h - 54, x + sideWidth() - 18, y + h - 53, LINE);
        ctx.drawText(this.textRenderer, Text.literal("MEMESIS CLIENT  •  1.21.1"), x + 18, y + h - 38, MUTED, false);

        int cx = x + sideWidth() + 30;
        int right = x + w - 30;
        ctx.drawText(this.textRenderer, Text.literal(selectedTab == 0 ? "Добро пожаловать" : selectedTab == 1 ? "Внешний вид" : "Настройки"), cx, y + 27, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("BLACK / GREEN  •  CLIENT INTERFACE"), cx, y + 44, MUTED, false);
        ctx.fill(cx, y + 66, right, y + 67, LINE);

        if (selectedTab == 0) {
            drawHome(ctx, cx, y + 88, right - cx, mouseX, mouseY);
        } else if (selectedTab == 1) {
            drawAppearance(ctx, cx, y + 88, right - cx, mouseX, mouseY);
        } else {
            drawSettings(ctx, cx, y + 88, right - cx, mouseX, mouseY);
        }

        int closeX = right - 104, closeY = y + h - 48;
        boolean closeHover = inside(mouseX, mouseY, closeX, closeY, 104, 30);
        ctx.fill(closeX, closeY, closeX + 104, closeY + 30, closeHover ? GREEN_DARK : CARD);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("ЗАКРЫТЬ"), closeX + 52, closeY + 11, WHITE);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawHome(DrawContext ctx, int x, int y, int width, int mx, int my) {
        ctx.fill(x, y, x + width, y + 112, CARD);
        ctx.fill(x, y, x + 3, y + 112, GREEN);
        ctx.drawText(this.textRenderer, Text.literal("ТВОЙ КЛИЕНТ. ТВОЙ СТИЛЬ."), x + 20, y + 20, GREEN, false);
        ctx.drawText(this.textRenderer, Text.literal("Добро пожаловать в Memesis Client"), x + 20, y + 43, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("Настраивай интерфейс и собирай свой набор инструментов."), x + 20, y + 66, MUTED, false);

        int gap = 14, cardW = (width - gap) / 2, cy = y + 128;
        drawInfoCard(ctx, x, cy, cardW, 92, "ВИЗУАЛЬНЫЙ СТИЛЬ", "Чёрная тема и неоновые акценты", GREEN);
        drawInfoCard(ctx, x + cardW + gap, cy, cardW, 92, "УПРАВЛЕНИЕ", "Right Shift  •  открыть / закрыть", WHITE);
        ctx.drawText(this.textRenderer, Text.literal("СОСТОЯНИЕ"), x, cy + 116, GREEN, false);
        ctx.drawText(this.textRenderer, Text.literal("Memesis Client загружен и готов к настройке."), x, cy + 139, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal("Следующий этап — добавление отдельных клиентских модулей."), x, cy + 160, MUTED, false);
    }

    private void drawAppearance(DrawContext ctx, int x, int y, int width, int mx, int my) {
        ctx.drawText(this.textRenderer, Text.literal("Настрой внешний вид панели под себя."), x, y, MUTED, false);
        drawToggle(ctx, x, y + 34, width, "Неоновая подсветка", "Зелёные акценты интерфейса", neonGlow, mx, my);
        drawToggle(ctx, x, y + 104, width, "Компактный интерфейс", "Более плотное расположение элементов", compactPanel, mx, my);
        drawToggle(ctx, x, y + 174, width, "Подсказки", "Пояснения внутри панели", hints, mx, my);
        ctx.drawText(this.textRenderer, Text.literal("Изменения применяются к интерфейсу клиента."), x, y + 270, MUTED, false);
    }

    private void drawSettings(DrawContext ctx, int x, int y, int width, int mx, int my) {
        drawInfoCard(ctx, x, y, width, 86, "ГОРЯЧАЯ КЛАВИША", "Right Shift  •  открыть панель", GREEN);
        drawInfoCard(ctx, x, y + 102, width, 86, "ВЕРСИЯ ИГРЫ", "Minecraft 1.21.1  •  Fabric", WHITE);
        drawInfoCard(ctx, x, y + 204, width, 86, "ТЕМА", "Memesis Black / Neon Green", GREEN);
    }

    private void drawInfoCard(DrawContext ctx, int x, int y, int w, int h, String title, String subtitle, int accent) {
        ctx.fill(x, y, x + w, y + h, CARD);
        ctx.fill(x, y, x + 3, y + h, accent);
        ctx.drawText(this.textRenderer, Text.literal(title), x + 16, y + 19, accent, false);
        ctx.drawText(this.textRenderer, Text.literal(subtitle), x + 16, y + 45, WHITE, false);
    }

    private void drawToggle(DrawContext ctx, int x, int y, int w, String title, String subtitle, boolean enabled, int mx, int my) {
        ctx.fill(x, y, x + w, y + 58, CARD);
        ctx.drawText(this.textRenderer, Text.literal(title), x + 15, y + 12, WHITE, false);
        ctx.drawText(this.textRenderer, Text.literal(subtitle), x + 15, y + 31, MUTED, false);
        int sx = x + w - 58, sy = y + 17;
        ctx.fill(sx, sy, sx + 42, sy + 22, enabled ? GREEN_DARK : 0xFF354139);
        ctx.fill(enabled ? sx + 23 : sx + 3, sy + 3, enabled ? sx + 39 : sx + 19, sy + 19, enabled ? GREEN : 0xFFB8CDBE);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int side = sideWidth();
        for (int i = 0; i < 3; i++) {
            int ty = y + 78 + i * 48;
            if (inside(mouseX, mouseY, x + 12, ty - 8, side - 24, 38)) {
                selectedTab = i;
                return true;
            }
        }
        int cx = x + side + 30, contentY = y + 88, contentW = x + w - 30 - cx;
        if (selectedTab == 1) {
            if (inside(mouseX, mouseY, cx, contentY + 34, contentW, 58)) { neonGlow = !neonGlow; return true; }
            if (inside(mouseX, mouseY, cx, contentY + 104, contentW, 58)) { compactPanel = !compactPanel; return true; }
            if (inside(mouseX, mouseY, cx, contentY + 174, contentW, 58)) { hints = !hints; return true; }
        }
        int closeX = x + w - 30 - 104, closeY = y + h - 48;
        if (inside(mouseX, mouseY, closeX, closeY, 104, 30)) {
            this.close();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
