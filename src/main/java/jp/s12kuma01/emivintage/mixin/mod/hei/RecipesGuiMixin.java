package jp.s12kuma01.emivintage.mixin.mod.hei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import jp.s12kuma01.emivintage.HeiSuppression;

/**
 * Stops HEI's recipe GUI from ever opening, so EMI's own recipe screen is the sole viewer.
 *
 * <p>{@code RecipesGui.show(IFocus)} is the single entry point below all display paths — the JEI
 * recipe/uses keybind (read by HEI from a Forge KeyboardInputEvent, NOT from GuiScreen.keyTyped, so
 * EMI's keyTyped-cancel can't block it), HEI's recipe-clickable areas, and any {@code IRecipesGui.show}
 * API call. Cancelling at HEAD means {@code open()} → {@code displayGuiScreen(this)} never runs; the
 * {@code RecipesGui} object stays constructed/registered so HEI's runtime data is untouched.
 *
 * <p>Referenced by {@code targets} (string) since this is an internal HEI class. {@code remap = false}.
 * Gated jei-only by {@code ModMixinConfigPlugin} (package segment {@code hei}).
 */
@Mixin(targets = "mezz.jei.gui.recipes.RecipesGui", remap = false)
public class RecipesGuiMixin {

    @Inject(method = "show", at = @At("HEAD"), cancellable = true)
    private void emivintage$blockHeiRecipeGui(CallbackInfo ci) {
        if (HeiSuppression.shouldSuppress()) {
            ci.cancel();
        }
    }
}
