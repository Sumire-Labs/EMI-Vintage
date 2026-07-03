package shim.net.minecraft.recipe;

import shim.net.minecraft.util.Identifier;

/**
 * Backport shim for {@code net.minecraft.recipe.RecipeEntry<T>} (1.20+ id+recipe pair).
 * v1: a thin generic holder so {@code EmiRecipe.getBackingRecipe()} / {@code EmiPort.getRecipe()}
 * compile. The 1.12.2 backing would be a {@code (ResourceLocation id, IRecipe value)} pair; nothing
 * in the v1 closure actually calls these accessors yet.
 */
public class RecipeEntry<T> {
	private final Identifier id;
	private final T value;

	public RecipeEntry(Identifier id, T value) {
		this.id = id;
		this.value = value;
	}

	public Identifier id() {
		return id;
	}

	public T value() {
		return value;
	}
}
