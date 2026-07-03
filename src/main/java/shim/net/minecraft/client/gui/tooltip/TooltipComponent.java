package shim.net.minecraft.client.gui.tooltip;

import org.joml.Matrix4f;

import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.render.VertexConsumerProvider;
import shim.net.minecraft.item.tooltip.TooltipData;
import shim.net.minecraft.text.OrderedText;
import shim.net.minecraft.text.Text;

/**
 * Backport shim for {@code net.minecraft.client.gui.tooltip.TooltipComponent} — the modern rich
 * tooltip element. EMI's {@code EmiTooltipComponent} extends this and overrides {@link #drawItems}/
 * {@link #drawText}; concrete EMI components implement {@link #getHeight()}/{@link #getWidth}.
 *
 * <p>{@code getHeight()} takes no args (matches Yarn 1.21); {@code getWidth(TextRenderer)} does.
 */
public interface TooltipComponent {

    static TooltipComponent of(OrderedText text) {
        return new OrderedTextTooltipComponent(text);
    }

    static TooltipComponent of(Text text) {
        return new OrderedTextTooltipComponent(text.asOrderedText());
    }

    static TooltipComponent of(TooltipData data) {
        // No 1.12.2 custom-tooltip-data registry; render nothing for unknown data.
        return new OrderedTextTooltipComponent(Text.literal("").asOrderedText());
    }

    int getHeight();

    int getWidth(TextRenderer textRenderer);

    default void drawText(TextRenderer textRenderer, int x, int y, Matrix4f matrix,
                          VertexConsumerProvider.Immediate vertexConsumers) {
    }

    default void drawItems(TextRenderer textRenderer, int x, int y, DrawContext context) {
    }
}
