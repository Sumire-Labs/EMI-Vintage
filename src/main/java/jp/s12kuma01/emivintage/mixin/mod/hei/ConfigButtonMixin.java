package jp.s12kuma01.emivintage.mixin.mod.hei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import jp.s12kuma01.emivintage.HeiSuppression;

/**
 * Hides HEI's config/settings (gear) button at the overlay's bottom-right (BOTH draw and input).
 *
 * <p>{@code Config.isOverlayEnabled()→false} (see {@code HeiConfigOverlayMixin}) suppresses the whole
 * ingredient-list overlay EXCEPT this button: {@code IngredientListOverlay.drawScreen} draws the config
 * button in BOTH branches of its {@code isListDisplayed()} check (verified in the HEI jar bytecode — the
 * {@code ifeq} else-branch still calls {@code configButton.draw}), and {@code handleMouseClicked} likewise
 * routes clicks to {@code configButton.handleMouseClick} even when the list is hidden. So the only reliable
 * place to kill the button is the button itself: {@code ConfigButton extends GuiIconToggleButton}, and the
 * draw / click / tooltip entry points all live on {@code GuiIconToggleButton}. Cancelling them here removes
 * the button's pixels, its hover tooltip, and its click (which would otherwise open HEI's config) in one shot.
 *
 * <p>{@code draw}/{@code handleMouseClick}/{@code drawTooltips} are declared on {@code GuiIconToggleButton}
 * (the config button only overrides the abstract {@code onMouseClicked}/{@code getTooltips}), so this must
 * target the base class. {@code GuiIconToggleButton} has TWO subclasses — {@code ConfigButton} (the gear) and
 * {@code BookmarkButton} — so each injector gates on {@code (Object) this instanceof ConfigButton} to leave
 * the bookmark button untouched (EMI only needs to hide HEI's config button).
 *
 * <p>This touches NO recipe data — {@code GuiIconToggleButton} has no callers in HEI's recipe registry or
 * the P4 bridge, so the recipe flow stays intact. {@code remap = false} (HEI internals are not vanilla).
 * Gated jei-only by {@code ModMixinConfigPlugin} (package segment {@code hei}).
 */
@Mixin(targets = "mezz.jei.gui.elements.GuiIconToggleButton", remap = false)
public class ConfigButtonMixin {

    private boolean emivintage$suppress() {
        return HeiSuppression.shouldSuppress() && ((Object) this) instanceof mezz.jei.gui.overlay.ConfigButton;
    }

    /** Suppress the config button's draw (icon + background) so no gear button renders. */
    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    private void emivintage$hideConfigButton(CallbackInfo ci) {
        if (emivintage$suppress()) {
            ci.cancel();
        }
    }

    /** Suppress its hover tooltip (the button is invisible — no tooltip should show for it). */
    @Inject(method = "drawTooltips", at = @At("HEAD"), cancellable = true)
    private void emivintage$hideConfigButtonTooltip(CallbackInfo ci) {
        if (emivintage$suppress()) {
            ci.cancel();
        }
    }

    /** Swallow its click so the (now invisible) config button can't open HEI's config screen. */
    @Inject(method = "handleMouseClick", at = @At("HEAD"), cancellable = true)
    private void emivintage$blockConfigButtonClick(CallbackInfoReturnable<Boolean> cir) {
        if (emivintage$suppress()) {
            cir.setReturnValue(false);
        }
    }
}
