package shim.net.minecraft.text;

/**
 * Backport shim for {@code net.minecraft.text.Style}. Wraps a mutable 1.12.2
 * {@code net.minecraft.util.text.Style}. EMI mostly treats Style opaquely (creates literals with a
 * style, or passes {@link #EMPTY}); richer builder methods are added on demand.
 */
public final class Style {
    /** Modern EMI uses {@code Style.EMPTY} as the "no styling" sentinel. */
    public static final Style EMPTY = new Style(new net.minecraft.util.text.Style());

    private final net.minecraft.util.text.Style raw;

    public Style(net.minecraft.util.text.Style raw) {
        this.raw = raw;
    }

    public Style() {
        this(new net.minecraft.util.text.Style());
    }

    /** The underlying 1.12.2 style (for handing back to the FontRenderer / vanilla text). */
    public net.minecraft.util.text.Style raw() {
        return raw;
    }

    public boolean isEmpty() {
        return raw.isEmpty();
    }

    /**
     * Modern {@code withColor(int rgb)} returns a recolored style. 1.12.2 styles only support the 16
     * {@code TextFormatting} colors (not arbitrary RGB), so for v1 this is a no-op pass-through (query-type
     * highlight colors won't be exact). A nearest-TextFormatting mapping can be added later.
     */
    public Style withColor(int rgb) {
        return this;
    }

    /**
     * Modern {@code withFormatting(Formatting)} returns a copy of this style with the given
     * {@code TextFormatting} applied (color or a modifier flag). 1.12.2 styles are mutable, so we deep-copy
     * before mutating to preserve immutable-Style semantics. Used by the search-field syntax highlighter.
     */
    public Style withFormatting(net.minecraft.util.text.TextFormatting formatting) {
        net.minecraft.util.text.Style copy = raw.createDeepCopy();
        if (formatting == net.minecraft.util.text.TextFormatting.RESET) {
            return new Style(new net.minecraft.util.text.Style());
        }
        if (formatting.isColor()) {
            copy.setColor(formatting);
        } else if (formatting == net.minecraft.util.text.TextFormatting.BOLD) {
            copy.setBold(Boolean.TRUE);
        } else if (formatting == net.minecraft.util.text.TextFormatting.ITALIC) {
            copy.setItalic(Boolean.TRUE);
        } else if (formatting == net.minecraft.util.text.TextFormatting.UNDERLINE) {
            copy.setUnderlined(Boolean.TRUE);
        } else if (formatting == net.minecraft.util.text.TextFormatting.STRIKETHROUGH) {
            copy.setStrikethrough(Boolean.TRUE);
        } else if (formatting == net.minecraft.util.text.TextFormatting.OBFUSCATED) {
            copy.setObfuscated(Boolean.TRUE);
        }
        return new Style(copy);
    }

    @Override
    public String toString() {
        return raw.toString();
    }
}
