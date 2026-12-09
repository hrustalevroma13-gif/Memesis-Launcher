package ru.memesis.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MemesisClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("Memesis Client");
    public static boolean haloEnabled = true;
    public static boolean hitParticlesEnabled = true;
    public static boolean fpsEnabled = true;
    private KeyBinding openMenuKey;
    private boolean rightShiftWasDown;
    private int haloTick;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.memesis_client.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.memesis_client"
        ));
        LOGGER.info("Memesis Client 1.4 initialized. Menu key: Right Shift.");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            boolean pressed = openMenuKey.wasPressed() || (down && !rightShiftWasDown);
            rightShiftWasDown = down;
            if (pressed && client.player != null && client.currentScreen == null) client.setScreen(new MemesisMenuScreen());

            if (client.player != null && client.world != null && haloEnabled && client.player.age % 3 == 0) {
                double phase = client.player.age * 0.075;
                double radius = 0.48;
                for (int i = 0; i < 18; i++) {
                    double angle = phase + Math.PI * 2.0 * i / 18.0;
                    double px = client.player.getX() + MathHelper.cos((float)angle) * radius;
                    double pz = client.player.getZ() + MathHelper.sin((float)angle) * radius;
                    double py = client.player.getY() + client.player.getHeight() + 0.16;
                    client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, px, py, pz, 0.0, 0.012, 0.0);
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!fpsEnabled || client.player == null || client.options.hudHidden) return;
            String value = "FPS  " + client.getCurrentFps();
            int width = client.textRenderer.getWidth(value) + 22;
            drawContext.fill(12, 12, 12 + width, 38, 0xB80A100C);
            drawContext.fill(12, 12, 15, 38, 0xFF61F58A);
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(value), 22, 21, 0xFF61F58A);
        });
    }
}
