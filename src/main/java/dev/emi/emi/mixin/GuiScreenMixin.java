package dev.emi.emi.mixin;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.emi.emi.screen.EmiScreenManager;
import dev.emi.emi.screen.RecipeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

/**
 * Restores EMI's mouse-wheel pagination, dropped in the port (1.21 read the wheel in {@code MouseMixin.
 * onMouseScroll}; 1.12.2 has no {@code mouseScrolled(double)} — the wheel is delivered through
 * {@link GuiScreen#handleMouseInput()} via {@link Mouse#getEventDWheel()}).
 *
 * <p>This targets {@code GuiScreen} (not {@code GuiContainer}) because {@code handleMouseInput} is only
 * declared on {@code GuiScreen}; Mixin cannot inject an inherited method through a subclass target. It is
 * guarded to act ONLY on EMI's two overlay hosts — the vanilla {@code GuiContainer} inventory overlay and
 * the EMI {@code RecipeScreen} (itself a shim {@code Screen} → {@code GuiScreen}) — so all other screens
 * are untouched.
 *
 * <p>{@code getEventDWheel()} returns +120 per notch up / -120 down; EMI's {@code mouseScrolled} expects
 * +1 for scroll-up (matching 1.21's {@code signum(vertical)}), so we pass the sign of the wheel delta.
 */
@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

	@Shadow
	public Minecraft mc;
	@Shadow
	public int width;
	@Shadow
	public int height;

	@Inject(method = "handleMouseInput", at = @At("HEAD"))
	private void emi$handleMouseInput(CallbackInfo ci) {
		int dwheel = Mouse.getEventDWheel();
		if (dwheel == 0) {
			return;
		}
		GuiScreen self = (GuiScreen) (Object) this;
		boolean isRecipe = self instanceof RecipeScreen;
		if (!isRecipe && !(self instanceof GuiContainer)) {
			return;
		}
		// Mirror vanilla GuiScreen.handleMouseInput's event-coordinate scaling.
		int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
		int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
		int amount = Integer.signum(dwheel);
		try {
			if (isRecipe) {
				((RecipeScreen) self).mouseScrolled(mouseX, mouseY, 0, amount);
			} else {
				EmiScreenManager.mouseScrolled(mouseX, mouseY, amount);
			}
		} catch (Exception ignored) {
			// Scroll is best-effort; never let it break vanilla input handling.
		}
	}
}
