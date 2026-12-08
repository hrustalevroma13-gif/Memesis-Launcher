package ru.memesis.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MemesisClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("Memesis Client");
    private KeyBinding openMenuKey;
    private boolean rightShiftWasDown;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.memesis_client.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.memesis_client"
        ));

        LOGGER.info("Memesis Client loaded. Default menu key: Right Shift.");

        // Keep the normal Minecraft keybind, with a GLFW edge-detection fallback.
        // The fallback helps when another mod or the input layer swallows the keybind event.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;

            boolean rightShiftDown = GLFW.glfwGetKey(
                    client.getWindow().getHandle(),
                    GLFW.GLFW_KEY_RIGHT_SHIFT
            ) == GLFW.GLFW_PRESS;
            boolean rawPressed = rightShiftDown && !rightShiftWasDown;
            rightShiftWasDown = rightShiftDown;

            boolean pressed = openMenuKey.wasPressed() || rawPressed;
            if (pressed && client.player != null && client.currentScreen == null) {
                LOGGER.info("Opening Memesis Client menu.");
                client.setScreen(new MemesisMenuScreen());
            }
        });
    }
}
