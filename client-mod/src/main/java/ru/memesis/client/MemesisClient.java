package ru.memesis.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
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
    public static boolean directionEnabled = true;
    public static boolean pingEnabled = true;
    public static float colorBrightness = 1.0f;
    public static boolean fpsBoostEnabled = false;
    public static KeyBinding haloToggleKey, trailToggleKey, jumpToggleKey, hitToggleKey, fpsBoostToggleKey;
    private static boolean savedEntityShadows;
    private static ParticlesMode savedParticles = ParticlesMode.ALL;
    private static boolean savedPerformanceOptions = false;

    private static KeyBinding registerModuleKey(String translationKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey, InputUtil.Type.KEYSYM, InputUtil.UNKNOWN_KEY, "category.memesis_client"));
    }

    public static void setFpsBoost(boolean enabled) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || enabled == fpsBoostEnabled) return;
        if (enabled) {
            savedParticles = client.options.getParticles().getValue();
            savedEntityShadows = client.options.getEntityShadows().getValue();
            savedPerformanceOptions = true;
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            client.options.getEntityShadows().setValue(false);
        } else if (savedPerformanceOptions) {
            client.options.getParticles().setValue(savedParticles);
            client.options.getEntityShadows().setValue(savedEntityShadows);
            savedPerformanceOptions = false;
        }
        fpsBoostEnabled = enabled;
        client.options.write();
    }
    private KeyBinding openMenuKey;
    private boolean rightShiftWasDown;
    private boolean wasOnGround;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.memesis_client.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.memesis_client"
        ));
        haloToggleKey = registerModuleKey("key.memesis_client.toggle_halo");
        trailToggleKey = registerModuleKey("key.memesis_client.toggle_trail");
        jumpToggleKey = registerModuleKey("key.memesis_client.toggle_jump");
        hitToggleKey = registerModuleKey("key.memesis_client.toggle_hit");
        fpsBoostToggleKey = registerModuleKey("key.memesis_client.toggle_fps_boost");
        LOGGER.info("Memesis Visual initialized. Menu key: Right Shift.");
        MemesisWorldRenderer.initialize();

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

            if (haloToggleKey.wasPressed()) haloEnabled = !haloEnabled;
            if (trailToggleKey.wasPressed()) trailEnabled = !trailEnabled;
            if (jumpToggleKey.wasPressed()) jumpParticlesEnabled = !jumpParticlesEnabled;
            if (hitToggleKey.wasPressed()) hitParticlesEnabled = !hitParticlesEnabled;
            if (fpsBoostToggleKey.wasPressed()) setFpsBoost(!fpsBoostEnabled);

            if (client.player == null || client.world == null) return;
            boolean grounded = client.player.isOnGround();
            if (!fpsBoostEnabled && jumpParticlesEnabled && wasOnGround && !grounded) {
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

        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            java.util.List<String> lines = new java.util.ArrayList<>();
            if (fpsEnabled) lines.add("FPS   " + client.getCurrentFps());
            if (coordinatesEnabled) lines.add(String.format("XYZ   %d  %d  %d",
                    MathHelper.floor(client.player.getX()), MathHelper.floor(client.player.getY()),
                    MathHelper.floor(client.player.getZ())));
            if (speedEnabled) lines.add(String.format("SPEED   %.2f m/s",
                    client.player.getVelocity().horizontalLength() * 20.0));
            if (healthEnabled) lines.add(String.format("HEALTH   %.1f", client.player.getHealth()));
            if (armorEnabled) lines.add("ARMOR   " + client.player.getArmor());
            if (directionEnabled) {
                String[] directions = {"ЮГ", "ЗАПАД", "СЕВЕР", "ВОСТОК"};
                int facing = MathHelper.floor(client.player.getYaw() / 90.0f + 0.5f) & 3;
                lines.add("DIRECTION   " + directions[facing]);
            }
            if (pingEnabled && client.getNetworkHandler() != null) {
                var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                if (entry != null) lines.add("PING   " + entry.getLatency() + " ms");
            }
            if (lines.isEmpty()) return;
            int x = 12, y = 12, panelWidth = 154;
            for (String line : lines) panelWidth = Math.max(panelWidth, client.textRenderer.getWidth(line) + 26);
            int panelHeight = 31 + lines.size() * 20;
            drawRoundedPanel(drawContext, x, y, panelWidth, panelHeight, 10, 0xC90A100C);
            drawRoundedPanel(drawContext, x, y, 3, panelHeight, 2, 0xFF70FFA0);
            drawRoundedPanel(drawContext, x + 11, y + 9, 6, 6, 3, 0xFF70FFA0);
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal("MEMESIS"), x + 24, y + 8, 0xFFE9FFF0);
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal("LIVE HUD"), x + panelWidth - 48, y + 8, 0xFF91A99A);
            drawContext.fill(x + 11, y + 24, x + panelWidth - 10, y + 25, 0x553F664D);
            int lineY = y + 32;
            for (String line : lines) {
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(line), x + 12, lineY, 0xFFD8F5E1);
                lineY += 20;
            }
        });
    }

    private void drawRoundedPanel(net.minecraft.client.gui.DrawContext context, int x, int y, int width, int height, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        for (int row = 0; row < height; row++) {
            int dy = Math.min(row, height - 1 - row), inset = 0;
            if (dy < r) { double d = r - dy; inset = (int) Math.ceil(r - Math.sqrt(r * r - d * d)); }
            context.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }
}
