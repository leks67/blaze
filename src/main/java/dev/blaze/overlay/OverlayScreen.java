package dev.blaze.overlay;

import dev.blaze.core.Config;
import dev.blaze.core.L;
import dev.blaze.core.Music;
import dev.blaze.ui.*;
import net.minecraft.client.gui.DrawContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public class OverlayScreen extends BaseScreen {
    private int page;

    @Override
    protected void content(DrawContext c, int mx, int my) {
        String[] pages = {L.t("Главная", "Home", "主页"), L.t("Друзья", "Friends", "好友"), L.t("Браузер", "Browser", "浏览器"),
            L.t("Точки", "Waypoints", "路径点"), L.t("Обои", "Wallpapers", "壁纸"), L.t("Музыка", "Music", "音乐")};
        int[][] walls = {{0xFF121214, 0xFF121214}, {0xFF2A0D08, 0xFF121214}, {0xFF0B1230, 0xFF05060C}, {0xFF0D2415, 0xFF0A0F0C}};
        int[] wall = walls[Math.floorMod(Config.data.wallpaper, walls.length)];
        c.fillGradient(px + 2, py + 2, px + pw - 2, py + ph - 2, wall[0], wall[1]);
        Draw.text(c, "BLAZE Overlay", px + 10, py + 8, Draw.ACCENT);
        int tab = (pw - 20) / 6;
        for (int i = 0; i < 6; i++) {
            int id = i;
            button(c, px + 10 + i * tab, py + 22, tab - 4, 16, pages[i], page == i, mx, my, b -> { page = id; if (id == 5) Music.scan(); });
        }
        int x = px + 10, y = py + 46, w = (pw - 30) / 2;
        if (page == 0) {
            var now = LocalDateTime.now();
            card(c, x, y, w, L.t("Профиль", "Profile", "个人资料"), client.getSession().getUsername(),
                L.t("BLAZE ID: сервер не подключён", "BLAZE ID: no server yet", "BLAZE ID：服务器未连接"));
            card(c, x + w + 10, y, w, now.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                now.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(L.locale())),
                now.format(DateTimeFormatter.ofPattern("EEEE", L.locale())));
            var server = client.getCurrentServerEntry();
            card(c, x, y + 66, pw - 20, L.t("Сейчас в игре", "Now playing", "正在游戏"), "Minecraft 1.21.11",
                server != null ? server.address : L.t("Одиночная игра", "Singleplayer", "单人游戏"));
        } else if (page == 1) {
            card(c, x, y, pw - 20, L.t("Друзья", "Friends", "好友"), L.t("Отключено", "Disconnected", "未连接"),
                L.t("Нужен сервер BLAZE, он ещё не создан", "The BLAZE server is not built yet", "BLAZE 服务器尚未搭建"));
        } else if (page == 2) {
            card(c, x, y, pw - 20, L.t("Браузер", "Browser", "浏览器"), L.t("Ещё не готов", "Not ready yet", "尚未完成"),
                L.t("Требуется встроенный движок CEF", "Needs an embedded CEF engine", "需要内嵌 CEF 引擎"));
        } else if (page == 3 && client.world != null && client.player != null) {
            String dim = client.world.getRegistryKey().getValue().toString();
            button(c, x, y, 150, 18, L.t("+ Точка здесь", "+ Add here", "+ 在此添加"), false, mx, my, b -> {
                var p = new Config.Point();
                p.dim = dim;
                p.x = client.player.getBlockX();
                p.y = client.player.getBlockY();
                p.z = client.player.getBlockZ();
                Config.data.points.add(0, p);
                Config.save();
            });
            int row = y + 24;
            for (var p : java.util.List.copyOf(Config.data.points)) {
                if (!p.dim.equals(dim) || row + 18 > py + ph) continue;
                long far = Math.round(Math.sqrt(client.player.squaredDistanceTo(p.x, p.y, p.z)));
                Draw.text(c, "X " + p.x + "  Y " + p.y + "  Z " + p.z + "  -  " + far + L.t(" м", " m", " 米"), x, row + 5, Draw.WHITE);
                button(c, px + pw - 80, row, 70, 16, L.t("Удалить", "Delete", "删除"), false, mx, my, b -> {
                    Config.data.points.remove(p);
                    Config.save();
                });
                row += 20;
            }
        } else if (page == 5) {
            music(c, x, y, mx, my);
        } else if (page == 4) {
            String[] names = {L.t("Графит", "Graphite", "石墨"), L.t("Пламя", "Flame", "火焰"),
                L.t("Космос", "Space", "太空"), L.t("Природа", "Nature", "自然")};
            for (int i = 0; i < 4; i++) {
                int id = i;
                button(c, x, y + i * 24, 150, 20, names[i], Config.data.wallpaper == i, mx, my, b -> {
                    Config.data.wallpaper = id;
                    Config.save();
                });
            }
        }
    }

    private void music(DrawContext c, int x, int y, int mx, int my) {
        int w = pw - 20;
        if (Music.tracks.isEmpty()) {
            Draw.text(c, L.t("Положите .wav файлы в config/blaze-music", "Put .wav files into config/blaze-music", "将 .wav 文件放入 config/blaze-music"), x, y + 4, Draw.GRAY);
            button(c, x, y + 20, 110, 18, L.t("Обновить", "Refresh", "刷新"), false, mx, my, b -> Music.scan());
            return;
        }
        String name = Music.tracks.get(Music.index).getFileName().toString();
        Draw.text(c, Draw.fit(name, w), x, y + 4, Draw.WHITE);
        if (Music.failed) Draw.text(c, L.t("Не удалось открыть файл", "Cannot open this file", "无法打开文件"), x, y + 16, Draw.ACCENT);
        Draw.round(c, x, y + 28, w, 6, Draw.CARD);
        c.fill(x, y + 28, x + (int) (w * Music.progress()), y + 34, Draw.ACCENT);
        hit(x, y + 26, w, 10, b -> Music.seek((float) (client.mouse.getScaledX(client.getWindow()) - x) / w));
        int bw = w / 3;
        button(c, x, y + 42, bw - 4, 18, L.t("Назад", "Previous", "上一首"), false, mx, my, b -> Music.play(Music.index - 1));
        button(c, x + bw, y + 42, bw - 4, 18, Music.playing ? L.t("Пауза", "Pause", "暂停") : L.t("Играть", "Play", "播放"), Music.playing, mx, my, b -> Music.toggle());
        button(c, x + bw * 2, y + 42, bw - 4, 18, L.t("Дальше", "Next", "下一首"), false, mx, my, b -> Music.next());
        button(c, x, y + 64, bw - 4, 18, L.t("Повтор", "Repeat", "循环"), Music.repeat, mx, my, b -> Music.repeat = !Music.repeat);
        button(c, x + bw, y + 64, bw - 4, 18, L.t("Вперемешку", "Shuffle", "随机"), Music.shuffle, mx, my, b -> Music.shuffle = !Music.shuffle);
        button(c, x + bw * 2, y + 64, bw - 4, 18, L.t("Обновить", "Refresh", "刷新"), false, mx, my, b -> Music.scan());
        button(c, x, y + 86, 24, 18, "-", false, mx, my, b -> Music.setVolume(Music.volume - 10));
        Draw.text(c, L.t("Громкость ", "Volume ", "音量 ") + Music.volume + "%", x + 32, y + 91, Draw.WHITE);
        button(c, x + 130, y + 86, 24, 18, "+", false, mx, my, b -> Music.setVolume(Music.volume + 10));
    }

    private void card(DrawContext c, int x, int y, int w, String title, String line1, String line2) {
        Draw.round(c, x, y, w, 58, Draw.CARD);
        Draw.text(c, Draw.fit(title, w - 16), x + 8, y + 8, Draw.ACCENT);
        Draw.text(c, Draw.fit(line1, w - 16), x + 8, y + 24, Draw.WHITE);
        Draw.text(c, Draw.fit(line2, w - 16), x + 8, y + 40, Draw.GRAY);
    }
}
