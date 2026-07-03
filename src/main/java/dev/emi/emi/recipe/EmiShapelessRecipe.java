package dev.emi.emi.recipe;

import java.util.stream.Collectors;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;

import net.minecraft.item.crafting.ShapelessRecipes;
import shim.net.minecraft.util.Identifier;

/**
 * 1.12.2 port of EMI's shapeless-crafting recipe. Ingredients map straight off
 * {@code recipe.getIngredients()}; remainders are dropped for the MVP.
 */
public class EmiShapelessRecipe extends EmiCraftingRecipe {

	public EmiShapelessRecipe(ShapelessRecipes recipe, Identifier id) {
		super(recipe.getIngredients().stream().map(i -> EmiIngredient.of(i)).collect(Collectors.toList()),
			EmiStack.of(EmiPort.getOutput(recipe)), id);
	}

	@Override
	public boolean canFit(int width, int height) {
		return input.size() <= width * height;
	}
}
