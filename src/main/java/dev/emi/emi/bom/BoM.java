package dev.emi.emi.bom;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;

/**
 * v1 STUB. EMI's real BoM (bill of materials) builds a recipe-resolution dependency graph. v1 has no
 * recipe data, so resolution is disabled: {@code getRecipe} returns null, {@code isRecipeEnabled} false.
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class BoM {

	// v1 stub: BoM crafting-mode + resolution tree are disabled (the bom/ cost cone is deferred).
	// The real `tree` is a MaterialTree; here it stays null so EmiScreenManager's `BoM.tree != null`
	// guards short-circuit and the crafting-mode slot overlays never draw.
	public static boolean craftingMode = false;
	public static Object tree = null;

	public static EmiRecipe getRecipe(EmiIngredient stack) {
		return null;
	}

	public static boolean isRecipeEnabled(EmiRecipe recipe) {
		return false;
	}

	// v1 no-op: setting a recipe-tree goal pulls the deferred bom/ cone.
	public static void setGoal(EmiRecipe recipe) {
	}

	// v1 stub: recipe-tree resolution is disabled; these are no-op/false until the BoM cone lands.
	public static boolean isDefaultRecipe(EmiIngredient stack, EmiRecipe recipe) {
		return false;
	}

	public static void removeRecipe(EmiIngredient stack, EmiRecipe recipe) {
	}

	public static void addRecipe(EmiRecipe recipe) {
	}

	public static void addRecipe(EmiIngredient stack, EmiRecipe recipe) {
	}

	public static void addResolution(EmiIngredient stack, EmiRecipe recipe) {
	}
}
