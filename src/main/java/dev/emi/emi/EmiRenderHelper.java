package dev.emi.emi;

import java.text.DecimalFormat;
import java.util.List;

import org.joml.Matrix4f;

import shim.com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiScreen;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.runtime.EmiDrawContext;
import shim.net.minecraft.client.MinecraftClient;
import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.gui.tooltip.TooltipComponent;
import shim.net.minecraft.text.Style;
import shim.net.minecraft.text.Text;
import shim.net.minecraft.util.Identifier;

/**
 * v1 partial reimplementation (ENHANCED for the SCREEN BLOB). Provides the texture-atlas ids, the
 * slot-count label, the slot highlight, the page/EMI text, the nine-patch + scroll bar, and a REDUCED
 * tooltip-box renderer the overlay/panels need. EMI's full upstream version pulls a 1.15+ render cone
 * (Sprite/BufferBuilder batching, {@code DrawContextAccessor.invokeDrawTooltip}, {@code HoveredTooltipPositioner})
 * — here the tooltip is laid out directly over {@code GuiScreen.width/height} (R2: the panel passes the
 * real {@code GuiScreen}). All GL-bound; visual needs runClient. The decorative ingredient/tag/remainder/
 * catalyst overlays remain no-ops for now.
 */
public class EmiRenderHelper {
	public static final DecimalFormat TEXT_FORMAT = new DecimalFormat("#,###.##");
	public static final Text EMPTY_TEXT = EmiPort.literal("");
	public static final Identifier WIDGETS = EmiPort.id("emi", "textures/gui/widgets.png");
	public static final Identifier BUTTONS = EmiPort.id("emi", "textures/gui/buttons.png");
	public static final Identifier BACKGROUND = EmiPort.id("emi", "textures/gui/background.png");
	public static final Identifier GRID = EmiPort.id("emi", "textures/gui/grid.png");
	public static final Identifier DASH = EmiPort.id("emi", "textures/gui/dash.png");
	public static final Identifier CONFIG = EmiPort.id("emi", "textures/gui/config.png");
	public static final Identifier PIECES = EmiPort.id("emi", "textures/gui/pieces.png");

	public static void drawNinePatch(EmiDrawContext context, Identifier texture, int x, int y, int w, int h, int u, int v, int cornerLength, int centerLength) {
		int cor = cornerLength;
		int cen = centerLength;
		int corcen = cor + cen;
		int innerWidth = w - cornerLength * 2;
		int innerHeight = h - cornerLength * 2;
		int coriw = cor + innerWidth;
		int corih = cor + innerHeight;
		// TL
		context.drawTexture(texture, x,         y,         cor,        cor,         u,          v,          cor, cor, 256, 256);
		// T
		context.drawTexture(texture, x + cor,   y,         innerWidth, cor,         u + cor,    v,          cen, cor, 256, 256);
		// TR
		context.drawTexture(texture, x + coriw, y,         cor,        cor,         u + corcen, v,          cor, cor, 256, 256);
		// L
		context.drawTexture(texture, x,         y + cor,   cor,        innerHeight, u,          v + cor,    cor, cen, 256, 256);
		// C
		context.drawTexture(texture, x + cor,   y + cor,   innerWidth, innerHeight, u + cor,    v + cor,    cen, cen, 256, 256);
		// R
		context.drawTexture(texture, x + coriw, y + cor,   cor,        innerHeight, u + corcen, v + cor,    cor, cen, 256, 256);
		// BL
		context.drawTexture(texture, x,         y + corih, cor,        cor,         u,          v + corcen, cor, cor, 256, 256);
		// B
		context.drawTexture(texture, x + cor,   y + corih, innerWidth, cor,         u + cor,    v + corcen, cen, cor, 256, 256);
		// BR
		context.drawTexture(texture, x + coriw, y + corih, cor,        cor,         u + corcen, v + corcen, cor, cor, 256, 256);
	}

	public static void drawScroll(EmiDrawContext context, int x, int y, int width, int height, int progress, int total, int color) {
		if (total <= 1) {
			return;
		}
		int start = x + width * progress / total;
		int end = start + Math.max(width / total, 1);
		if (progress == total - 1) {
			end = x + width;
			start = end - Math.max(width / total, 1);
		}
		context.fill(start, y, end - start, height, color);
	}

	public static Text getEmiText() {
		return
			EmiPort.append(
				EmiPort.append(
					EmiPort.literal("E", Style.EMPTY.withColor(0xeb7bfc)),
					EmiPort.literal("M", Style.EMPTY.withColor(0x7bfca2))),
				EmiPort.literal("I", Style.EMPTY.withColor(0x7bebfc)));
	}

	public static Text getPageText(int page, int total, int maxWidth) {
		TextRenderer tr = MinecraftClient.getInstance().textRenderer;
		Text text = EmiPort.translatable("emi.page", page, total);
		if (tr.getWidth(text) > maxWidth) {
			text = EmiPort.translatable("emi.page.short", page, total);
			if (tr.getWidth(text) > maxWidth) {
				text = EmiPort.literal("" + page);
				if (tr.getWidth(text) > maxWidth) {
					text = EmiPort.literal("");
				}
			}
		}
		return text;
	}

	// ---- tooltips (reduced box layout over the real GuiScreen) ----

	public static void drawLeftTooltip(GuiScreen screen, EmiDrawContext context, List<TooltipComponent> components, int x, int y) {
		drawTooltip(screen, context, components, x, y, true);
	}

	public static void drawTooltip(GuiScreen screen, EmiDrawContext context, List<TooltipComponent> components, int x, int y) {
		drawTooltip(screen, context, components, x, y, false);
	}

	private static void drawTooltip(GuiScreen screen, EmiDrawContext context, List<TooltipComponent> components, int x, int y, boolean left) {
		if (components == null || components.isEmpty()) {
			return;
		}
		TextRenderer tr = MinecraftClient.getInstance().textRenderer;
		int width = 0;
		int height = 0;
		for (TooltipComponent comp : components) {
			width = Math.max(width, comp.getWidth(tr));
			height += comp.getHeight();
		}
		int px = x + 12;
		int py = Math.max(16, y) - 12;
		if (left) {
			px = Math.max(x - 24 - width, 4);
		} else if (px + width + 3 > screen.width) {
			px = screen.width - width - 3;
		}
		if (py + height + 3 > screen.height) {
			py = screen.height - height - 3;
		}
		context.push();
		context.matrices().translate(0, 0, 400);
		// IMPORTANT (backport z-fix): the box below is drawn through context.fill, which uploads this
		// matrix's z=400 translate to the GL modelview (DrawContext.fill -> applyMatrices). The text,
		// however, is drawn by comp.drawText -> FontRenderer.drawString in raw immediate mode and does
		// NOT see the matrix (it lands at GL z=0). The original code then called enableDepthTest(), so the
		// box (z=400, nearer the viewer) occluded the text (z=0) -> the dark box drew OVER the lore and it
		// looked like "text not shown / box misaligned". Vanilla GuiScreen.drawHoveringText avoids this by
		// drawing box + text at the same zLevel in painter's order. We mirror that here: keep depth test
		// OFF so the box (first) and text (second) compose by draw order, text always on top.
		context.disableDepthTest();
		// Vanilla tooltip dark-purple fill (0xF0100010) plus a 1px border frame, so the box clearly frames
		// the text (mirrors drawHoveringText's 8px-padded background + bordered look). EmiDrawContext only
		// exposes flat fill (no fillGradient), so the border is a solid mid-purple rather than a gradient.
		int bg = 0xF0100010;
		int border = 0x505000FF;
		int bs = 4;
		int bx1 = px - bs;
		int by1 = py - bs;
		int bw = width + bs * 2;
		int bh = height + bs * 2;
		int bx2 = bx1 + bw;
		int by2 = by1 + bh;
		// Background (extended 1px to also cover behind the border, like vanilla's two-layer fill).
		context.fill(bx1, by1 - 1, bw, bh + 2, bg);
		context.fill(bx1 - 1, by1, 1, bh, bg);
		context.fill(bx2, by1, 1, bh, bg);
		// 1px border frame.
		context.fill(bx1, by1, bw, 1, border);
		context.fill(bx1, by2 - 1, bw, 1, border);
		context.fill(bx1, by1 + 1, 1, bh - 2, border);
		context.fill(bx2 - 1, by1 + 1, 1, bh - 2, border);
		EmiPort.setPositionTexShader();
		context.resetColor();
		Matrix4f matrix = context.matrices().peek().getPositionMatrix();
		int ty = py;
		for (TooltipComponent comp : components) {
			comp.drawItems(tr, px, ty, context.raw());
			comp.drawText(tr, px, ty, matrix, context.raw().getVertexConsumers());
			ty += comp.getHeight();
		}
		context.pop();
	}

	// ---- slot overlays / amounts ----

	public static void renderAmount(EmiDrawContext context, int x, int y, Text amount) {
		context.push();
		context.matrices().translate(0, 0, 200);
		int tx = x + 17 - Math.min(14, MinecraftClient.getInstance().textRenderer.getWidth(amount));
		context.drawTextWithShadow(amount, tx, y + 9, -1);
		context.pop();
	}

	// GL-bound slot hover highlight (compile-verifiable; visual needs runClient).
	public static void drawSlotHightlight(EmiDrawContext context, int x, int y, int w, int h, int z) {
		context.push();
		context.matrices().translate(0, 0, z);
		RenderSystem.colorMask(true, true, true, false);
		context.fill(x, y, w, h, -2130706433);
		RenderSystem.colorMask(true, true, true, true);
		context.pop();
	}

	public static Text getAmountText(EmiIngredient stack) {
		return getAmountText(stack, stack.getAmount());
	}

	public static Text getAmountText(EmiIngredient stack, long amount) {
		if (stack.isEmpty() || amount == 0) {
			return EMPTY_TEXT;
		}
		return EmiPort.literal(TEXT_FORMAT.format(amount));
	}

	public static Text getAmountText(EmiIngredient stack, double amount) {
		if (stack.isEmpty() || amount == 0) {
			return EMPTY_TEXT;
		}
		return EmiPort.literal(TEXT_FORMAT.format(amount));
	}

	public static int getAmountOverflow(Text amount) {
		int width = MinecraftClient.getInstance().textRenderer.getWidth(amount);
		if (width > 14) {
			return width - 14;
		} else {
			return 0;
		}
	}

	public static void renderIngredient(EmiIngredient ingredient, EmiDrawContext context, int x, int y) {
	}

	public static void renderTag(EmiIngredient ingredient, EmiDrawContext context, int x, int y) {
	}

	public static void renderRemainder(EmiIngredient ingredient, EmiDrawContext context, int x, int y) {
	}

	public static void renderCatalyst(EmiIngredient ingredient, EmiDrawContext context, int x, int y) {
	}

	public static void renderRecipeFavorite(EmiIngredient ingredient, EmiDrawContext context, int x, int y) {
	}
}
