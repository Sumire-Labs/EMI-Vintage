package dev.emi.emi.runtime;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.data.IndexStackData;

/**
 * v1 STUB. In-memory hide/disable tracking only; the JSON persistence (save/load via
 * EmiIngredientSerializer + EmiPersistentData) is deferred with the serialization layer. The fields and
 * the isHidden/isDisabled/setVisibility surface that the index/search use are preserved.
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiHidden {
	public static Set<EmiIngredient> disabledStacks = Sets.newHashSet();
	public static List<IndexStackData.Filter> disabledFilters = Lists.newArrayList();
	public static Map<String, Boolean> disabledFilterLookup = Maps.newHashMap();
	public static Set<EmiIngredient> pluginDisabledStacks = Sets.newHashSet();
	public static List<Predicate<EmiStack>> pluginDisabledFilters = Lists.newArrayList();
	public static Set<EmiIngredient> hiddenStacks = new LinkedHashSet<>();

	public static void clear() {
		disabledStacks.clear();
		disabledFilters.clear();
		disabledFilterLookup.clear();
		pluginDisabledStacks.clear();
		pluginDisabledFilters.clear();
		hiddenStacks.clear();
	}

	public static void reload() {
	}

	public static JsonArray save() {
		return new JsonArray();
	}

	public static void load(JsonArray arr) {
	}

	public static boolean isHidden(EmiIngredient stack) {
		return hiddenStacks.contains(stack);
	}

	public static boolean isDisabled(EmiIngredient stack) {
		return disabledStacks.contains(stack) || pluginDisabledStacks.contains(stack);
	}

	public static void setVisibility(EmiIngredient stack, boolean hide, boolean similar) {
		if (hide) {
			hiddenStacks.add(stack);
		} else {
			hiddenStacks.remove(stack);
		}
	}
}
