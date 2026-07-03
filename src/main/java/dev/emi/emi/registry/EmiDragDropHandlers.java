package dev.emi.emi.registry;

import net.minecraft.client.gui.GuiScreen;

import dev.emi.emi.api.stack.EmiIngredient;
import shim.net.minecraft.client.gui.DrawContext;

/**
 * v1 STUB. The real version dispatches drag/drop of EMI ingredients onto registered handlers. v1 is a
 * no-op (no drag/drop targets).
 */
public class EmiDragDropHandlers {

	public static void render(GuiScreen screen, EmiIngredient ingredient, DrawContext context, int x, int y, float delta) {
	}

	public static boolean dropStack(GuiScreen screen, EmiIngredient stack, int x, int y) {
		return false;
	}
}
