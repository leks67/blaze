package dev.blaze.hud;

import dev.blaze.core.*;
import dev.blaze.ui.Draw;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EditorScreen extends Screen {
    private String dragged;
    private double offX, offY;

    public EditorScreen() { super(Text.literal("BLAZE HUD")); }
    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { c.fill(0, 0, width, height, 0x66000000); }

    @Override
    public void render(DrawContext c, int mx, int my, float d) {
        Hud.render(c);
        String hint = L.t("Перетаскивайте элементы мышью. Esc: сохранить", "Drag elements with the mouse. Esc: save", "用鼠标拖动元素。Esc：保存");
        Draw.text(c, hint, (width - Draw.width(hint)) / 2, height / 2 - 20, Draw.ACCENT);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (var e : Hud.BOUNDS.entrySet()) {
            int[] r = e.getValue();
            if (click.x() >= r[0] && click.x() < r[0] + r[2] && click.y() >= r[1] && click.y() < r[1] + r[3]) {
                dragged = e.getKey();
                offX = click.x() - r[0];
                offY = click.y() - r[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        int[] r = dragged == null ? null : Hud.BOUNDS.get(dragged);
        if (r == null) return false;
        Config.data.values.put(dragged + ".x", (float) Math.clamp((click.x() - offX) * 100 / Math.max(1, width - r[2]), 0, 100));
        Config.data.values.put(dragged + ".y", (float) Math.clamp((click.y() - offY) * 100 / Math.max(1, height - r[3]), 0, 100));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        Config.save();
        return true;
    }

    @Override
    public void close() { Config.save(); super.close(); }
}
