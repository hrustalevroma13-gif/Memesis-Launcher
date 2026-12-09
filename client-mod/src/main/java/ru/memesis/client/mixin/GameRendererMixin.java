package ru.memesis.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.memesis.client.MemesisMenuScreen;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "renderBlur(F)V", at = @At("HEAD"), cancellable = true)
    private void memesis$disableBlurForMenu(float delta, CallbackInfo ci) {
        if (MinecraftClient.getInstance().currentScreen instanceof MemesisMenuScreen) {
            ci.cancel();
        }
    }
}
