package shim.net.minecraft.screen;

import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

import shim.net.minecraft.screen.slot.Slot;

/**
 * Backport shim for {@code net.minecraft.screen.ScreenHandler}, wrapping a 1.12.2 {@code Container}.
 * Exposes the modern surface EMI uses ({@code slots}, {@code syncId}, {@code getSlot}, {@code getCursorStack}).
 */
public class ScreenHandler {
	public final net.minecraft.inventory.Container raw;
	public final int syncId;
	public final List<Slot> slots;

	public ScreenHandler(net.minecraft.inventory.Container raw) {
		this.raw = raw;
		this.syncId = raw.windowId;
		this.slots = raw.inventorySlots.stream().map(Slot::new).collect(Collectors.toList());
	}

	public Slot getSlot(int index) {
		return slots.get(index);
	}

	public ItemStack getCursorStack() {
		return Minecraft.getMinecraft().player.inventory.getItemStack();
	}

	public void setCursorStack(ItemStack stack) {
		Minecraft.getMinecraft().player.inventory.setItemStack(stack);
	}
}
