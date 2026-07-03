package dev.emi.emi.recipe;

import java.util.List;

import com.google.common.collect.Lists;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.mixin.accessor.ShapedRecipesAccessor;

import net.minecraft.item.crafting.ShapedRecipes;
import shim.net.minecraft.util.Identifier;

/**
 * 1.12.2 port of EMI's shaped-crafting recipe. The modern {@code recipe.getWidth()/getHeight()} calls
 * are routed through {@link ShapedRecipesAccessor} (cast of the {@code ShapedRecipes}); the
 * {@code padIngredients} layout math is preserved verbatim. Remainders are dropped for the MVP
 * (upstream wired them through {@code CraftingRecipeInput}/{@code getRemainingItems}).
 */
public class EmiShapedRecipe extends EmiCraftingRecipe {

	public EmiShapedRecipe(ShapedRecipes recipe, Identifier id) {
		super(padIngredients(recipe), EmiStack.of(EmiPort.getOutput(recipe)), id, false);
	}

	private static List<EmiIngredient> padIngredients(ShapedRecipes recipe) {
		int width = ((ShapedRecipesAccessor) recipe).getRecipeWidth();
		int height = ((ShapedRecipesAccessor) recipe).getRecipeHeight();
		List<EmiIngredient> list = Lists.newArrayList();
		int i = 0;
		for (int y = 0; y < 3; y++) {
			for (int x = 0; x < 3; x++) {
				if (x >= width || y >= height || i >= recipe.getIngredients().size()) {
					list.add(EmiStack.EMPTY);
				} else {
					list.add(EmiIngredient.of(recipe.getIngredients().get(i++)));
				}
			}
		}
		return list;
	}
}
