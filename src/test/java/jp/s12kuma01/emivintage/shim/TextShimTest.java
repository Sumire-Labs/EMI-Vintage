package jp.s12kuma01.emivintage.shim;

import net.minecraft.util.text.TextFormatting;
import org.junit.jupiter.api.Test;
import shim.net.minecraft.text.MutableText;
import shim.net.minecraft.text.Text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validates the {@code shim.net.minecraft.text.*} layer over 1.12.2 {@code ITextComponent}: literal
 * construction, sibling/string append, {@code formatted(...)} -> vanilla Style, and the
 * {@code HashMap}-key equality contract EMI relies on.
 */
public class TextShimTest {

    @Test
    void literalRoundTrips() {
        assertEquals("Diamond", Text.literal("Diamond").getString());
    }

    @Test
    void appendConcatenates() {
        assertEquals("ab", Text.literal("a").append(Text.literal("b")).getString());
        assertEquals("xy", Text.literal("x").append("y").getString());
    }

    @Test
    void formattedAppliesVanillaStyle() {
        MutableText colored = Text.literal("hot").formatted(TextFormatting.RED);
        assertEquals(TextFormatting.RED, colored.getStyle().raw().getColor());

        MutableText bold = Text.literal("strong").formatted(TextFormatting.BOLD);
        assertTrue(bold.getStyle().raw().getBold());

        MutableText both = Text.literal("z").formatted(TextFormatting.BLUE, TextFormatting.ITALIC);
        assertEquals(TextFormatting.BLUE, both.getStyle().raw().getColor());
        assertTrue(both.getStyle().raw().getItalic());
    }

    @Test
    void equalityIsValueBasedForMapKeys() {
        assertEquals(Text.literal("same"), Text.literal("same"));
        assertEquals(Text.literal("same").hashCode(), Text.literal("same").hashCode());
        assertNotEquals(Text.literal("a"), Text.literal("b"));
    }

    @Test
    void translatableFallsBackToKeyWithoutCrash() {
        // No language is loaded in unit tests; an unknown key must round-trip to itself (no exception).
        assertEquals("emi.vintage.nonexistent.key", Text.translatable("emi.vintage.nonexistent.key").getString());
    }
}
