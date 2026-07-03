package dev.emi.emi;

import java.util.Map;
import java.util.stream.Collectors;

import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.recipe.EmiCookingRecipe;
import dev.emi.emi.recipe.EmiShapedRecipe;
import dev.emi.emi.recipe.EmiShapelessRecipe;
import dev.emi.emi.registry.EmiRecipes;
import dev.emi.emi.runtime.EmiLog;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import shim.net.minecraft.util.Identifier;

/**
 * v1 vanilla plugin. EMI's real VanillaPlugin is the {@code EmiPlugin} that registers every vanilla
 * category, workstation and recipe. This port keeps the synthetic categories ({@code TAG},
 * {@code INGREDIENT}, {@code RESOLUTION}) and adds the {@code CRAFTING} + {@code SMELTING} categories
 * plus {@link #registerRecipes()}, which enumerates vanilla {@link CraftingManager#REGISTRY} (refined
 * into {@link EmiShapedRecipe}/{@link EmiShapelessRecipe}, with the generic {@link EmiCraftingRecipe}
 * fallback covering Forge ore recipes) and {@link FurnaceRecipes} smelting. Brewing and the
 * 1.12.2-absent recipe families are deferred.
 *
 * <p>Hand-written — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class VanillaPlugin {
	public static EmiRecipeCategory TAG = new EmiRecipeCategory(EmiPort.id("emi", "tag"), EmiStack.EMPTY);
	public static EmiRecipeCategory INGREDIENT = new EmiRecipeCategory(EmiPort.id("emi", "ingredient"), EmiStack.EMPTY);
	public static EmiRecipeCategory RESOLUTION = new EmiRecipeCategory(EmiPort.id("emi", "resolution"), EmiStack.EMPTY);

	public static final EmiRecipeCategory CRAFTING =
		new EmiRecipeCategory(EmiPort.id("minecraft", "crafting"), EmiStack.of(new ItemStack(Blocks.CRAFTING_TABLE)));
	public static final EmiRecipeCategory SMELTING =
		new EmiRecipeCategory(EmiPort.id("minecraft", "smelting"), EmiStack.of(new ItemStack(Blocks.FURNACE)));

	static {
		VanillaEmiRecipeCategories.CRAFTING = CRAFTING;
		VanillaEmiRecipeCategories.SMELTING = SMELTING;
	}

	public static void registerRecipes() {
		EmiRecipes.addCategory(CRAFTING);
		EmiRecipes.addWorkstation(CRAFTING, EmiStack.of(new ItemStack(Blocks.CRAFTING_TABLE)));
		EmiRecipes.addCategory(SMELTING);
		EmiRecipes.addWorkstation(SMELTING, EmiStack.of(new ItemStack(Blocks.FURNACE)));

		// CRAFTING — iterate the registry directly (it is Iterable<IRecipe>).
		for (IRecipe recipe : CraftingManager.REGISTRY) {
			addRecipeSafe(() -> {
				ItemStack out = recipe.getRecipeOutput();
				if (out == null || out.isEmpty()) {
					return; // skip dynamic/empty
				}
				Identifier id = EmiPort.getId(recipe);
				EmiRecipe er;
				if (recipe instanceof ShapedRecipes && recipe.canFit(3, 3)) {
					er = new EmiShapedRecipe((ShapedRecipes) recipe, id);
				} else if (recipe instanceof ShapelessRecipes) {
					er = new EmiShapelessRecipe((ShapelessRecipes) recipe, id);
				} else {
					// generic fallback covers Forge/ore recipes: getIngredients() + getRecipeOutput()
					er = new EmiCraftingRecipe(
						recipe.getIngredients().stream().map(EmiIngredient::of).collect(Collectors.toList()),
						EmiStack.of(out), id);
				}
				EmiRecipes.addRecipe(er);
			});
		}

		// SMELTING — Map<ItemStack, ItemStack> with synthesized ids (not in any registry).
		int[] n = {0};
		for (Map.Entry<ItemStack, ItemStack> e : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
			addRecipeSafe(() -> {
				Identifier id = EmiPort.id("emi", "smelting/" + (n[0]++));
				EmiRecipes.addRecipe(new EmiCookingRecipe(e.getKey(), e.getValue(), id));
			});
		}

		// BREWING — DEFERRED (see P3_PLAN §7): the EmiBrewingRecipe widget is cheap, but enumerating the
		// vanilla/Forge brewing data source (BrewingRecipeRegistry / PotionHelper) is not, and it is off
		// the MVP path. Not registered.
	}

	// from 1.21 VanillaPlugin: wrap every build in try/catch so one bad recipe can't break the index.
	private static void addRecipeSafe(Runnable r) {
		try {
			r.run();
		} catch (Throwable t) {
			EmiLog.error("Skipped a vanilla recipe that failed to convert", t);
		}
	}
}
