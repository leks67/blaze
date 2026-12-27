package dev.blaze.core;

import java.util.List;

public record Mod(String id, int category, String[] name, String[] info, boolean color, List<Setting> settings) {
    public record Setting(String key, String[] name, float min, float max, float def) {}

    private static String[] s(String ru, String en, String zh) { return new String[]{ru, en, zh}; }
    private static Setting set(String key, String ru, String en, String zh, float min, float max, float def) {
        return new Setting(key, s(ru, en, zh), min, max, def);
    }
    private static final Setting X = set("x", "Позиция по горизонтали, %", "Horizontal position, %", "水平位置 %", 0, 100, 2);
    private static Setting y(float def) { return set("y", "Позиция по вертикали, %", "Vertical position, %", "垂直位置 %", 0, 100, def); }
    private static final Setting BG = set("bg", "Прозрачность фона", "Background opacity", "背景不透明度", 0, 255, 170);

    public static final List<Mod> ALL = List.of(
        new Mod("crosshair", 0, s("Настраиваемый прицел", "Custom Crosshair", "自定义准星"),
            s("Меняет внешний вид прицела", "Changes the crosshair look", "更改准星外观"), true, List.of(
            set("size", "Размер", "Size", "大小", 1, 20, 5), set("thick", "Толщина", "Thickness", "粗细", 1, 6, 1),
            set("gap", "Расстояние между линиями", "Gap", "间距", 0, 10, 2), set("outline", "Контур (0/1)", "Outline (0/1)", "描边 (0/1)", 0, 1, 1))),
        new Mod("panel", 1, s("Верхняя панель", "Top Bar", "顶部栏"),
            s("Пинг, ник и кадры в секунду", "Ping, name and frame rate", "延迟、名称和帧率"), true, List.of(
            set("x", "Позиция по горизонтали, %", "Horizontal position, %", "水平位置 %", 0, 100, 50), y(1), BG)),
        new Mod("coords", 1, s("Координаты", "Coordinates", "坐标"),
            s("Показывает ваше положение", "Shows your position", "显示你的位置"), true, List.of(X, y(30), BG)),
        new Mod("clock", 1, s("Часы", "Clock", "时钟"),
            s("Показывает реальное время", "Shows real time", "显示现实时间"), true, List.of(X, y(40), BG)),
        new Mod("armor", 1, s("Броня", "Armor", "盔甲"),
            s("Прочность надетой брони", "Durability of worn armor", "所穿盔甲耐久"), true, List.of(X, y(65), BG)),
        new Mod("totem", 1, s("Тотемы", "Totems", "图腾"),
            s("Сколько тотемов в инвентаре", "Totems in your inventory", "背包中的图腾数量"), true, List.of(X, y(75), BG)),
        new Mod("effects", 1, s("Эффекты", "Effects", "状态效果"),
            s("Активные эффекты и их время", "Active effects and time left", "当前效果和剩余时间"), true, List.of(X, y(20), BG)),
        new Mod("cps", 1, s("Клики в секунду", "Clicks per second", "每秒点击"),
            s("Счётчик нажатий атаки", "Counts attack clicks", "统计攻击点击"), true, List.of(X, y(85), BG)),
        new Mod("zoom", 2, s("Масштабирование", "Zoom", "缩放"),
            s("Приближает, пока зажата C", "Zooms while C is held", "按住 C 放大"), false, List.of()),
        new Mod("vitals", 1, s("Здоровье и голод", "Health and hunger", "生命与饥饿"),
            s("Показывает здоровье и сытость", "Shows health and food", "显示生命值和饥饿值"), true, List.of(X, y(92), BG)),
        new Mod("target", 1, s("Информация о цели", "Target info", "目标信息"),
            s("Название того, на что вы смотрите", "Name of what you look at", "显示所看目标的名称"), true, List.of(X, y(12), BG)),
        new Mod("list", 1, s("Активные функции", "Active features", "已启用功能"),
            s("Список включённых функций", "Lists enabled features", "列出已启用的功能"), true, List.of(X, y(5), BG)),
        new Mod("nobob", 0, s("Без покачивания камеры", "No view bobbing", "关闭视角摇晃"),
            s("Камера не качается при ходьбе", "Camera stays steady while walking", "行走时镜头保持稳定"), false, List.of()),
        new Mod("keys", 1, s("Клавиши", "Keystrokes", "按键显示"),
            s("Показывает клавиши движения", "Shows movement keys", "显示移动按键"), true, List.of(X, y(55), BG)));
}
