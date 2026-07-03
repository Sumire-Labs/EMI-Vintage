package dev.emi.emi.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.emi.emi.EmiPort;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.util.InputUtil;

/**
 * Hosts EMI's searchable item-panel overlay on the vanilla 1.12.2 {@code GuiContainer} (which IS the
 * modern HandledScreen, per R1). Collapses EMI's four 1.21 client mixins (Screen / HandledScreen /
 * Keyboard / Mouse) into one, since on 1.12.2 a single {@code GuiContainer} owns {@code initGui} +
 * {@code drawScreen} + {@code keyTyped} + {@code mouseClicked}/{@code mouseReleased}.
 *
 * <p>See docs/SCREEN_BLOB_PLAN.md §5. Refmap is auto-generated from MCP names by Unimined mixinRemap.
 */
@Mixin(GuiContainer.class)
public abstract class EmiContainerMixin {

	/** Mirrors EMI's ScreenMixin.init RETURN → register the overlay widgets. */
	@Inject(method = "initGui", at = @At("TAIL"))
	private void emi$initGui(CallbackInfo ci) {
		EmiScreenManager.addWidgets((GuiScreen) (Object) this);
	}

	/** Mirrors EMI's HandledScreen background + foreground passes → draw the overlay + tooltips. */
	@Inject(method = "drawScreen", at = @At("TAIL"))
	private void emi$drawScreen(int mouseX, int mouseY, float delta, CallbackInfo ci) {
		EmiDrawContext context = EmiDrawContext.wrap(new DrawContext());
		context.push();
		// At drawScreen TAIL the GL modelview is already back at raw screen-space origin (vanilla 1.12.2
		// GuiContainer pops its foreground-layer translate before returning) and this DrawContext is a
		// fresh identity matrix — exactly the coordinate space EMI's edge-anchored widgets expect. So NO
		// counter-translate: an earlier (-guiLeft,-guiTop) translate here wrongly shifted the whole overlay.
		EmiPort.setPositionTexShader();
		EmiScreenManager.drawBackground(context, mouseX, mouseY, delta);
		EmiScreenManager.render(context, mouseX, mouseY, delta);
		EmiScreenManager.drawForeground(context, mouseX, mouseY, delta);
		context.pop();
	}

	/**
	 * 1.12.2 delivers char + key code in one callback (EMI split this across Keyboard onKey + onChar).
	 *
	 * <p>EMI 1.21 keeps these on two separate GLFW callbacks: {@code Keyboard.onKey} runs EMI's bind
	 * handling, {@code Keyboard.onChar} feeds {@code search.charTyped} UNCONDITIONALLY. The earlier merge
	 * here lost that split — it ran {@code EmiScreenManager.keyPressed} first and {@code return}ed on its
	 * {@code true}, but {@code keyPressed} returns {@code true} whenever {@code search.isActive()} (focused
	 * + visible), so every keystroke was swallowed before {@code charTyped} and the search bar accepted no
	 * input. FIX: when the search field is focused, route the key to the field FIRST — navigation keys via
	 * {@code search.keyPressed} (backspace/arrows/enter/escape/focus/clear binds), then the printable char
	 * via {@code search.charTyped} — and DON'T fall through to EMI bind handling (so a letter that matches
	 * a bind like R/U types into the field instead of triggering the bind). Only when the field is NOT
	 * focused does {@code EmiScreenManager.keyPressed} get to run EMI's binds.
	 */
	@Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
	private void emi$keyTyped(char typedChar, int keyCode, CallbackInfo ci) {
		// 1.12.2 keyTyped delivers an LWJGL2 keycode (R=19); EMI's binds are GLFW (R=82). Translate
		// at this single boundary so EmiBind.matchesKey compares the same namespace (else nothing fires).
		int glfwKeyCode = InputUtil.lwjgl2ToGlfw(keyCode);
		// Search focused → it owns the keystroke. keyPressed handles navigation (backspace/arrows/enter/
		// escape/focus/clear); charTyped writes the printable char into the field.
		if (EmiScreenManager.search.isFocused()) {
			EmiScreenManager.search.keyPressed(glfwKeyCode, 0, 0);
			if (typedChar != 0) {
				EmiScreenManager.search.charTyped(typedChar, 0);
			}
			ci.cancel();
			return;
		}
		// Search not focused → normal EMI bind handling (recipe/uses/focus-search/etc.).
		if (EmiScreenManager.keyPressed(glfwKeyCode, 0, 0)) {
			ci.cancel();
		}
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void emi$mouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
		if (EmiScreenManager.mouseClicked(mouseX, mouseY, button)) {
			ci.cancel();
		}
	}

	@Inject(method = "mouseReleased", at = @At("HEAD"))
	private void emi$mouseReleased(int mouseX, int mouseY, int button, CallbackInfo ci) {
		EmiScreenManager.mouseReleased(mouseX, mouseY, button);
	}
}
