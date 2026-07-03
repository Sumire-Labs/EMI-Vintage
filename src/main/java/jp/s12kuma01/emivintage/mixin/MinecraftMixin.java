package jp.s12kuma01.emivintage.mixin;

import jp.s12kuma01.emivintage.EmiVintage;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import shim.net.minecraft.client.MinecraftClient;

/**
 * Vanilla mixin smoke test (createDisplay) plus the per-frame {@link MinecraftClient} refresh.
 *
 * <p>The shim {@code MinecraftClient} is a single live-view instance that EMI caches in static fields
 * (e.g. {@code EmiScreenManager.client}). Re-syncing it once per frame from {@code runGameLoop} keeps
 * {@code currentScreen}/{@code player} current for every overlay hover/click/render read; without this
 * the cached snapshot freezes at world-load and the overlay's whole interaction layer goes silently dead.
 */
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "createDisplay", at = @At("HEAD"))
    public void emivintage$onCreateDisplay(CallbackInfo ci) {
        EmiVintage.LOGGER.info("[EMI Vintage] MinecraftMixin applied — mixin pipeline OK");
    }

    @Inject(method = "runGameLoop", at = @At("HEAD"))
    private void emivintage$refreshClient(CallbackInfo ci) {
        MinecraftClient.refresh();
    }
}
