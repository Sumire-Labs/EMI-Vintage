package shim.net.minecraft.item;

import net.minecraft.item.Item;

/**
 * Backport shim for {@code net.minecraft.item.ItemConvertible} (the 1.14+ {@code IItemProvider}).
 * 1.12.2 {@code Item}/{@code Block} don't implement it; an inject-interface mixin will make {@code Item}
 * implement this (returning {@code this}) so EMI's {@code EmiStack.of(ItemConvertible)} accepts items.
 */
public interface ItemConvertible {
    Item asItem();
}
