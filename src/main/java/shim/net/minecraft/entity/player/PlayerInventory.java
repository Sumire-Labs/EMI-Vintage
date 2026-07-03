package shim.net.minecraft.entity.player;

import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

/**
 * Backport shim for {@code net.minecraft.entity.player.PlayerInventory}, wrapping 1.12.2's
 * {@code InventoryPlayer}. Exposes the {@code main} inventory list + held/cursor stacks EMI reads.
 */
public class PlayerInventory {
	public final net.minecraft.entity.player.InventoryPlayer raw;
	public final NonNullList<ItemStack> main;

	public PlayerInventory(net.minecraft.entity.player.InventoryPlayer raw) {
		this.raw = raw;
		this.main = raw.mainInventory;
	}

	public ItemStack getMainHandStack() {
		return raw.getCurrentItem();
	}

	public ItemStack getCursorStack() {
		return raw.getItemStack();
	}

	public int getSelectedSlot() {
		return raw.currentItem;
	}
}
