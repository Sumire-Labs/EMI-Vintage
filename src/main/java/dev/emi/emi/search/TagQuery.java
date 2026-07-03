package dev.emi.emi.search;

import java.util.Set;

import dev.emi.emi.api.stack.EmiStack;

/**
 * v1 REDUCED (tags disabled per D8/R5). EMI's real TagQuery enumerates tag keys from the item/block
 * registries via EmiTagKey.fromRegistry; the shim EmiTagKey has no such enumeration, so tag search
 * resolves to nothing. The {@code (String)} ctor is preserved for QueryType's constructor reference.
 */
public class TagQuery extends Query {
	private final Set<Object> valid;

	public TagQuery(String name) {
		valid = Set.of();
	}

	@Override
	public boolean matches(EmiStack stack) {
		return valid.contains(stack.getKey());
	}
}
