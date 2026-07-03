package shim.net.minecraft.client.gui.widget;

import net.minecraft.client.Minecraft;

import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.gui.Element;
import shim.net.minecraft.text.Text;

/**
 * Backport shim for {@code net.minecraft.client.gui.widget.ButtonWidget}. Vanilla 1.12.2 has the very
 * different {@code GuiButton}; EMI's button cluster (SizedButtonWidget / SidebarButtonWidget /
 * ResolutionButtonWidget) instead wants the modern callback-based widget: a {@code PressAction}
 * functional interface, {@link #onPress()}, a {@link #renderWidget(DrawContext, int, int, float)} hook,
 * public {@code x/y/width/height/active/visible} fields, and modern {@code isMouseOver(double,double)} /
 * {@code mouseClicked(double,double,int)} signatures.
 *
 * <p>This subclasses the vanilla {@code GuiButton} so it can still be registered, but EMI never goes
 * through the legacy {@code drawButton}/{@code mousePressed} path — it drives {@code renderWidget} and
 * {@code onPress} directly (the EmiContainerMixin / EMI screens forward to these).
 */
public class ButtonWidget extends net.minecraft.client.gui.GuiButton implements Element {

	/** Modern button callback. */
	@FunctionalInterface
	public interface PressAction {
		void onPress(ButtonWidget button);
	}

	/** Modern narration supplier (no narration on 1.12.2 — stored, never read). */
	@FunctionalInterface
	public interface NarrationSupplier {
		Text createNarration(java.util.function.Supplier<Text> textSupplier);
	}

	protected final PressAction onPress;
	protected final NarrationSupplier narrationSupplier;
	protected Text message;
	/** Modern widgets use {@code active}; 1.12.2 {@code GuiButton} uses {@code enabled}. */
	public boolean active = true;

	public ButtonWidget(int x, int y, int width, int height, Text message, PressAction onPress) {
		this(x, y, width, height, message, onPress, supplier -> supplier.get());
	}

	public ButtonWidget(int x, int y, int width, int height, Text message, PressAction onPress, NarrationSupplier narrationSupplier) {
		super(0, x, y, width, height, "");
		this.message = message;
		this.onPress = onPress;
		this.narrationSupplier = narrationSupplier;
	}

	public void onPress() {
		if (onPress != null) {
			onPress.onPress(this);
		}
	}

	public Text getMessage() {
		return message;
	}

	public void setMessage(Text message) {
		this.message = message;
	}

	public boolean isHovered() {
		return this.hovered;
	}

	public boolean isMouseOver(double mouseX, double mouseY) {
		return this.visible && mouseX >= this.x && mouseY >= this.y
				&& mouseX < this.x + this.width && mouseY < this.y + this.height;
	}

	public boolean isMouseOver(int mouseX, int mouseY) {
		return isMouseOver((double) mouseX, (double) mouseY);
	}

	/** Modern render entry. EMI overrides {@link #renderWidget} for custom textures. */
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		if (!this.visible) {
			return;
		}
		this.hovered = isMouseOver(mouseX, mouseY);
		renderWidget(context, mouseX, mouseY, delta);
	}

	/** GL-bound draw hook; default no-op (EMI's subclasses always override). */
	public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
	}

	/** Modern mouse entry; routes a left-click over the button to {@link #onPress()}. */
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (this.active && this.visible && button == 0 && isMouseOver(mouseX, mouseY)) {
			onPress();
			return true;
		}
		return false;
	}

	// ---- legacy GuiButton bridge: keep the vanilla draw/press path delegating to the modern hooks ----
	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
		render(new DrawContext(), mouseX, mouseY, partialTicks);
	}

	@Override
	public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
		return this.active && this.visible && isMouseOver(mouseX, mouseY);
	}
}
