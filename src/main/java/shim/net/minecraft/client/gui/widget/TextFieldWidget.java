package shim.net.minecraft.client.gui.widget;

import java.util.function.BiFunction;
import java.util.function.Consumer;

import net.minecraft.client.gui.GuiTextField;

import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.gui.Element;
import shim.net.minecraft.text.OrderedText;
import shim.net.minecraft.text.Text;

/**
 * Backport shim for {@code net.minecraft.client.gui.widget.TextFieldWidget}, subclassing 1.12.2's
 * {@code GuiTextField} and bridging the modern API EMI's search field uses onto the legacy one:
 * render→drawTextBox, keyPressed/charTyped→textboxKeyTyped, mouseClicked(double..)→mouseClicked(int..),
 * setChangedListener via a text-change watcher.
 *
 * <p>1.12.2 {@code GuiTextField} only exposes {@code x}/{@code y} (no public {@code width}/{@code height}),
 * so this shim mirrors {@code width}/{@code height} as fields (EMI reads {@code this.width}/{@code this.height}
 * directly in its render/hit-test code).
 *
 * <p>The modern {@code setRenderTextProvider} (search syntax-highlighting) is stored; on 1.12.2 the
 * legacy {@code drawTextBox} draws the field, so the highlight runs are computed but not visually
 * applied for v1 (compile-verified; visual highlight is a later polish pass).
 */
public class TextFieldWidget extends GuiTextField implements Element {
	private Consumer<String> changedListener;
	private String lastText = "";
	private String suggestion;
	protected BiFunction<String, Integer, OrderedText> renderTextProvider;
	// NOTE: 1.12.2 GuiTextField already exposes PUBLIC int width/height (set from the super ctor below),
	// and EMI reads this.width/this.height directly off them. Earlier this shim re-declared its own
	// width/height fields, which SHADOWED the vanilla ones: setWidth() updated only the shadow, so when the
	// search bar was widened, vanilla GuiTextField.mouseClicked (which re-hit-tests on the inherited fields)
	// saw a stale width and could clear focus on a click the shim's own isMouseOver counted as inside —
	// leaving the field "focused" per the shim but not per vanilla, so textboxKeyTyped wrote nothing. The
	// shadow fields are gone; setWidth now updates the single inherited vanilla width.

	public TextFieldWidget(TextRenderer textRenderer, int x, int y, int width, int height, Text text) {
		super(0, textRenderer.raw(), x, y, width, height);
	}

	public void setChangedListener(Consumer<String> listener) {
		this.changedListener = listener;
	}

	public void setMaxLength(int length) {
		setMaxStringLength(length);
	}

	/** Modern width setter → the inherited vanilla width field (kept in sync for hit-test/render). */
	public void setWidth(int width) {
		this.width = width;
	}

	/** Modern Element-ish "active" = focused and visible (EMI's hasFocusedTextField check). */
	public boolean isActive() {
		return getVisible() && isFocused();
	}

	public void setEditableColor(int color) {
		setTextColor(color);
	}

	/** Modern uneditable (disabled) text color. */
	public void setUneditableColor(int color) {
		setDisabledTextColour(color);
	}

	/** Modern "focus can be lost by clicking away". 1.12.2 calls this {@code setCanLoseFocus}. */
	public void setFocusUnlocked(boolean unlocked) {
		setCanLoseFocus(unlocked);
	}

	/** Modern editable toggle → legacy {@code setEnabled}. */
	public void setEditable(boolean editable) {
		setEnabled(editable);
	}

	public void setDrawsBackground(boolean draws) {
		setEnableBackgroundDrawing(draws);
	}

	public void setSuggestion(String suggestion) {
		this.suggestion = suggestion;
	}

	public String getSuggestion() {
		return suggestion;
	}

	/**
	 * Modern syntax-highlight hook: maps (visible substring, start index) → styled {@link OrderedText}.
	 * Stored for v1; the legacy {@code drawTextBox} renders the plain field (highlight not yet applied).
	 */
	public void setRenderTextProvider(BiFunction<String, Integer, OrderedText> provider) {
		this.renderTextProvider = provider;
	}

	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderWidget(context, mouseX, mouseY, delta);
	}

	/** Modern render entry EMI's EmiSearchWidget overrides and calls {@code super.renderWidget} from. */
	public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		drawTextBox();
	}

	public boolean isMouseOver(double mouseX, double mouseY) {
		return getVisible() && mouseX >= this.x && mouseY >= this.y
				&& mouseX < this.x + this.width && mouseY < this.y + this.height;
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return super.mouseClicked((int) mouseX, (int) mouseY, button);
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		// The modern keyPressed API is GLFW, but 1.12.2's GuiTextField.textboxKeyTyped switches on LWJGL2
		// codes for navigation (backspace/arrows/home/end/delete). Translate back at this boundary so the
		// field's editing keys work; codes with no legacy mapping (-1) are harmless no-ops in the switch.
		int lwjgl2KeyCode = shim.net.minecraft.client.util.InputUtil.glfwToLwjgl2(keyCode);
		boolean result = textboxKeyTyped((char) 0, lwjgl2KeyCode);
		fireChanged();
		return result;
	}

	public boolean charTyped(char chr, int modifiers) {
		boolean result = textboxKeyTyped(chr, 0);
		fireChanged();
		return result;
	}

	@Override
	public void setFocused(boolean focused) {
		super.setFocused(focused);
	}

	private void fireChanged() {
		String text = getText();
		if (!text.equals(lastText)) {
			lastText = text;
			if (changedListener != null) {
				changedListener.accept(text);
			}
		}
	}
}
