package dev.emi.emi.jemi;

import jp.s12kuma01.emivintage.EmiVintage;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JEIPlugin;

/**
 * HEI / JEI-4.x entrypoint. JEI's own annotation scan discovers any class annotated with
 * {@link JEIPlugin} (no-arg ctor) that {@code implements IModPlugin} and instantiates it — no mixin
 * required. We override only {@link #onRuntimeAvailable(IJeiRuntime)}, the official runtime-capture
 * hook, and stash the runtime in {@link JeiRuntimeHolder}; every other {@code IModPlugin} method is
 * left at its {@code default} no-op since we only ever READ from HEI (Model A — see P4_PLAN).
 *
 * <p>Kept import-clean of EMI engine internals (touches only {@link JeiRuntimeHolder} + the logger) so
 * JEI instantiating this class never drags the EMI engine in early.
 */
@JEIPlugin
public class EmiVintageJeiPlugin implements IModPlugin {

	@Override
	public void onRuntimeAvailable(IJeiRuntime runtime) {
		JeiRuntimeHolder.runtime = runtime;
		JeiRuntimeHolder.jeiFinishedLoading = true;
		EmiVintage.LOGGER.info("[EMI Vintage] HEI runtime captured");
		// Insurance (see P4_PLAN §4): if HEI fires this AFTER EMI's first reload, flip the reload
		// guard so the existing proxy-driven reload re-runs once with the runtime present.
		try {
			dev.emi.emi.runtime.EmiReloadManager.built = false;
		} catch (Throwable ignored) {
			// EmiReloadManager may not be classloaded yet; harmless — the first reload will read the runtime.
		}
	}
}
