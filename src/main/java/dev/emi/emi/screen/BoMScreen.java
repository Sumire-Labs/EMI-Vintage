package dev.emi.emi.screen;

import dev.emi.emi.EmiPort;
import net.minecraft.client.gui.inventory.GuiContainer;

/**
 * v1 STUB. EMI's real BoMScreen renders the recipe-tree (bill of materials) view. v1 keeps only the
 * {@code old} inventory screen the facade reads. Extends the shim {@code Screen} (a 1.12.2 GuiScreen).
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class BoMScreen extends shim.net.minecraft.client.gui.screen.Screen {
	public GuiContainer old;

	public BoMScreen(GuiContainer old) {
		super(EmiPort.translatable("screen.emi.recipe_tree"));
		this.old = old;
	}
}
