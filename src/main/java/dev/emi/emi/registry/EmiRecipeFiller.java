package dev.emi.emi.registry;

import java.util.List;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

/**
 * v1 STUB. The real fill engine (handler discovery, slot-clicking, client/server fill) is deferred
 * to a later phase. These raw-typed statics satisfy the closure that {@code EmiUtil}/{@code EmiPlayerInventory}
 * compile against; callers there are {@code @SuppressWarnings("rawtypes")}.
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public class EmiRecipeFiller {

	public static EmiRecipeHandler getFirstValidHandler(EmiRecipe recipe, GuiContainer screen) {
		return null;
	}

	public static List<EmiRecipeHandler> getAllHandlers(GuiContainer screen) {
		return List.of();
	}

	// v1 STUB: the fill engine is deferred. EmiScreenManager's craft interaction calls this; returns false
	// (no fill performed). R1: HandledScreen<T> → raw GuiContainer.
	public static boolean performFill(EmiRecipe recipe, GuiContainer screen, EmiCraftContext.Type type,
			EmiCraftContext.Destination destination, int amount) {
		return false;
	}

	public static List<ItemStack> getStacks(StandardRecipeHandler handler, EmiRecipe recipe, GuiContainer screen, int amount) {
		return null;
	}

	public static boolean clientFill(StandardRecipeHandler handler, EmiRecipe recipe, GuiContainer screen,
			List<ItemStack> stacks, EmiCraftContext.Destination destination) {
		return false;
	}
}
