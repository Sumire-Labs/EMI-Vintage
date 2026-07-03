package dev.emi.emi.screen.tooltip;

import org.joml.Matrix4f;

import dev.emi.emi.EmiPort;
import dev.emi.emi.runtime.EmiDrawContext;
import shim.net.minecraft.client.MinecraftClient;
import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.gui.tooltip.TooltipComponent;
import shim.net.minecraft.client.render.VertexConsumerProvider;
import shim.net.minecraft.client.render.item.ItemRenderer;
import shim.net.minecraft.text.Text;

public interface EmiTooltipComponent extends TooltipComponent {

	default void drawTooltip(EmiDrawContext context, TooltipRenderData tooltip) {
	}

	default void drawTooltipText(TextRenderData text) {
	}

	@Override
	default void drawItems(TextRenderer textRenderer, int x, int y, DrawContext raw) {
		EmiDrawContext context = EmiDrawContext.wrap(raw);
		context.push();
		context.matrices().translate(x, y, 0);
		MinecraftClient client = MinecraftClient.getInstance();
		drawTooltip(context, new TooltipRenderData(textRenderer, client.getItemRenderer(), x, y));
		context.pop();
	}

	@Override
	default void drawText(TextRenderer textRenderer, int x, int y, Matrix4f matrix, VertexConsumerProvider.Immediate vertexConsumers) {
		drawTooltipText(new TextRenderData(textRenderer, x, y, matrix, vertexConsumers));
	}

	public static class TextRenderData {
		private final Matrix4f matrix;
		private final VertexConsumerProvider.Immediate vertexConsumers;
		public final TextRenderer renderer;
		public final int x, y;

		public TextRenderData(TextRenderer renderer, int x, int y, Matrix4f matrix, VertexConsumerProvider.Immediate vertexConsumers) {
			this.renderer = renderer;
			this.x = x;
			this.y = y;
			this.matrix = matrix;
			this.vertexConsumers = vertexConsumers;
		}

		public void draw(String text, int x, int y, int color, boolean shadow) {
			draw(EmiPort.literal(text), x, y, color, shadow);
		}

		public void draw(Text text, int x, int y, int color, boolean shadow) {
			// v1 (D11): drop the modern matrix/vertexConsumers/layer/light args — 1.12.2 GUI text is immediate-mode.
			renderer.draw(text, x + this.x, y + this.y, color, shadow);
		}
	}

	public static class TooltipRenderData {
		public final TextRenderer text;
		public final ItemRenderer item;
		public final int x, y;

		public TooltipRenderData(TextRenderer text, ItemRenderer item, int x, int y) {
			this.text = text;
			this.item = item;
			this.x = x;
			this.y = y;
		}
	}
}
