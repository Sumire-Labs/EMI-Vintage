package shim.net.minecraft.client.gui.tooltip;

import org.joml.Matrix4f;

import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.render.VertexConsumerProvider;
import shim.net.minecraft.text.OrderedText;

/**
 * Backport shim for {@code net.minecraft.client.gui.tooltip.OrderedTextTooltipComponent} — a single
 * line of text. EMI's {@code EmiTextTooltipWrapper} extends this; its {@code text} is exposed directly
 * (the vanilla version's private field + accessor mixin are not needed under the shim).
 */
public class OrderedTextTooltipComponent implements TooltipComponent {
    private final OrderedText text;

    public OrderedTextTooltipComponent(OrderedText text) {
        this.text = text;
    }

    public OrderedText getText() {
        return text;
    }

    @Override
    public int getHeight() {
        return 10;
    }

    @Override
    public int getWidth(TextRenderer textRenderer) {
        return textRenderer.getWidth(text);
    }

    @Override
    public void drawText(TextRenderer textRenderer, int x, int y, Matrix4f matrix,
                         VertexConsumerProvider.Immediate vertexConsumers) {
        textRenderer.draw(text, x, y, -1, true);
    }
}
