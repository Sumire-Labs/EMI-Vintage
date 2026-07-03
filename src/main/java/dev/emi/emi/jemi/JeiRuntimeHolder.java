package dev.emi.emi.jemi;

import mezz.jei.api.IJeiRuntime;

/**
 * Static rendezvous between HEI's {@code @JEIPlugin} entrypoint ({@link EmiVintageJeiPlugin}) and the
 * EMI recipe-reload path ({@code EmiReloadManager.reload()} → {@link HeiBridge#readInto()}).
 *
 * <p>HEI (JEI 4.x) builds its recipe registry during Forge load and fires
 * {@link mezz.jei.api.IModPlugin#onRuntimeAvailable(IJeiRuntime)} once the client runtime is ready; we
 * stash that {@link IJeiRuntime} here so the (synchronous, client-thread) EMI reload can pull from it.
 *
 * <p>This whole {@code jemi} package only classloads when HEI is present, so referencing the JEI type
 * {@link IJeiRuntime} as a field is safe (the field type never resolves without HEI on the classpath).
 */
public final class JeiRuntimeHolder {
	/** Set in {@link EmiVintageJeiPlugin#onRuntimeAvailable}; read by {@link HeiBridge#readInto()}. */
	public static volatile IJeiRuntime runtime;
	/** Optional ready flag — set once HEI has handed us a runtime. */
	public static volatile boolean jeiFinishedLoading;

	private JeiRuntimeHolder() {}

	public static IJeiRuntime get() {
		return runtime;
	}
}
