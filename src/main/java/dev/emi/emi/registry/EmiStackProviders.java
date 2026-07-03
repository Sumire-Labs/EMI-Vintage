package dev.emi.emi.registry;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.mixin.accessor.GuiContainerAccessor;

/**
 * Resolves the EMI ingredient under a vanilla {@code GuiContainer} slot. P3 backport: if the screen is
 * a {@code GuiContainer}, the hovered vanilla slot (via {@link GuiContainerAccessor}) is mapped to an
 * {@code EmiStackInteraction(EmiStack.of(slot.getStack()))}. The crafting-result-slot → recipe branch
 * is deferred per the plan. Implemented defensively so a finicky mixin cannot break the build path.
 */
public class EmiStackProviders {

	public static EmiStackInteraction getStackAt(GuiScreen screen, int x, int y, boolean notClick) {
		if (screen instanceof GuiContainer) {
			try {
				GuiContainer container = (GuiContainer) screen;
				Slot slot = ((GuiContainerAccessor) container).getHoveredSlot();
				if (slot != null) {
					ItemStack stack = slot.getStack();
					if (stack != null && !stack.isEmpty()) {
						return new EmiStackInteraction(EmiStack.of(stack));
					}
				}
			} catch (Throwable t) {
				// Defensive: never let slot resolution break input handling.
			}
		}
		return EmiStackInteraction.EMPTY;
	}
}
