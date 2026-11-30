package dev.pebble;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PebbleClient implements ClientModInitializer {
    public static final String MOD_ID = "pebbleclient";

    private static KeyBinding toggleKey;
    private static KeyBinding colorKey;
    private static KeyBinding styleKey;
    private static KeyBinding countKey;

    @Override
    public void onInitializeClient() {
        PebbleConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        toggleKey = register("key.pebbleclient.toggle_orbs", GLFW.GLFW_KEY_O, category);
        colorKey = register("key.pebbleclient.cycle_color", GLFW.GLFW_KEY_P, category);
        styleKey = register("key.pebbleclient.cycle_style", GLFW.GLFW_KEY_I, category);
        countKey = register("key.pebbleclient.cycle_count", GLFW.GLFW_KEY_U, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PebbleConfig cfg = PebbleConfig.get();

            while (toggleKey.wasPressed()) {
                cfg.orbsEnabled = !cfg.orbsEnabled;
                PebbleConfig.save();
                say(client, "Orbs: " + (cfg.orbsEnabled ? "ON" : "OFF"));
            }
            while (colorKey.wasPressed()) {
                cfg.colorIndex = (cfg.colorIndex + 1) % PebbleConfig.COLORS.length;
                PebbleConfig.save();
                say(client, "Orb color: " + PebbleConfig.COLOR_NAMES[cfg.colorIndex]);
            }
            while (styleKey.wasPressed()) {
                cfg.styleIndex = (cfg.styleIndex + 1) % PebbleConfig.STYLE_NAMES.length;
                PebbleConfig.save();
                say(client, "Orb style: " + PebbleConfig.STYLE_NAMES[cfg.styleIndex]);
            }
            while (countKey.wasPressed()) {
                cfg.orbCount = cfg.orbCount % 8 + 1;
                PebbleConfig.save();
                say(client, "Orb count: " + cfg.orbCount);
            }

            OrbSpawner.tick(client);
        });
    }

    private static KeyBinding register(String translationKey, int key, KeyBinding.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(translationKey, InputUtil.Type.KEYSYM, key, category));
    }

    private static void say(MinecraftClient client, String msg) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(msg), true); // action bar
        }
    }
}
