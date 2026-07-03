package dev.emi.emi.jemi;

import java.util.List;

import com.google.common.collect.Lists;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.ingredients.Ingredients;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import shim.net.minecraft.util.Identifier;

/**
 * Bridges a HEI / JEI-4.x {@link IRecipeWrapper} into an EMI {@link EmiRecipe}.
 *
 * <p><b>Layout:</b> we first try to reproduce JEI's OWN layout — hand the category a recording
 * {@link JeiLayoutCapture} and call {@code category.setRecipe(...)}, which records where the category
 * positions each item slot; EMI slots are then placed at those exact coordinates and JEI's background
 * art + {@code drawExtras}/{@code drawInfo} (arrows, labels, slot frames) is drawn at the recipe origin
 * via a raw-GL bridge. If the capture yields nothing or throws, we fall back to a GENERIC slot grid.
 *
 * <p>Ingredient extraction (P4_PLAN §1/§2): JEI 4.x has no ingredient GETTER — a wrapper <em>fills</em>
 * an {@link mezz.jei.api.ingredients.IIngredients} you hand it. JEI ships a public concrete impl
 * {@link Ingredients}, reused directly. {@code getInputs/getOutputs(VanillaTypes.ITEM)} feeds EMI's
 * recipe indexing (search "uses"/"makes"). Only {@code VanillaTypes.ITEM} is read in v1 (fluids §6).
 */
public class JeiRecipeAdapter implements EmiRecipe {
	private static final int COLS = 3;

	private final EmiRecipeCategory category;
	private final IRecipeCategory<?> jeiCategory;
	private final IRecipeWrapper wrapper;
	private final Identifier id;
	private final List<EmiIngredient> inputs = Lists.newArrayList();
	private final List<EmiStack> outputs = Lists.newArrayList();

	// Faithful-layout capture (null => use the generic grid). bgWidth/Height come from JEI's background.
	private final List<JeiLayoutCapture.Slot> layoutSlots;
	private final IDrawable jeiBackground;
	private final int bgWidth, bgHeight;

	public JeiRecipeAdapter(EmiRecipeCategory category, IRecipeCategory<?> jeiCategory, IRecipeWrapper wrapper, int index) {
		this.category = category;
		this.jeiCategory = jeiCategory;
		this.wrapper = wrapper;
		this.id = EmiPort.id("jei", "/" + JeiRecipeCategoryAdapter.sanitize(jeiCategory.getUid()) + "/" + index);

		Ingredients ing = new Ingredients();
		// One bad wrapper must not abort the whole bake — the orchestrator also guards per-wrapper.
		try {
			wrapper.getIngredients(ing);
		} catch (Throwable t) {
			// leave inputs/outputs empty; recipe will be a (harmless) empty grid.
		}

		try {
			for (List<ItemStack> slot : ing.getInputs(VanillaTypes.ITEM)) {
				if (slot == null || slot.isEmpty()) {
					inputs.add(EmiStack.EMPTY);
					continue;
				}
				List<EmiStack> variants = Lists.newArrayList();
				for (ItemStack s : slot) {
					if (s != null && !s.isEmpty()) {
						variants.add(EmiStack.of(s));
					}
				}
				inputs.add(variants.isEmpty() ? EmiStack.EMPTY : EmiIngredient.of(variants));
			}
		} catch (Throwable t) {
			// partial inputs are acceptable
		}

		// Trim TRAILING empty input slots (padding) — they draw a hover highlight with no tooltip.
		while (!inputs.isEmpty() && inputs.get(inputs.size() - 1).isEmpty()) {
			inputs.remove(inputs.size() - 1);
		}

		try {
			for (List<ItemStack> slot : ing.getOutputs(VanillaTypes.ITEM)) {
				if (slot == null) {
					continue;
				}
				for (ItemStack s : slot) {
					if (s != null && !s.isEmpty()) {
						outputs.add(EmiStack.of(s));
					}
				}
			}
		} catch (Throwable t) {
			// partial outputs are acceptable
		}

		// Attempt to capture JEI's real slot layout. Fully defensive: any failure => generic grid.
		List<JeiLayoutCapture.Slot> captured = null;
		IDrawable bg = null;
		int bw = 0, bh = 0;
		try {
			JeiLayoutCapture cap = new JeiLayoutCapture(jeiCategory);
			@SuppressWarnings({"rawtypes", "unchecked"})
			IRecipeCategory raw = jeiCategory;
			raw.setRecipe(cap, wrapper, ing);
			List<JeiLayoutCapture.Slot> slots = cap.capturedItemSlots();
			boolean anyStack = false;
			for (JeiLayoutCapture.Slot s : slots) {
				if (!s.stacks.isEmpty()) {
					anyStack = true;
					break;
				}
			}
			if (anyStack) {
				captured = slots;
				try {
					bg = jeiCategory.getBackground();
					if (bg != null) {
						bw = bg.getWidth();
						bh = bg.getHeight();
					}
				} catch (Throwable t) {
					bg = null;
				}
			}
		} catch (Throwable t) {
			captured = null;
		}
		this.layoutSlots = captured;
		this.jeiBackground = bg;
		this.bgWidth = bw;
		this.bgHeight = bh;
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return category;
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return inputs;
	}

	@Override
	public List<EmiStack> getOutputs() {
		return outputs;
	}

	@Override
	public int getDisplayWidth() {
		if (layoutSlots != null && bgWidth > 0) {
			return bgWidth;
		}
		// Generic fallback. No outputs (e.g. HEI Fuel): just the input grid, no dangling arrow.
		if (outputs.isEmpty()) {
			return COLS * 18;
		}
		return 134;
	}

	@Override
	public int getDisplayHeight() {
		if (layoutSlots != null && bgHeight > 0) {
			return bgHeight;
		}
		int rows = Math.max(1, (inputs.size() + COLS - 1) / COLS);
		int outRows = Math.max(1, outputs.size());
		return Math.max(rows, outRows) * 18;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		if (layoutSlots != null) {
			addFaithfulWidgets(widgets);
			return;
		}
		addGenericGrid(widgets);
	}

	/** JEI-faithful path: JEI background/arrows/labels at the recipe origin + slots at captured positions. */
	private void addFaithfulWidgets(WidgetHolder widgets) {
		// Draw JEI's own background + extras via raw GL, translated to this recipe's screen origin. The
		// origin is read from the software MatrixStack (loop 1 already translated it to group.x/group.y);
		// EMI does not push that translate to GL itself (applyModelViewMatrix is a no-op on 1.12.2), so we
		// mirror it onto the GL modelview around the JEI draws. Fully guarded — a bad JEI draw never crashes.
		final boolean hasBg = jeiBackground != null;
		widgets.addDrawable(0, 0, Math.max(bgWidth, 1), Math.max(bgHeight, 1), (draw, mx, my, delta) -> {
			try {
				org.joml.Matrix4f m = draw.getMatrices().peek().getPositionMatrix();
				GlStateManager.pushMatrix();
				GlStateManager.translate(m.m30(), m.m31(), 0);
				GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
				Minecraft mc = Minecraft.getMinecraft();
				if (hasBg) {
					jeiBackground.draw(mc, 0, 0);
				}
				try {
					jeiCategory.drawExtras(mc);
				} catch (Throwable ignored) {
				}
				try {
					wrapper.drawInfo(mc, bgWidth, bgHeight, mx, my);
				} catch (Throwable ignored) {
				}
				GlStateManager.popMatrix();
				// JEI GUI draws leave GlStateManager color/texture state dirty; reset so EMI's own slot/item
				// draws that follow are not tinted (same class of leak as the recipe-card colour bug).
				GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
				GlStateManager.enableTexture2D();
			} catch (Throwable ignored) {
			}
		});

		for (JeiLayoutCapture.Slot s : layoutSlots) {
			if (s.stacks.isEmpty()) {
				continue;
			}
			EmiIngredient ingredient = toIngredient(s.stacks);
			// drawBack(false) when JEI's background supplies the slot frames; otherwise draw EMI's frame.
			if (s.input) {
				widgets.addSlot(ingredient, s.x, s.y).drawBack(!hasBg);
			} else {
				widgets.addSlot(ingredient, s.x, s.y).drawBack(!hasBg).recipeContext(this);
			}
		}
	}

	/** Generic fallback: 3-col input grid, arrow, output column (only when there IS an output). */
	private void addGenericGrid(WidgetHolder widgets) {
		int i = 0;
		for (EmiIngredient in : inputs) {
			if (in != null && !in.isEmpty()) {
				widgets.addSlot(in, (i % COLS) * 18, (i / COLS) * 18);
			}
			i++;
		}
		if (!outputs.isEmpty()) {
			widgets.addTexture(EmiTexture.EMPTY_ARROW, COLS * 18 + 6, 18);
			int oy = 0;
			for (EmiStack out : outputs) {
				widgets.addSlot(out, COLS * 18 + 30, oy).large(true).recipeContext(this);
				oy += 18;
			}
		}
	}

	private static EmiIngredient toIngredient(List<ItemStack> stacks) {
		List<EmiStack> variants = Lists.newArrayList();
		for (ItemStack s : stacks) {
			if (s != null && !s.isEmpty()) {
				variants.add(EmiStack.of(s));
			}
		}
		if (variants.isEmpty()) {
			return EmiStack.EMPTY;
		}
		if (variants.size() == 1) {
			return variants.get(0);
		}
		return EmiIngredient.of(variants);
	}
}
