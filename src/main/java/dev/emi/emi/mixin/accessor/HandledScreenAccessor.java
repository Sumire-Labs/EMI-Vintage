package dev.emi.emi.mixin.accessor;

import net.minecraft.client.gui.inventory.GuiContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes 1.12.2 {@code GuiContainer}'s protected layout fields ({@code guiLeft}/{@code guiTop}/
 * {@code xSize}/{@code ySize}) under the modern {@code HandledScreen} accessor names EMI uses. The
 * vanilla 1.12.2 GuiContainer IS the modern HandledScreen, so EMI's {@code (HandledScreenAccessor) hs}
 * cast targets it directly.
 */
@Mixin(GuiContainer.class)
public interface HandledScreenAccessor {
	@Accessor("guiLeft")
	int getX();

	@Accessor("guiTop")
	int getY();

	@Accessor("xSize")
	int getBackgroundWidth();

	@Accessor("ySize")
	int getBackgroundHeight();
}
