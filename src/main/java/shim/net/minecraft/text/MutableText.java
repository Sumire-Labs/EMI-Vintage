package shim.net.minecraft.text;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;

/**
 * Backport shim for {@code net.minecraft.text.MutableText}. The mutable builder variant of
 * {@link Text}; {@code append}/{@code formatted}/{@code setStyle} mutate the wrapped 1.12.2
 * {@code ITextComponent} in place and return {@code this} for chaining.
 */
public final class MutableText extends Text {

    public MutableText(ITextComponent raw) {
        super(raw);
    }

    public MutableText append(Text other) {
        raw.appendSibling(other.raw());
        return this;
    }

    public MutableText append(String text) {
        raw.appendText(text);
        return this;
    }

    public MutableText setStyle(Style style) {
        raw.setStyle(style.raw());
        return this;
    }

    public MutableText formatted(TextFormatting formatting) {
        apply(formatting);
        return this;
    }

    public MutableText formatted(TextFormatting... formattings) {
        for (TextFormatting f : formattings) {
            apply(f);
        }
        return this;
    }

    private void apply(TextFormatting f) {
        net.minecraft.util.text.Style style = raw.getStyle();
        if (f == TextFormatting.RESET) {
            raw.setStyle(new net.minecraft.util.text.Style());
            return;
        }
        if (f.isColor()) {
            style.setColor(f);
            return;
        }
        switch (f) {
            case BOLD -> style.setBold(Boolean.TRUE);
            case ITALIC -> style.setItalic(Boolean.TRUE);
            case UNDERLINE -> style.setUnderlined(Boolean.TRUE);
            case STRIKETHROUGH -> style.setStrikethrough(Boolean.TRUE);
            case OBFUSCATED -> style.setObfuscated(Boolean.TRUE);
            default -> {
            }
        }
    }
}
