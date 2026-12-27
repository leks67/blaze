package dev.blaze.menu;

import dev.blaze.core.*;
import dev.blaze.ui.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends BaseScreen {
    private int category = 1;
    private Mod selected;
    private String query = "";
    private int scroll;

    @Override
    protected void init() {
        int w = Math.min(width - 16, 460), x = (width - w) / 2;
        int y = (height - Math.min(height - 40, 250)) / 2 + 10;
        if (selected == null) {
            var search = new TextFieldWidget(textRenderer, x + 90, y + 7, w - 200, 14, Text.empty());
            search.setPlaceholder(Text.literal(L.t("Поиск функций", "Search features", "搜索功能")));
            search.setText(query);
            search.setChangedListener(s -> { query = s; scroll = 0; });
            addDrawableChild(search);
        } else if (selected.color()) {
            var hex = new TextFieldWidget(textRenderer, x + w - 90, y + 34, 80, 14, Text.literal("HEX"));
            hex.setMaxLength(9);
            hex.setText(String.format("#%08X", Config.color(selected.id())));
            hex.setChangedListener(s -> {
                if (!s.matches("#[0-9A-Fa-f]{8}")) return;
                Config.data.colors.put(selected.id(), (int) Long.parseLong(s.substring(1), 16));
                Config.save();
            });
            addDrawableChild(hex);
        }
    }

    private void open(Mod m) { selected = m; clearAndInit(); }

    @Override
    protected void content(DrawContext c, int mx, int my) {
        Draw.text(c, "BLAZE Client", px + 10, py + 10, Draw.ACCENT);
        String[] langs = {"Русский", "English", "中文"};
        button(c, px + pw - 62, py + 6, 54, 16, langs[Config.data.lang], false, mx, my, b -> {
            Config.data.lang = (Config.data.lang + 1) % 3;
            Config.save();
            clearAndInit();
        });
        Draw.text(c, "v0.4.0", px + pw - 100, py + 10, Draw.GRAY);
        if (selected != null) { settings(c, mx, my); return; }

        String[] cats = {
            L.t("Визуальные", "Visuals", "视觉"), L.t("Интерфейс", "HUD", "界面"),
            L.t("Инструменты", "Utilities", "工具"), L.t("Косметика", "Cosmetics", "装饰")};
        for (int i = 0; i < 4; i++) {
            int id = i;
            button(c, px + 8, py + 30 + i * 22, 78, 18, cats[i], category == i, mx, my, b -> { category = id; scroll = 0; });
        }
        button(c, px + 8, py + ph - 24, 78, 18, L.t("Анимации", "Animations", "动画"), Config.data.animations, mx, my, b -> {
            Config.data.animations = !Config.data.animations;
            Config.save();
        });

        button(c, px + 8, py + ph - 46, 78, 18, L.t("Редактор", "HUD editor", "布局编辑"), false, mx, my,
            b -> client.setScreen(new dev.blaze.hud.EditorScreen()));
        int y = py + 30, w = pw - 102, index = 0;
        for (Mod m : Mod.ALL) {
            String name = L.t(m.name()[0], m.name()[1], m.name()[2]);
            boolean match = query.isBlank() ? m.category() == category : name.toLowerCase(L.locale()).contains(query.toLowerCase(L.locale()));
            if (!match || index++ < scroll || y + 34 > py + ph - 4) continue;
            button(c, px + 94, y, w, 34, "", false, mx, my, b -> {
                if (b == GLFW.GLFW_MOUSE_BUTTON_RIGHT) open(m);
                else if (b == GLFW.GLFW_MOUSE_BUTTON_LEFT) Config.toggle(m.id());
            });
            Draw.text(c, name, px + 102, y + 7, Draw.WHITE);
            Draw.text(c, Draw.fit(L.t(m.info()[0], m.info()[1], m.info()[2]), w - 52), px + 102, y + 20, Draw.GRAY);
            boolean on = Config.on(m.id());
            Draw.round(c, px + pw - 40, y + 11, 24, 12, on ? Draw.ACCENT : 0xFF44444C);
            Draw.round(c, px + pw - (on ? 26 : 38), y + 13, 8, 8, Draw.WHITE);
            y += 38;
        }
        if (y == py + 30) Draw.text(c, L.t("Здесь пока нет готовых функций", "No finished features here yet", "这里暂无已完成的功能"), px + 102, y + 8, Draw.GRAY);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = Math.clamp(scroll - (int) Math.signum(vertical), 0, Mod.ALL.size() - 1);
        if (!query.isBlank()) return true;
        long count = Mod.ALL.stream().filter(m -> m.category() == category).count();
        scroll = (int) Math.min(scroll, Math.max(0, count - 1));
        return true;
    }

    private void settings(DrawContext c, int mx, int my) {
        Mod m = selected;
        button(c, px + 8, py + 30, 70, 18, L.t("Назад", "Back", "返回"), false, mx, my, b -> open(null));
        Draw.text(c, L.t(m.name()[0], m.name()[1], m.name()[2]), px + 86, py + 35, Draw.WHITE);
        int y = py + 56;
        for (var s : m.settings()) {
            slider(c, y, L.t(s.name()[0], s.name()[1], s.name()[2]), Config.get(m.id(), s.key()), s.min(), s.max(), mx, my,
                v -> Config.data.values.put(m.id() + "." + s.key(), (float) Math.round(v)));
            y += 18;
        }
        if (m.color()) {
            int argb = Config.color(m.id());
            float[] hsb = java.awt.Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null);
            float[] v = {hsb[0] * 360, hsb[1] * 100, hsb[2] * 100, argb >>> 24};
            String[] names = {L.t("Оттенок", "Hue", "色相"), L.t("Насыщенность", "Saturation", "饱和度"),
                L.t("Яркость", "Brightness", "亮度"), L.t("Непрозрачность", "Opacity", "不透明度")};
            float[] max = {359, 100, 100, 255};
            for (int i = 0; i < 4; i++) {
                int k = i;
                slider(c, y, names[i], v[i], 0, max[i], mx, my, n -> {
                    v[k] = n;
                    int rgb = java.awt.Color.HSBtoRGB(v[0] / 360, v[1] / 100, v[2] / 100);
                    Config.data.colors.put(m.id(), Math.round(v[3]) << 24 | (rgb & 0xFFFFFF));
                    clearAndInit();
                });
                y += 18;
            }
            Draw.round(c, px + pw - 110, py + 34, 14, 14, argb);
        }
        button(c, px + pw - 108, py + ph - 24, 100, 18, L.t("Сбросить", "Reset", "重置"), false, mx, my, b -> {
            Config.reset(m.id());
            clearAndInit();
        });
    }

    private interface Change { void set(float value); }

    private void slider(DrawContext c, int y, String label, float value, float min, float max, int mx, int my, Change change) {
        int x = px + 170, w = pw - 220;
        Draw.text(c, Draw.fit(label, 156), px + 10, y + 3, Draw.GRAY);
        Draw.round(c, x, y + 4, w, 5, Draw.CARD);
        int fill = Math.round((value - min) / (max - min) * w);
        c.fill(x, y + 4, x + fill, y + 9, Draw.ACCENT);
        Draw.round(c, x + fill - 3, y + 1, 6, 11, Draw.WHITE);
        Draw.text(c, String.valueOf(Math.round(value)), x + w + 10, y + 3, Draw.WHITE);
        hit(x - 3, y, w + 6, 13, b -> {
            change.set(min + Math.clamp((float) (client.mouse.getScaledX(client.getWindow()) - x) / w, 0f, 1f) * (max - min));
            Config.save();
        });
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }
}
