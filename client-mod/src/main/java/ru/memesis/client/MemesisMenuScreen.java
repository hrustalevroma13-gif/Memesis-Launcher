package ru.memesis.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MemesisMenuScreen extends Screen {
    private static final int SHADOW = 0x70000000, BG = 0xD90A100C, SIDE = 0xD90D1711;
    private static final int CARD = 0xB8121E16, HOVER = 0xC01B3023, GREEN = 0xFF70FFA0;
    private static final int DARK_GREEN = 0xD92A7045, WHITE = 0xFFF1F8F2, MUTED = 0xFF9BB5A4, LINE = 0x882F4938;
    private int tab = 0;
    private float openProgress = 0f;

    public MemesisMenuScreen() { super(Text.literal("Memesis Client")); }
    private int pw() { return Math.min(880, this.width - 36); }
    private int ph() { return Math.min(520, this.height - 36); }
    private int left() { return (this.width - pw()) / 2; }
    private int top() { return (this.height - ph()) / 2; }
    private int side() { return 188; }
    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    private void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int dy = Math.min(row, h - 1 - row), inset = 0;
            if (dy < radius) {
                double d = radius - dy;
                inset = (int)Math.ceil(radius - Math.sqrt(radius * radius - d * d));
            }
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        openProgress = Math.min(1f, openProgress + delta * 5.5f);
        int dim = (int)(145 * openProgress) << 24;
        c.fill(0, 0, width, height, dim);
        int x = left(), y = top() + (int)((1f - openProgress) * 13f), w = pw(), h = ph(), sw = side();
        round(c, x - 7, y - 7, w + 14, h + 14, 28, SHADOW);
        round(c, x, y, w, h, 24, BG);
        round(c, x + 1, y + 1, sw + 3, h - 2, 23, SIDE);
        round(c, x + 17, y + 16, 36, 36, 16, DARK_GREEN);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("M"), x + 35, y + 28, GREEN);
        c.drawText(textRenderer, Text.literal("MEMESIS"), x + 62, y + 19, WHITE, false);
        c.drawText(textRenderer, Text.literal("CLIENT  /  1.5"), x + 62, y + 34, MUTED, false);
        round(c, x + 18, y + 63, sw - 36, 1, 1, LINE);

        String[] names = {"ГЛАВНАЯ", "ВИЗУАЛЫ", "HUD", "НАСТРОЙКИ"};
        String[] icons = {"⌂", "◈", "▤", "⚙"};
        for (int i = 0; i < names.length; i++) {
            int ty = y + 82 + i * 47;
            boolean active = tab == i, hover = inside(mouseX, mouseY, x + 12, ty - 7, sw - 24, 39);
            if (active || hover) {
                round(c, x + 12, ty - 7, sw - 24, 39, 16, active ? 0xCC193322 : HOVER);
                if (active) round(c, x + 12, ty + 2, 3, 20, 2, GREEN);
            }
            round(c, x + 25, ty + 1, 25, 25, 11, active ? DARK_GREEN : 0xAA1B2A20);
            c.drawCenteredTextWithShadow(textRenderer, Text.literal(icons[i]), x + 37, ty + 9, active ? GREEN : MUTED);
            c.drawText(textRenderer, Text.literal(names[i]), x + 60, ty + 9, active ? WHITE : MUTED, false);
        }
        round(c, x + 18, y + h - 58, sw - 36, 1, 1, LINE);
        round(c, x + 19, y + h - 43, 7, 7, 4, GREEN);
        c.drawText(textRenderer, Text.literal("1.21.1  /  FABRIC"), x + 34, y + h - 45, MUTED, false);

        int cx = x + sw + 30, right = x + w - 28, cw = right - cx;
        c.drawText(textRenderer, Text.literal(tab == 0 ? "Добро пожаловать" : tab == 1 ? "Визуальные эффекты" : tab == 2 ? "HUD и интерфейс" : "Настройки клиента"), cx, y + 25, WHITE, false);
        c.drawText(textRenderer, Text.literal("MEMESIS  /  BLACK & NEON"), cx, y + 43, MUTED, false);
        round(c, cx, y + 66, cw, 1, 1, LINE);
        if (tab == 0) drawHome(c, cx, y + 86, cw);
        if (tab == 1) drawVisuals(c, cx, y + 86, cw);
        if (tab == 2) drawHud(c, cx, y + 86, cw);
        if (tab == 3) drawSettings(c, cx, y + 86, cw);

        int closeX = right - 112, closeY = y + h - 46;
        boolean closeHover = inside(mouseX, mouseY, closeX, closeY, 112, 30);
        round(c, closeX, closeY, 112, 30, 11, closeHover ? DARK_GREEN : CARD);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("ЗАКРЫТЬ"), closeX + 56, closeY + 11, WHITE);
        super.render(c, mouseX, mouseY, delta);
    }

    private void drawHome(DrawContext c, int x, int y, int w) {
        round(c, x, y, w, 118, 17, CARD);
        round(c, x + 16, y + 17, 4, 84, 2, GREEN);
        c.drawText(textRenderer, Text.literal("ТВОЙ КЛИЕНТ. ТВОЙ СТИЛЬ."), x + 34, y + 22, GREEN, false);
        c.drawText(textRenderer, Text.literal("Добро пожаловать в Memesis"), x + 34, y + 46, WHITE, false);
        c.drawText(textRenderer, Text.literal("Косметические эффекты и удобный игровой HUD."), x + 34, y + 69, MUTED, false);
        int gap = 14, cardW = (w - gap) / 2, cy = y + 134;
        info(c, x, cy, cardW, 94, "ВИЗУАЛЫ", "Нимб и частицы попадания", GREEN);
        info(c, x + cardW + gap, cy, cardW, 94, "HUD", "FPS-счётчик и статус", WHITE);
        c.drawText(textRenderer, Text.literal("УПРАВЛЕНИЕ"), x, cy + 116, GREEN, false);
        c.drawText(textRenderer, Text.literal("Right Shift  /  открыть и закрыть меню"), x, cy + 139, WHITE, false);
        c.drawText(textRenderer, Text.literal("Каждый эффект можно включить отдельно."), x, cy + 160, MUTED, false);
    }

    private void drawVisuals(DrawContext c, int x, int y, int w) {
        c.drawText(textRenderer, Text.literal("Косметические эффекты персонажа"), x, y, MUTED, false);
        toggle(c, x, y + 28, w, "Нимб над головой", "Кольцо зелёных частиц вокруг персонажа", MemesisClient.haloEnabled);
        toggle(c, x, y + 92, w, "Частицы попадания", "Вспышка частиц при твоём ударе", MemesisClient.hitParticlesEnabled);
        toggle(c, x, y + 156, w, "След движения", "Светящийся след при ходьбе и беге", MemesisClient.trailEnabled);
        toggle(c, x, y + 220, w, "Частицы прыжка", "Кольцо частиц при отрыве от земли", MemesisClient.jumpParticlesEnabled);
    }

    private void drawHud(DrawContext c, int x, int y, int w) {
        c.drawText(textRenderer, Text.literal("Выбери показатели, которые будут на экране."), x, y, MUTED, false);
        toggle(c, x, y + 20, w, "FPS-счётчик", "Текущая частота кадров", MemesisClient.fpsEnabled);
        toggle(c, x, y + 76, w, "Координаты", "Позиция игрока X / Y / Z", MemesisClient.coordinatesEnabled);
        toggle(c, x, y + 132, w, "Скорость", "Скорость перемещения в м/с", MemesisClient.speedEnabled);
        toggle(c, x, y + 188, w, "Здоровье", "Текущие очки здоровья", MemesisClient.healthEnabled);
        toggle(c, x, y + 244, w, "Броня", "Уровень защиты персонажа", MemesisClient.armorEnabled);
        toggle(c, x, y + 300, w, "Направление", "Сторона света по повороту игрока", MemesisClient.directionEnabled);
        toggle(c, x, y + 356, w, "Пинг", "Задержка соединения с сервером", MemesisClient.pingEnabled);
    }

    private void drawSettings(DrawContext c, int x, int y, int w) {
        info(c, x, y, w, 84, "ГОРЯЧАЯ КЛАВИША", "Right Shift  /  открыть панель", GREEN);
        info(c, x, y + 98, w, 84, "ВЕРСИЯ ИГРЫ", "Minecraft 1.21.1  /  Fabric", WHITE);
        info(c, x, y + 196, w, 84, "ТЕМА", "Memesis Black / Neon Green", GREEN);
    }

    private void info(DrawContext c, int x, int y, int w, int h, String title, String subtitle, int accent) {
        round(c, x, y, w, h, 15, CARD);
        round(c, x + 14, y + 17, 4, h - 34, 2, accent);
        c.drawText(textRenderer, Text.literal(title), x + 29, y + 20, accent, false);
        c.drawText(textRenderer, Text.literal(subtitle), x + 29, y + 47, WHITE, false);
    }

    private void toggle(DrawContext c, int x, int y, int w, String title, String subtitle, boolean enabled) {
        round(c, x, y, w, 58, 18, CARD);
        c.drawText(textRenderer, Text.literal(title), x + 16, y + 11, WHITE, false);
        c.drawText(textRenderer, Text.literal(subtitle), x + 16, y + 31, MUTED, false);
        int sx = x + w - 58, sy = y + 18;
        round(c, sx, sy, 42, 21, 11, enabled ? DARK_GREEN : 0xAA354139);
        round(c, enabled ? sx + 23 : sx + 3, sy + 3, 15, 15, 8, enabled ? GREEN : 0xFFB8CDBE);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int x = left(), y = top(), w = pw(), sw = side();
        for (int i = 0; i < 4; i++) {
            int ty = y + 82 + i * 47;
            if (inside(mx, my, x + 12, ty - 7, sw - 24, 39)) { tab = i; return true; }
        }
        int cx = x + sw + 30, cw = x + w - 28 - cx;
        if (tab == 1) {
            if (inside(mx, my, cx, y + 114, cw, 58)) { MemesisClient.haloEnabled = !MemesisClient.haloEnabled; return true; }
            if (inside(mx, my, cx, y + 178, cw, 58)) { MemesisClient.hitParticlesEnabled = !MemesisClient.hitParticlesEnabled; return true; }
            if (inside(mx, my, cx, y + 242, cw, 58)) { MemesisClient.trailEnabled = !MemesisClient.trailEnabled; return true; }
            if (inside(mx, my, cx, y + 306, cw, 58)) { MemesisClient.jumpParticlesEnabled = !MemesisClient.jumpParticlesEnabled; return true; }
        }
        if (tab == 2) {
            if (inside(mx, my, cx, y + 106, cw, 58)) { MemesisClient.fpsEnabled = !MemesisClient.fpsEnabled; return true; }
            if (inside(mx, my, cx, y + 162, cw, 58)) { MemesisClient.coordinatesEnabled = !MemesisClient.coordinatesEnabled; return true; }
            if (inside(mx, my, cx, y + 218, cw, 58)) { MemesisClient.speedEnabled = !MemesisClient.speedEnabled; return true; }
            if (inside(mx, my, cx, y + 274, cw, 58)) { MemesisClient.healthEnabled = !MemesisClient.healthEnabled; return true; }
            if (inside(mx, my, cx, y + 330, cw, 58)) { MemesisClient.armorEnabled = !MemesisClient.armorEnabled; return true; }
            if (inside(mx, my, cx, y + 386, cw, 58)) { MemesisClient.directionEnabled = !MemesisClient.directionEnabled; return true; }
            if (inside(mx, my, cx, y + 442, cw, 58)) { MemesisClient.pingEnabled = !MemesisClient.pingEnabled; return true; }
        }
        int closeX = x + w - 28 - 112, closeY = y + ph() - 46;
        if (inside(mx, my, closeX, closeY, 112, 30)) { close(); return true; }
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean shouldPause() { return false; }
}
