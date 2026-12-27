package dev.blaze;

import dev.blaze.core.Config;
import dev.blaze.hud.Hud;
import dev.blaze.menu.MenuScreen;
import dev.blaze.overlay.OverlayScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class BlazeClient implements ClientModInitializer {
    private boolean menuDown, overlayDown, attackDown;
    private Integer oldFov;

    @Override
    public void onInitializeClient() {
        Config.load();
        Hud.register();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var w = mc.getWindow();
            boolean menu = InputUtil.isKeyPressed(w, GLFW.GLFW_KEY_RIGHT_SHIFT);
            boolean overlay = InputUtil.isKeyPressed(w, GLFW.GLFW_KEY_LEFT_SHIFT) && InputUtil.isKeyPressed(w, GLFW.GLFW_KEY_TAB);
            if (mc.currentScreen == null && mc.player != null) {
                if (menu && !menuDown) mc.setScreen(new MenuScreen());
                else if (overlay && !overlayDown) mc.setScreen(new OverlayScreen());
            }
            boolean attack = mc.options.attackKey.isPressed();
            if (attack && !attackDown) Hud.click();
            attackDown = attack;
            boolean zoom = Config.on("zoom") && mc.currentScreen == null && InputUtil.isKeyPressed(w, GLFW.GLFW_KEY_C);
            if (zoom && oldFov == null) {
                oldFov = mc.options.getFov().getValue();
                mc.options.getFov().setValue(30);
            } else if (!zoom && oldFov != null) {
                mc.options.getFov().setValue(oldFov);
                oldFov = null;
            }
            dev.blaze.core.Music.tick();
            var bob = mc.options.getBobView();
            if (Config.on("nobob") && bob.getValue()) {
                bob.setValue(false);
                Config.data.bobChanged = true;
                Config.save();
            } else if (!Config.on("nobob") && Config.data.bobChanged) {
                bob.setValue(true);
                Config.data.bobChanged = false;
                Config.save();
            }
            menuDown = menu;
            overlayDown = overlay;
        });
    }
}
