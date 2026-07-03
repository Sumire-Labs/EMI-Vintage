package dev.emi.emi.mixin.accessor;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes 1.12.2 {@code GuiContainer}'s private {@code hoveredSlot} field so EMI can resolve the
 * vanilla inventory slot under the cursor (used by {@code EmiStackProviders.getStackAt}). MCP field
 * name verified via javap on the mcp-mapped Cleanroom jar: {@code hoveredSlot} (type
 * {@code net.minecraft.inventory.Slot}).
 */
@Mixin(GuiContainer.class)
public interface GuiContainerAccessor {
	@Accessor("hoveredSlot")
	Slot getHoveredSlot();
}
