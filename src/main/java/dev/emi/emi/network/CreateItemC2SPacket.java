package dev.emi.emi.network;

import net.minecraft.item.ItemStack;

/**
 * v1 STUB. The real EMI "create item" client→server packet (cheat/give). v1 is a no-op data holder
 * until the networking rewrite.
 */
public class CreateItemC2SPacket {
	public final int mode;
	public final ItemStack stack;

	public CreateItemC2SPacket(int mode, ItemStack stack) {
		this.mode = mode;
		this.stack = stack;
	}
}
