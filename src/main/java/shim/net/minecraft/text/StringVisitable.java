package shim.net.minecraft.text;

/**
 * Backport shim for {@code net.minecraft.text.StringVisitable}. Minimal v1 surface — EMI's config
 * text-wrapping consumes the {@link #getString()} of each wrapped line. The modern {@code visit(...)}
 * styled-visitor API is added when the JEMI/info-recipe path needs it.
 */
public interface StringVisitable {
    String getString();

    static StringVisitable plain(String string) {
        return () -> string;
    }
}
