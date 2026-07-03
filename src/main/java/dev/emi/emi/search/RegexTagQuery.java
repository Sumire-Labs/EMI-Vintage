package dev.emi.emi.search;

import java.util.Set;

import dev.emi.emi.api.stack.EmiStack;

/**
 * v1 REDUCED (tags disabled per D8/R5). See {@link TagQuery}. Tag regex search resolves to nothing
 * until the tag layer lands.
 */
public class RegexTagQuery extends Query {
	private final Set<Object> valid;

	public RegexTagQuery(String name) {
		valid = Set.of();
	}

	@Override
	public boolean matches(EmiStack stack) {
		return valid.contains(stack.getKey());
	}
}
