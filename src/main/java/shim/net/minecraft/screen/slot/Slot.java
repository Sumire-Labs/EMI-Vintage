package shim.net.minecraft.screen.slot;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/**
 * Backport shim for {@code net.minecraft.screen.slot.Slot}, wrapping a 1.12.2 {@code inventory.Slot}.
 * Exposes the modern field/method surface EMI reads (x/y/id/getStack/canTakeItems/getIndex/inventory).
 */
public class Slot {
	public final net.minecraft.inventory.Slot raw;
	public final int x;
	public final int y;
	public final int id;
	/** Modern {@code Slot.inventory} field (EMI reads it for {@code instanceof PlayerInventory}). */
	public final IInventory inventory;

	public Slot(net.minecraft.inventory.Slot raw) {
		this.raw = raw;
		this.x = raw.xPos;
		this.y = raw.yPos;
		this.id = raw.slotNumber;
		this.inventory = raw.inventory;
	}

	public ItemStack getStack() {
		return raw.getStack();
	}

	/** Modern {@code Slot.isEnabled()} → 1.12.2 {@code Slot.isEnabled()}. */
	public boolean isEnabled() {
		return raw.isEnabled();
	}

	public boolean hasStack() {
		return raw.getHasStack();
	}

	public int getIndex() {
		// 1.12.2 Slot's inventory index is private; the container slot id is the public proxy (v1).
		return raw.slotNumber;
	}

	public IInventory inventory() {
		return raw.inventory;
	}

	public boolean canTakeItems(EntityPlayer player) {
		return raw.canTakeStack(player);
	}

	public int getMaxItemCount() {
		return raw.getSlotStackLimit();
	}
}
