package dev.blaze.ui;

import dev.blaze.core.Config;
import dev.blaze.hud.Hud;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Action action) {}
    public interface Action { void run(int button); }

    private final List<Hit> hits = new ArrayList<>();
    private final long opened = System.currentTimeMillis();
    protected int px, py, pw, ph;

    protected BaseScreen() { super(Text.literal("BLAZE")); }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x88000000);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        pw = Math.min(width - 16, 460);
        ph = Math.min(height - 40, 250);
        px = (width - pw) / 2;
        py = (height - ph) / 2 + 10;
        float t = Config.data.animations ? Math.min(1f, (System.currentTimeMillis() - opened) / 220f) : 1f;
        int slide = Math.round((1 - t) * (1 - t) * (1 - t) * 40);
        hits.clear();
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(0, slide);
        Draw.round(c, px, py, pw, ph, Draw.PANEL);
        c.fill(px + 2, py, px + pw - 2, py + 1, Draw.ACCENT);
        content(c, mx, my);
        super.render(c, mx, my, delta);
        c.getMatrices().popMatrix();
        Hud.panel(c);
    }

    protected abstract void content(DrawContext c, int mx, int my);

    protected void button(DrawContext c, int x, int y, int w, int h, String label, boolean active, int mx, int my, Action action) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + h;
        Draw.round(c, x, y, w, h, active ? Draw.ACCENT : hover ? Draw.HOVER : Draw.CARD);
        Draw.text(c, Draw.fit(label, w - 8), x + 4, y + (h - 8) / 2, Draw.WHITE);
        hit(x, y, w, h, action);
    }
    protected void hit(int x, int y, int w, int h, Action action) { hits.add(new Hit(x, y, w, h, action)); }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Hit h : List.copyOf(hits)) {
            if (click.x() >= h.x && click.x() < h.x + h.w && click.y() >= h.y && click.y() < h.y + h.h) {
                h.action.run(click.button());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
