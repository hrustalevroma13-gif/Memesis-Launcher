package ru.memesis.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MemesisClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("Memesis Client");
    public static boolean haloEnabled = true;
    public static boolean hitParticlesEnabled = true;
    public static boolean trailEnabled = true;
    public static boolean jumpParticlesEnabled = true;
    public static boolean fpsEnabled = true;
    public static boolean coordinatesEnabled = true;
    public static boolean speedEnabled = true;
    public static boolean healthEnabled = false;
    public static boolean armorEnabled = false;
    private KeyBinding openMenuKey;
    private boolean rightShiftWasDown;
    private boolean wasOnGround;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.memesis_client.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.memesis_client"
        ));
        LOGGER.info("Memesis Client 1.5 initialized. Menu key: Right Shift.");

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && hitParticlesEnabled && entity instanceof LivingEntity) {
                for (int i = 0; i < 9; i++) {
                    double ox = (world.random.nextDouble() - 0.5) * 0.8;
                    double oy = world.random.nextDouble() * 1.4;
                    double oz = (world.random.nextDouble() - 0.5) * 0.8;
                    world.addParticle(ParticleTypes.CRIT, entity.getX() + ox, entity.getY() + oy,
                            entity.getZ() + oz, ox * 0.12, 0.08 + world.random.nextDouble() * 0.08, oz * 0.12);
                }
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            boolean pressed = openMenuKey.wasPressed() || (down && !rightShiftWasDown);
            rightShiftWasDown = down;
            if (pressed && client.player != null && client.currentScreen == null) client.setScreen(new MemesisMenuScreen());

            if (client.player == null || client.world == null) return;
            boolean grounded = client.player.isOnGround();
            if (jumpParticlesEnabled && wasOnGround && !grounded) {
                for (int i = 0; i < 10; i++) {
                    double angle = Math.PI * 2.0 * i / 10.0;
                    client.world.addParticle(ParticleTypes.HAPPY_VILLAGER,
                            client.player.getX() + Math.cos(angle) * 0.42,
                            client.player.getY() + 0.08,
                            client.player.getZ() + Math.sin(angle) * 0.42,
                            0.0, 0.035, 0.0);
                }
            }
            wasOnGround = grounded;

            if (haloEnabled && client.player.age % 3 == 0) {
                double phase = client.player.age * 0.075;
                for (int i = 0; i < 18; i++) {
                    double angle = phase + Math.PI * 2.0 * i / 18.0;
                    double px = client.player.getX() + MathHelper.cos((float) angle) * 0.48;
                    double pz = client.player.getZ() + MathHelper.sin((float) angle) * 0.48;
                    double py = client.player.getY() + client.player.getHeight() + 0.16;
                    client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, px, py, pz, 0.0, 0.012, 0.0);
                }
            }
            if (trailEnabled && client.player.age % 2 == 0
                    && client.player.getVelocity().horizontalLengthSquared() > 0.008) {
                client.world.addParticle(ParticleTypes.END_ROD,
                        client.player.getX(), client.player.getY() + 0.12, client.player.getZ(),
                        0.0, 0.015, 0.0);
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            int x = 12, y = 12;
            if (fpsEnabled) {
                y = drawHudLine(drawContext, "FPS  " + client.getCurrentFps(), x, y);
            }
            if (coordinatesEnabled) {
                y = drawHudLine(drawContext, String.format("XYZ  %d  %d  %d",
                        MathHelper.floor(client.player.getX()), MathHelper.floor(client.player.getY()),
                        MathHelper.floor(client.player.getZ())), x, y);
            }
            if (speedEnabled) {
                double speed = client.player.getVelocity().horizontalLength() * 20.0;
                y = drawHudLine(drawContext, String.format("SPEED  %.2f m/s", speed), x, y);
            }
            if (healthEnabled) {
                y = drawHudLine(drawContext, String.format("HP  %.1f", client.player.getHealth()), x, y);
            }
            if (armorEnabled) {
                drawHudLine(drawContext, "ARMOR  " + client.player.getArmor(), x, y);
            }
        });
    }

    private int drawHudLine(net.minecraft.client.gui.DrawContext context, String value, int x, int y) {
        MinecraftClient client = MinecraftClient.getInstance();
        int width = client.textRenderer.getWidth(value) + 22;
        context.fill(x, y, x + width, y + 26, 0xB80A100C);
        context.fill(x, y, x + 3, y + 26, 0xFF61F58A);
        context.drawTextWithShadow(client.textRenderer, Text.literal(value), x + 10, y + 9, 0xFF61F58A);
        return y + 31;
    }
}
