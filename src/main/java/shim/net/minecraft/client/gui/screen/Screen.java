package shim.net.minecraft.client.gui.screen;

import java.util.List;

import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import shim.net.minecraft.client.MinecraftClient;
import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.gui.Element;
import shim.net.minecraft.text.Text;

/**
 * Backport shim for {@code net.minecraft.client.gui.screen.Screen}, the modern GUI base class EMI's
 * screens extend. It IS a 1.12.2 {@code GuiScreen} (so the game can display it) and bridges the legacy
 * lifecycle to the modern one EMI overrides:
 * <ul>
 *   <li>{@code initGui()} → {@link #init()}</li>
 *   <li>{@code drawScreen(int,int,float)} → {@link #render(DrawContext,int,int,float)} (fresh DrawContext)</li>
 *   <li>{@code mouseClicked(int,int,int)} → {@link #mouseClicked(double,double,int)}</li>
 *   <li>{@code keyTyped(char,int)} → {@link #keyPressed(int,int,int)} / {@link #charTyped(char,int)}</li>
 * </ul>
 * Also keeps the static modifier-key helpers used by EMI's input layer.
 */
public class Screen extends GuiScreen {
	protected MinecraftClient client;
	protected TextRenderer textRenderer;
	protected Text title;
	protected final List<Element> children = Lists.newArrayList();

	protected Screen(Text title) {
		this.title = title;
	}

	public Text getTitle() {
		return title;
	}

	public List<? extends Element> children() {
		return children;
	}

	protected <T extends Element> T addDrawableChild(T child) {
		children.add(child);
		return child;
	}

	protected <T extends Element> T addSelectableChild(T child) {
		children.add(child);
		return child;
	}

	public void clearChildren() {
		children.clear();
	}

	// ---- modern lifecycle (EMI overrides these) ----
	protected void init() {
	}

	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return false;
	}

	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		return false;
	}

	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		return false;
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	public boolean charTyped(char chr, int modifiers) {
		return false;
	}

	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		this.drawDefaultBackground();
	}

	public void close() {
		Minecraft.getMinecraft().displayGuiScreen(null);
	}

	public boolean shouldPause() {
		return true;
	}

	public void tick() {
	}

	// ---- static modifier helpers (used by EMI's input layer) ----
	public static boolean hasControlDown() {
		return GuiScreen.isCtrlKeyDown();
	}

	public static boolean hasShiftDown() {
		return GuiScreen.isShiftKeyDown();
	}

	public static boolean hasAltDown() {
		return GuiScreen.isAltKeyDown();
	}

	// ---- legacy GuiScreen lifecycle → modern bridge ----
	@Override
	public void initGui() {
		this.client = MinecraftClient.getInstance();
		this.textRenderer = this.client.textRenderer;
		super.initGui();
		this.init();
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		DrawContext context = new DrawContext();
		this.render(context, mouseX, mouseY, partialTicks);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		try {
			super.mouseClicked(mouseX, mouseY, mouseButton);
		} catch (Exception ignored) {
		}
		this.mouseClicked((double) mouseX, (double) mouseY, mouseButton);
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		super.mouseReleased(mouseX, mouseY, state);
		this.mouseReleased((double) mouseX, (double) mouseY, state);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		try {
			super.keyTyped(typedChar, keyCode);
		} catch (Exception ignored) {
		}
		this.keyPressed(keyCode, 0, 0);
		this.charTyped(typedChar, 0);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return this.shouldPause();
	}

	@Override
	public void updateScreen() {
		this.tick();
	}
}
