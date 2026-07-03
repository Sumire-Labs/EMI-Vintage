package dev.emi.emi.registry;

import java.util.List;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ListEmiIngredient;
import dev.emi.emi.runtime.EmiTagKey;

/**
 * v1 STUB. EMI's real EmiTags builds tag groupings from the modern typed-tag system; 1.12.2 has no
 * tags (decision D8: consolidation disabled for v1, OreDictionary backing deferred). Tag lookups
 * resolve to empty / pass-through so every ingredient stays an explicit list.
 *
 * <p>NOTE: this is a hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiTags {

	/** Stand-in for EMI's class→adapter inheritance map; with no adapters, lookups return null so
	 *  {@code EmiIngredient.of(List)} falls back to a plain {@link ListEmiIngredient}. */
	public static final class Adapters {
		public Class<?> getKey(Class<?> clazz) {
			return null;
		}

		public Object get(Class<?> clazz) {
			return null;
		}
	}

	public static final Adapters ADAPTERS_BY_CLASS = new Adapters();

	public static <T> List<EmiStack> getRawValues(EmiTagKey<T> key) {
		return List.of();
	}

	public static <T> EmiIngredient getIngredient(Class<T> clazz, List<EmiStack> stacks, long amount) {
		return new ListEmiIngredient(stacks, amount);
	}
}
