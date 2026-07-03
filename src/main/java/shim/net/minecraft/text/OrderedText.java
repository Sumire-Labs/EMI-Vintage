package shim.net.minecraft.text;

import net.minecraft.util.text.ITextComponent;

/**
 * Backport shim for {@code net.minecraft.text.OrderedText} (MC 1.16+ ordered-glyph text used for
 * rendering). 1.12.2 has no such type — the FontRenderer draws a {@code String}/{@code ITextComponent}
 * directly — so this just carries the component and exposes its formatted string for the renderer.
 */
public final class OrderedText {
    private final ITextComponent raw;

    public OrderedText(ITextComponent raw) {
        this.raw = raw;
    }

    public ITextComponent raw() {
        return raw;
    }

    /** The string to feed to the 1.12.2 FontRenderer (includes legacy formatting codes). */
    public String getString() {
        return raw.getFormattedText();
    }
}
