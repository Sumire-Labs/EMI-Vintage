package dev.emi.emi.recipe;

import java.util.List;

import dev.emi.emi.VanillaPlugin;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import shim.net.minecraft.registry.tag.TagKey;
import shim.net.minecraft.util.Identifier;

/**
 * v1 STUB. De-parented to implement {@link EmiRecipe} directly. The {@code key} field is load-bearing:
 * the facade matches recipes by {@code tr.key.equals(tag.key)}. {@code getId()} returns null (the shim
 * {@code TagKey} has no {@code registry()} accessor to build a synthetic id from).
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiTagRecipe implements EmiRecipe {
	public final TagKey<?> key;

	public EmiTagRecipe(TagKey<?> key) {
		this.key = key;
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return VanillaPlugin.TAG;
	}

	@Override
	public Identifier getId() {
		return null;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return List.of();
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
