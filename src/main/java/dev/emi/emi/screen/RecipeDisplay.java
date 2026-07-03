package dev.emi.emi.screen;

import java.util.List;

import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiUtil;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.widget.TextWidget;
import dev.emi.emi.api.widget.TextWidget.Alignment;
import dev.emi.emi.runtime.EmiLog;
import shim.net.minecraft.text.Text;

/**
 * Ported from EMI 1.21, REDUCED for the P3 backport: all four recipe buttons
 * (fill / tree / default / screenshot) are GATED OFF and the dev-mode / decorator decoration
 * is stripped. The core path is just {@code recipe.addWidgets(widgets)}.
 */
public class RecipeDisplay {
	public static final int DISPLAY_PADDING = 8;
	public final EmiRecipe recipe;
	private final int width, height;
	public Throwable exception;

	public RecipeDisplay(EmiRecipe recipe) {
		this.recipe = recipe;
		width = recipe.getDisplayWidth();
		height = recipe.getDisplayHeight();
	}

	// Error display
	public RecipeDisplay(Throwable exception) {
		this.recipe = null;
		this.width = 128;
		this.height = 64;
		this.exception = exception;
	}

	public WidgetGroup getWidgets(int x, int y, int availableWidth, int availableHeight) {
		int wx = x + (availableWidth - width) / 2;
		wx = Math.max(x + getLeftWidth(), Math.min(x + availableWidth - width - getRightWidth(), wx));
		int wy = y;
		int wWidth = width;
		int wHeight = Math.min(availableHeight, height);
		WidgetGroup widgets = new WidgetGroup(recipe, wx, wy, wWidth, wHeight);
		if (recipe != null) {
			try {
				recipe.addWidgets(widgets);
			} catch (Throwable t) {
				EmiLog.error("Error constructing recipe widgets", t);
				widgets = new WidgetGroup(recipe, wx, wy, wWidth, wHeight);
				widgets.add(new TextWidget(EmiPort.ordered(EmiPort.translatable("emi.error.recipe.render")),
					wWidth / 2, wHeight / 2 - 5, 0xFF5555, true).horizontalAlign(Alignment.CENTER));
				if (exception != null) {
					List<Text> text = EmiUtil.getStackTrace(exception).stream()
						.map(s -> (Text) EmiPort.literal(s)).collect(java.util.stream.Collectors.toList());
					widgets.addTooltipText(text, 0, 0, wWidth, wHeight);
				}
			}
		} else {
			widgets.add(new TextWidget(EmiPort.ordered(EmiPort.translatable("emi.error.recipe.initialize")),
				wWidth / 2, wHeight / 2 - 5, 0xFF5555, true).horizontalAlign(Alignment.CENTER));
			if (exception != null) {
				List<Text> text = EmiUtil.getStackTrace(exception).stream()
					.map(s -> (Text) EmiPort.literal(s)).collect(java.util.stream.Collectors.toList());
				widgets.addTooltipText(text, 0, 0, wWidth, wHeight);
			}
		}
		return widgets;
	}

	public int getLeftWidth() {
		return 0;
	}

	public int getRightWidth() {
		return 0;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}
}
