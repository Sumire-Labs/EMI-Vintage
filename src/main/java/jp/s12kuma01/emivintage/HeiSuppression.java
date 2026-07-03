package jp.s12kuma01.emivintage;

/**
 * Runtime gate for the HEI/JEI GUI-suppression mixins (see
 * {@code jp.s12kuma01.emivintage.mixin.mod.hei.HeiConfigOverlayMixin} +
 * {@code RecipesGuiMixin}). When HEI is installed alongside EMI, EMI is the sole viewer: HEI's
 * ingredient-list overlay and recipe GUI are hidden, while HEI's recipe registration + JEI plugins
 * keep feeding our P4 bridge (only pixels are suppressed, not the object graph).
 *
 * <p>Kept dependency-free so it loads safely from HEI's class context (the mixins call it from inside
 * {@code mezz.jei.config.Config} / {@code RecipesGui}). v1 always suppresses; a later refinement can
 * wire this to a real "EMI enabled" flag so the user can fall back to HEI's GUI by disabling EMI.
 */
public final class HeiSuppression {
    private HeiSuppression() {
    }

    /** {@code true} = hide HEI's GUI (EMI is the active viewer). v1: always on when HEI is present. */
    public static boolean shouldSuppress() {
        // TODO: wire to a real EMI-enabled signal (an emi-vintage config option) so disabling EMI
        // restores HEI's overlay + recipe GUI. For now EMI unconditionally replaces HEI's GUI.
        return true;
    }
}
