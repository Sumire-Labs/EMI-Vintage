package shim.net.minecraft.client.font;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import org.joml.Matrix4f;

import shim.net.minecraft.client.render.VertexConsumerProvider;
import shim.net.minecraft.text.OrderedText;
import shim.net.minecraft.text.Text;

/**
 * Backport shim for {@code net.minecraft.client.font.TextRenderer}, wrapping 1.12.2's
 * {@code net.minecraft.client.gui.FontRenderer}. EMI reaches this via {@code MinecraftClient.textRenderer}.
 *
 * <p>The modern matrix/VertexConsumer draw overloads collapse to legacy immediate-mode
 * {@code FontRenderer.drawString} (the matrix/light/layer args don't apply to 1.12.2 GUI text).
 */
public class TextRenderer {

    /** Mirror of {@code TextRenderer.TextLayerType}; only {@link #NORMAL} is meaningful on 1.12.2. */
    public enum TextLayerType {
        NORMAL,
        SEE_THROUGH,
        POLYGON_OFFSET
    }

    public final int fontHeight;
    private final FontRenderer fr;

    public TextRenderer(FontRenderer fr) {
        this.fr = fr;
        this.fontHeight = fr.FONT_HEIGHT;
    }

    public FontRenderer raw() {
        return fr;
    }

    public int getWidth(Text text) {
        return fr.getStringWidth(text.getString());
    }

    public int getWidth(OrderedText text) {
        return fr.getStringWidth(text.getString());
    }

    public int getWidth(String text) {
        return fr.getStringWidth(text);
    }

    public List<String> wrapLines(String text, int width) {
        return fr.listFormattedStringToWidth(text, width);
    }

    /** Modern {@code trimToWidth} → 1.12.2 {@code FontRenderer.trimStringToWidth}. */
    public String trimToWidth(String text, int width) {
        return fr.trimStringToWidth(text, width);
    }

    public int draw(String text, float x, float y, int color, boolean shadow) {
        return fr.drawString(text, x, y, color, shadow);
    }

    public int draw(Text text, float x, float y, int color, boolean shadow) {
        return fr.drawString(text.getString(), x, y, color, shadow);
    }

    public int draw(OrderedText text, float x, float y, int color, boolean shadow) {
        return fr.drawString(text.getString(), x, y, color, shadow);
    }

    /**
     * The full modern overload EMI's tooltip text renderer calls. The matrix/vertexConsumers/layer/
     * background/light arguments have no 1.12.2 GUI-text analogue and are ignored; text is drawn
     * immediately.
     */
    public int draw(Text text, float x, float y, int color, boolean shadow, Matrix4f matrix,
                    VertexConsumerProvider.Immediate vertexConsumers, TextLayerType layerType,
                    int backgroundColor, int light) {
        return fr.drawString(text.getString(), x, y, color, shadow);
    }
}
