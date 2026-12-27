package dev.blaze.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class Draw {
    public static final int ACCENT = 0xFFFF4D2E, PANEL = 0xE6121214, CARD = 0xFF1E1E22, HOVER = 0xFF2A2A30, WHITE = 0xFFFFFFFF, GRAY = 0xFF9A9AA2;

    public static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        c.fill(x, y + 2, x + w, y + h - 2, color);
        c.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        c.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
    public static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x, y, color);
    }
    public static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(s); }
    public static String fit(String s, int max) {
        if (width(s) <= max) return s;
        return MinecraftClient.getInstance().textRenderer.trimToWidth(s, max - width("...")) + "...";
    }
}
