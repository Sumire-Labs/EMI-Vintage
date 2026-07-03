package dev.emi.emi.mixin.accessor;

import net.minecraft.item.crafting.ShapedRecipes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes 1.12.2 {@code ShapedRecipes}'s {@code recipeWidth}/{@code recipeHeight} fields so EMI's
 * {@code EmiShapedRecipe} can lay out a sub-3x3 recipe in the 3x3 crafting grid. MCP field names
 * verified via javap on the mcp-at Cleanroom jar: both are {@code public final int} (so the accessor
 * is strictly redundant — {@code ShapedRecipes} also exposes public {@code getWidth()}/{@code getHeight()}
 * getters — but the accessor is kept to mirror EMI's upstream {@code recipe.getWidth()/getHeight()}
 * call shape).
 */
@Mixin(ShapedRecipes.class)
public interface ShapedRecipesAccessor {
	@Accessor("recipeWidth")
	int getRecipeWidth();

	@Accessor("recipeHeight")
	int getRecipeHeight();
}
