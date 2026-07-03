package dev.emi.emi.runtime;

import dev.emi.emi.EmiPort;
import dev.emi.emi.VanillaPlugin;
import dev.emi.emi.registry.EmiRecipes;
import dev.emi.emi.registry.EmiStackList;
import dev.emi.emi.search.EmiSearch;
import shim.net.minecraft.text.Text;

/**
 * v1 reload driver. EMI's real EmiReloadManager runs an async plugin/index reload; v1 does a single
 * SYNCHRONOUS build of the item index + search ({@link #reload()}), driven once from the client proxy
 * when a world+player exist (the search bake reads item tooltips, which need a non-null player). The
 * full async plugin/datapack reload backend is deferred to the PLUGIN/INDEX milestone.
 *
 * <p>Hand-written — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiReloadManager {
	public static int status = 2;
	/** Set once the index has been built (or a build was attempted) so the driver doesn't re-run. */
	public static volatile boolean built = false;
	public static Text reloadStep = EmiPort.literal("");
	public static long reloadWorry = Long.MAX_VALUE;

	public static boolean isLoaded() {
		return true;
	}

	public static int getStatus() {
		return status;
	}

	/**
	 * Build the searchable item index: the registry/creative-tab stack list ({@link EmiStackList#reload()}
	 * + {@link EmiStackList#bake()} → {@code filteredStacks}) and the search suffix arrays
	 * ({@link EmiSearch#bake()}), then run an initial empty-query search so {@code EmiSearch.stacks} holds
	 * the full index. Idempotent via {@link #built}.
	 */
	public static void reload() {
		try {
			EmiStackList.reload();
			EmiStackList.bake();
			// Populate the recipe manager: enumerate vanilla crafting recipes, then build indexes.
			EmiRecipes.clear();
			VanillaPlugin.registerRecipes();
			// P4: pull HEI/JEI-4.x recipes into EMI's UI (no-op if HEI absent / runtime not yet captured).
			if (dev.emi.emi.jemi.JeiRuntimeHolder.get() != null) {
				dev.emi.emi.jemi.HeiBridge.readInto();
			}
			EmiRecipes.bake();
			EmiSearch.bake();
			EmiSearch.update();
		} finally {
			status = 2;
			built = true;
		}
	}
}
