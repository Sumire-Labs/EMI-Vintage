package shim.net.minecraft.item.tooltip;

/**
 * Backport shim for {@code net.minecraft.item.tooltip.TooltipData} — a marker interface for custom
 * tooltip payloads. 1.12.2 had no such concept; EMI mostly references it as a type bound.
 */
public interface TooltipData {
}
