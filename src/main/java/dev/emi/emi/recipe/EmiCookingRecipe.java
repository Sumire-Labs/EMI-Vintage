package dev.emi.emi.recipe;

import java.util.List;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import shim.net.minecraft.util.Identifier;

/**
 * 1.12.2 port of EMI's smelting recipe. 1.12.2 has no {@code AbstractCookingRecipe} object carrying
 * cook-time/experience, so this is built from a raw {@code (input, output, id)} triple drawn from
 * {@code FurnaceRecipes.getSmeltingList()}; cook time is the vanilla furnace constant (200 ticks) and
 * experience is read back from {@code FurnaceRecipes.getSmeltingExperience(output)}. The fluid/sponge
 * remainder and fuel-multiplier/infiniburn logic from upstream are dropped.
 */
public class EmiCookingRecipe implements EmiRecipe {
	private static final int COOKING_TIME = 200;

	private final Identifier id;
	private final EmiRecipeCategory category;
	private final EmiIngredient input;
	private final EmiStack output;
	private final float experience;

	public EmiCookingRecipe(ItemStack input, ItemStack output, Identifier id) {
		this.id = id;
		this.category = VanillaEmiRecipeCategories.SMELTING;
		this.input = EmiStack.of(input);
		this.output = EmiStack.of(output);
		this.experience = FurnaceRecipes.instance().getSmeltingExperience(output);
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return category;
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return List.of(input);
	}

	@Override
	public List<EmiStack> getOutputs() {
		return List.of(output);
	}

	@Override
	public int getDisplayWidth() {
		return 82;
	}

	@Override
	public int getDisplayHeight() {
		return 38;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		widgets.addFillingArrow(24, 5, 50 * COOKING_TIME);
		widgets.addTexture(EmiTexture.EMPTY_FLAME, 1, 24);
		widgets.addAnimatedTexture(EmiTexture.FULL_FLAME, 1, 24, 4000, false, true, true);
		widgets.addText(EmiPort.ordered(EmiPort.translatable("emi.cooking.experience", experience)), 26, 28, -1, true);
		widgets.addSlot(input, 0, 4);
		widgets.addSlot(output, 56, 0).large(true).recipeContext(this);
	}
}
