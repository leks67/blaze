package dev.blaze.hud;

import dev.blaze.core.*;
import dev.blaze.ui.Draw;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class Hud {
    public static final java.util.Map<String, int[]> BOUNDS = new java.util.HashMap<>();
    private static final java.util.ArrayDeque<Long> clicks = new java.util.ArrayDeque<>();
    public static void click() { clicks.add(System.currentTimeMillis()); }

    public static void register() {
        HudElementRegistry.addLast(Identifier.of("blaze", "hud"), (c, tick) -> { if (!(MinecraftClient.getInstance().currentScreen instanceof EditorScreen)) render(c); });
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (c, tick) -> {
            if (Config.on("crosshair")) crosshair(c); else vanilla.render(c, tick);
        });
    }

    public static void render(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof dev.blaze.ui.BaseScreen) return;
        BOUNDS.clear();
        panel(c);
        var p = mc.player;
        if (Config.on("armor")) {
            var out = new StringBuilder(L.t("Броня", "Armor", "盔甲"));
            for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var item = p.getEquippedStack(slot);
                if (!item.isEmpty() && item.getMaxDamage() > 0)
                    out.append('\n').append(item.getName().getString()).append(": ").append(item.getMaxDamage() - item.getDamage());
            }
            box(c, "armor", out.toString());
        }
        if (Config.on("totem")) {
            int n = 0;
            for (int i = 0; i < p.getInventory().size(); i++)
                if (p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) n += p.getInventory().getStack(i).getCount();
            box(c, "totem", L.t("Тотемы: ", "Totems: ", "图腾：") + n);
        }
        if (Config.on("effects")) {
            var out = new StringBuilder(L.t("Эффекты", "Effects", "状态效果"));
            for (var e : p.getStatusEffects())
                out.append('\n').append(e.getEffectType().value().getName().getString()).append(' ')
                    .append(e.isInfinite() ? "∞" : e.getDuration() / 20 + L.t(" с", " s", " 秒"));
            box(c, "effects", out.toString());
        }
        if (Config.on("vitals"))
            box(c, "vitals", L.t("Здоровье: ", "Health: ", "生命：") + (int) Math.ceil(p.getHealth())
                + "\n" + L.t("Голод: ", "Hunger: ", "饥饿：") + p.getHungerManager().getFoodLevel());
        if (Config.on("target") && mc.world != null) {
            if (mc.crosshairTarget instanceof EntityHitResult e)
                box(c, "target", e.getEntity().getName().getString());
            else if (mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK)
                box(c, "target", mc.world.getBlockState(b.getBlockPos()).getBlock().getName().getString());
        }
        if (Config.on("list")) {
            var out = new StringBuilder("BLAZE");
            for (Mod m : Mod.ALL)
                if (Config.on(m.id())) out.append('\n').append(L.t(m.name()[0], m.name()[1], m.name()[2]));
            box(c, "list", out.toString());
        }
        if (Config.on("cps")) {
            clicks.removeIf(t -> t < System.currentTimeMillis() - 1000);
            box(c, "cps", "CPS: " + clicks.size());
        }
        if (Config.on("coords")) box(c, "coords", String.format("X %d  Y %d  Z %d",
            mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()));
        if (Config.on("clock")) box(c, "clock", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Config.on("keys")) {
            var o = mc.options;
            box(c, "keys", (o.forwardKey.isPressed() ? "[W] " : " W  ") + (o.leftKey.isPressed() ? "[A] " : " A  ")
                + (o.backKey.isPressed() ? "[S] " : " S  ") + (o.rightKey.isPressed() ? "[D]" : " D "));
        }
    }

    public static void panel(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        if (!Config.on("panel") || mc.player == null) return;
        var net = mc.getNetworkHandler();
        var entry = net == null ? null : net.getPlayerListEntry(mc.player.getUuid());
        String ping = entry == null ? "-" : String.valueOf(entry.getLatency());
        box(c, "panel", ping + L.t(" мс", " ms", " 毫秒") + "  |  BLAZE  |  " + mc.getSession().getUsername()
            + "  |  " + mc.getCurrentFps() + L.t(" к/с", " FPS", " 帧"));
    }

    private static void box(DrawContext c, String id, String text) {
        String[] lines = text.split("\n");
        int w = 0;
        for (String line : lines) w = Math.max(w, Draw.width(line));
        w += 12;
        int h = 6 + lines.length * 10;
        int x = Math.round((c.getScaledWindowWidth() - w) * Config.get(id, "x") / 100);
        int y = Math.round((c.getScaledWindowHeight() - h) * Config.get(id, "y") / 100);
        BOUNDS.put(id, new int[]{x, y, w, h});
        Draw.round(c, x, y, w, h, (int) Config.get(id, "bg") << 24 | 0x101012);
        for (int i = 0; i < lines.length; i++) Draw.text(c, lines[i], x + 6, y + 4 + i * 10, Config.color(id));
    }

    private static void crosshair(DrawContext c) {
        int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2;
        int s = (int) Config.get("crosshair", "size"), t = (int) Config.get("crosshair", "thick"), g = (int) Config.get("crosshair", "gap");
        int a = -t / 2;
        int[][] lines = {
            {x - g - s, y + a, x - g, y + a + t}, {x + g + 1, y + a, x + g + 1 + s, y + a + t},
            {x + a, y - g - s, x + a + t, y - g}, {x + a, y + g + 1, x + a + t, y + g + 1 + s}};
        if (Config.get("crosshair", "outline") > 0)
            for (int[] r : lines) c.fill(r[0] - 1, r[1] - 1, r[2] + 1, r[3] + 1, 0xFF000000);
        for (int[] r : lines) c.fill(r[0], r[1], r[2], r[3], Config.color("crosshair"));
    }
}
