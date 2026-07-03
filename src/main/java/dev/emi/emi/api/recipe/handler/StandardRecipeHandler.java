package dev.emi.emi.api.recipe.handler;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Widget;
import shim.net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.inventory.GuiContainer;
import shim.net.minecraft.screen.ScreenHandler;
import shim.net.minecraft.screen.slot.Slot;

/**
 * v1 (R1/R3): {@code HandledScreen<T>} collapses to raw {@code GuiContainer}; the screen handler is
 * rebuilt from the container slots. The fill ({@link #craft}) and missing-ingredient feedback
 * ({@link #render}) default bodies are NEUTERED so v1 needs neither {@code EmiClient} nor
 * {@code SlotWidget}; the real fill engine is deferred.
 */
public interface StandardRecipeHandler<T extends ScreenHandler> extends EmiRecipeHandler<T> {

	/**
	 * @return The slots for the recipe handler to source ingredients from.
	 * Typically this should include the player's inventory, and crafting slots.
	 */
	List<Slot> getInputSources(T handler);

	/**
	 * @return The slots where inputs should be placed to perform crafting.
	 */
	List<Slot> getCraftingSlots(T handler);

	/**
	 * @return The slots where inputs should be placed to perform crafting for a particular context.
	 */
	default List<Slot> getCraftingSlots(EmiRecipe recipe, T handler) {
		return getCraftingSlots(handler);
	}

	/**
	 * @return The output slot for recipe handlers that support instant interaction, like crafting tables.
	 * For handlers that have processing time, or where this concept is otherwise inapplicable, null.
	 */
	default @Nullable Slot getOutputSlot(T handler) {
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	default EmiPlayerInventory getInventory(GuiContainer screen) {
		return new EmiPlayerInventory(getInputSources((T) new ScreenHandler(screen.inventorySlots)).stream()
			.map(Slot::getStack).map(EmiStack::of).toList());
	}

	@Override
	default boolean canCraft(EmiRecipe recipe, EmiCraftContext<T> context) {
		return context.getInventory().canCraft(recipe);
	}

	@Override
	default boolean craft(EmiRecipe recipe, EmiCraftContext<T> context) {
		// v1: fill engine deferred (would need EmiRecipeFiller + EmiClient).
		return false;
	}

	@Override
	default void render(EmiRecipe recipe, EmiCraftContext<T> context, List<Widget> widgets, DrawContext draw) {
		// v1: missing-ingredient overlay deferred (would need SlotWidget).
	}
}
