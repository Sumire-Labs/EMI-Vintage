package shim.net.minecraft.screen.slot;

import net.minecraft.inventory.ClickType;

/**
 * Backport shim for {@code net.minecraft.screen.slot.SlotActionType}. Enum constants match 1.12.2's
 * {@code ClickType} one-for-one, so {@link #toLegacy()} maps by name.
 */
public enum SlotActionType {
	PICKUP,
	QUICK_MOVE,
	SWAP,
	CLONE,
	THROW,
	QUICK_CRAFT,
	PICKUP_ALL;

	public ClickType toLegacy() {
		return ClickType.valueOf(name());
	}
}
