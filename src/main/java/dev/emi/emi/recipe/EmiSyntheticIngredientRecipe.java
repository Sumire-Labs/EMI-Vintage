package dev.emi.emi.recipe;

import java.util.List;

import dev.emi.emi.VanillaPlugin;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import shim.net.minecraft.util.Identifier;

/**
 * v1 STUB. De-parented from {@code EmiIngredientRecipe} (which pulls the slot-widget recipe-view
 * closure) to implement {@link EmiRecipe} directly. Carries the ingredient so the facade can build
 * a one-input "recipe" page; no widgets are emitted in v1.
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiSyntheticIngredientRecipe implements EmiRecipe {
	private final EmiIngredient ingredient;

	public EmiSyntheticIngredientRecipe(EmiIngredient ingredient) {
		this.ingredient = ingredient;
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return VanillaPlugin.INGREDIENT;
	}

	@Override
	public Identifier getId() {
		return null;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return List.of(ingredient);
	}

	@Override
	public List<EmiStack> getOutputs() {
		return List.of();
	}

	@Override
	public int getDisplayWidth() {
		return 144;
	}

	@Override
	public int getDisplayHeight() {
		return 24;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
	}

	@Override
	public boolean supportsRecipeTree() {
		return false;
	}
}
