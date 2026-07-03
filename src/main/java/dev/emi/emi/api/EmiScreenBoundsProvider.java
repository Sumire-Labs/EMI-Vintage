package dev.emi.emi.api;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import dev.emi.emi.api.widget.Bounds;
import net.minecraft.client.gui.GuiScreen;

/**
 * NOTE (1.12.2 dual-Screen rule): EMI's {@code Screen} bound here means "any screen" (the type of
 * {@code currentScreen}), which on 1.12.2 is {@code GuiScreen} — NOT the shim {@code Screen} that
 * EMI's own screens extend.
 */
@ApiStatus.Experimental
public interface EmiScreenBoundsProvider<T extends GuiScreen> {

	/**
	 * Provides the bounds for a given screen.
	 * Return null or Bounds.EMPTY if this provider does not handle the screen.
	 *
	 * @param screen The screen to get bounds for
	 * @return The bounds for the screen, or null if not handled
	 */
	@Nullable
	Bounds getBounds(T screen);
}
