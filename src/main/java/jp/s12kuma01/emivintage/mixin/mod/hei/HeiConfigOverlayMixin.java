package jp.s12kuma01.emivintage.mixin.mod.hei;

import mezz.jei.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import jp.s12kuma01.emivintage.HeiSuppression;

/**
 * Hides HEI's right-side ingredient-list overlay (BOTH draw and input) in one shot.
 *
 * <p>{@code Config.isOverlayEnabled()} is the first short-circuit clause of
 * {@code IngredientListOverlay.isListDisplayed()}, and every draw/input method of that overlay begins
 * with {@code if (!isListDisplayed()) return;}. Forcing it false therefore suppresses the entire HEI
 * overlay. This does NOT touch recipe registration — {@code isOverlayEnabled()} has no callers in
 * mezz/jei/recipes, plugins, or startup, so the P4 bridge's recipe flow is unaffected.
 *
 * <p>{@code remap = false}: HEI internals are not vanilla; the SRG remapper must not touch them. Gated
 * jei-only by {@code ModMixinConfigPlugin} (package segment {@code hei}).
 */
@Mixin(value = Config.class, remap = false)
public class HeiConfigOverlayMixin {

    @Inject(method = "isOverlayEnabled", at = @At("HEAD"), cancellable = true)
    private static void emivintage$forceOverlayOff(CallbackInfoReturnable<Boolean> cir) {
        if (HeiSuppression.shouldSuppress()) {
            cir.setReturnValue(false);
        }
    }
}
