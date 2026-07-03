package shim.net.minecraft.client.gui;

/**
 * Backport shim for {@code net.minecraft.client.gui.Element} (the modern GUI event-listener marker).
 * Minimal — EMI uses it mainly as a type bound for screen children; the concrete event methods are
 * dispatched through EMI's own widget layer.
 */
public interface Element {
}
