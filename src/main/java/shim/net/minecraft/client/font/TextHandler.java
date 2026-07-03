package shim.net.minecraft.client.font;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import shim.net.minecraft.text.StringVisitable;
import shim.net.minecraft.text.Style;

/**
 * Backport shim for {@code net.minecraft.client.font.TextHandler}. EMI uses it to word-wrap config
 * help text. Backed by 1.12.2 {@code FontRenderer.listFormattedStringToWidth}; the {@code WidthRetriever}
 * EMI passes is unused here (the legacy FontRenderer measures internally).
 */
public class TextHandler {

    public interface WidthRetriever {
        float getWidth(int codePoint, Style style);
    }

    private final WidthRetriever widthRetriever;

    public TextHandler(WidthRetriever widthRetriever) {
        this.widthRetriever = widthRetriever;
    }

    public List<StringVisitable> wrapLines(String text, int maxWidth, Style style) {
        List<StringVisitable> result = new ArrayList<>();
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        if (fr != null) {
            for (String line : fr.listFormattedStringToWidth(text, maxWidth)) {
                result.add(StringVisitable.plain(line));
            }
        } else {
            result.add(StringVisitable.plain(text));
        }
        return result;
    }
}
