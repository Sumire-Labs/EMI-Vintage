package shim.net.minecraft.text;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

/**
 * Backport shim for {@code net.minecraft.text.Text} (Yarn name; immutable text supertype).
 *
 * <p>Wraps a 1.12.2 {@code net.minecraft.util.text.ITextComponent}. Modern EMI builds text via the
 * static {@link #literal}/{@link #translatable} factories (returning {@link MutableText}) and reads
 * it back with {@link #getString()} / {@link #asOrderedText()}. Text instances are used as
 * {@code HashMap} keys in places, so {@link #equals}/{@link #hashCode} are defined on the rendered
 * (formatted) string.
 */
public class Text {
    protected final ITextComponent raw;

    protected Text(ITextComponent raw) {
        this.raw = raw;
    }

    /** The underlying 1.12.2 component (for handing to the FontRenderer / vanilla APIs). */
    public ITextComponent raw() {
        return raw;
    }

    public String getString() {
        return raw.getUnformattedText();
    }

    public Style getStyle() {
        return new Style(raw.getStyle());
    }

    public OrderedText asOrderedText() {
        return new OrderedText(raw);
    }

    public static MutableText literal(String text) {
        return new MutableText(new TextComponentString(text));
    }

    public static MutableText translatable(String key) {
        return new MutableText(new TextComponentTranslation(key));
    }

    public static MutableText translatable(String key, Object... args) {
        return new MutableText(new TextComponentTranslation(key, args));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Text other)) {
            return false;
        }
        return raw.getFormattedText().equals(other.raw.getFormattedText());
    }

    @Override
    public int hashCode() {
        return raw.getFormattedText().hashCode();
    }

    @Override
    public String toString() {
        return getString();
    }
}
