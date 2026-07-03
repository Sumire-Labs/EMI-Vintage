package dev.emi.emi.data;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.google.common.collect.Maps;

/**
 * v1 STUB. EMI's real EmiData registers resource-pack-driven loaders (aliases, index additions/removals/
 * filters, recipe defaults, tag exclusions) via client resource reloaders. That data-driven layer is
 * deferred for v1; {@link #stackData} is empty so the item index is purely registry/creative-tab derived.
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiData {
	public static List<Supplier<IndexStackData>> stackData = List.of();
	/** Resource-pack-driven category ordering/icons; empty for v1 (data layer deferred). */
	public static Map<String, EmiRecipeCategoryProperties> categoryPriorities = Maps.newHashMap();
	/** Resource-pack-driven search aliases; empty for v1 (data layer deferred). */
	public static List<Supplier<EmiAlias>> aliases = List.of();
}
