package shim.net.minecraft.item.tooltip;

/**
 * Backport shim for {@code net.minecraft.item.tooltip.TooltipType} (1.21). EMI passes {@link #BASIC}
 * when gathering item tooltips. The closest 1.12.2 concept is {@code ITooltipFlag} (normal/advanced).
 */
public enum TooltipType {
    BASIC,
    ADVANCED
}
