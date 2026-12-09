package ru.memesis.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.memesis.client.MemesisClient;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @Inject(method = "attackEntity", at = @At("TAIL"))
    private void memesis$hitParticles(net.minecraft.entity.player.PlayerEntity player, Entity target, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!MemesisClient.hitParticlesEnabled || client.world == null || player != client.player) return;
        double x = target.getX();
        double y = target.getBodyY(0.55);
        double z = target.getZ();
        for (int i = 0; i < 10; i++) {
            double vx = (client.world.random.nextDouble() - 0.5) * 0.22;
            double vy = client.world.random.nextDouble() * 0.18;
            double vz = (client.world.random.nextDouble() - 0.5) * 0.22;
            client.world.addParticle(i % 2 == 0 ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.CRIT,
                    x, y, z, vx, vy, vz);
        }
    }
}
