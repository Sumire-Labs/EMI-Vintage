package dev.emi.emi.jemi;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.google.common.collect.Lists;

import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiFluidStackGroup;
import mezz.jei.api.gui.IGuiIngredient;
import mezz.jei.api.gui.IGuiIngredientGroup;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.ITooltipCallback;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IIngredientType;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/**
 * A recording {@link IRecipeLayout} used purely to CAPTURE where a JEI-4.x {@link IRecipeCategory}
 * positions its item slots. We hand this to {@code category.setRecipe(layout, wrapper, ingredients)};
 * the category calls {@code getItemStacks().init(index, isInput, x, y)} + {@code set(...)} exactly as it
 * would when drawing in HEI, and we remember each slot's (index, input, x, y, stacks). {@link JeiRecipeAdapter}
 * then places EMI slots at those real coordinates instead of a generic grid — so anvil / brewing / modded
 * categories keep their intended layout. Fluids and the item RENDERER-init overload are recorded position-only
 * (fluid rendering is deferred). Everything is defensive; a category that touches an unsupported path just
 * makes {@code setRecipe} throw and {@link JeiRecipeAdapter} falls back to its generic grid.
 */
public class JeiLayoutCapture implements IRecipeLayout {

	/** One captured item slot: its JEI index, input/output role, top-left position, and resolved stacks. */
	public static final class Slot {
		public final int index;
		public final boolean input;
		public final int x, y;
		public List<ItemStack> stacks = Collections.emptyList();

		Slot(int index, boolean input, int x, int y) {
			this.index = index;
			this.input = input;
			this.x = x;
			this.y = y;
		}
	}

	private final IRecipeCategory<?> category;
	private final ItemGroup items = new ItemGroup();
	private final FluidGroup fluids = new FluidGroup();
	private boolean shapeless = false;

	public JeiLayoutCapture(IRecipeCategory<?> category) {
		this.category = category;
	}

	/** Captured item slots in JEI slot-index order (input slots first per index, mixed with outputs by index). */
	public List<Slot> capturedItemSlots() {
		return new ArrayList<>(items.slots.values());
	}

	public boolean isShapeless() {
		return shapeless;
	}

	@Override
	public IGuiItemStackGroup getItemStacks() {
		return items;
	}

	@Override
	public IGuiFluidStackGroup getFluidStacks() {
		return fluids;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> IGuiIngredientGroup<T> getIngredientsGroup(IIngredientType<T> ingredientType) {
		if (ingredientType == VanillaTypes.ITEM) {
			return (IGuiIngredientGroup<T>) items;
		}
		if (ingredientType == VanillaTypes.FLUID) {
			return (IGuiIngredientGroup<T>) fluids;
		}
		return new NoopGroup<>();
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> IGuiIngredientGroup<T> getIngredientsGroup(Class<T> ingredientClass) {
		if (ingredientClass == ItemStack.class) {
			return (IGuiIngredientGroup<T>) items;
		}
		if (ingredientClass == FluidStack.class) {
			return (IGuiIngredientGroup<T>) fluids;
		}
		return new NoopGroup<>();
	}

	@Override
	public IFocus<?> getFocus() {
		return null;
	}

	@Override
	public IRecipeCategory<?> getRecipeCategory() {
		return category;
	}

	@Override
	public void setRecipeTransferButton(int posX, int posY) {
	}

	@Override
	public void setShapeless() {
		this.shapeless = true;
	}

	private static List<ItemStack> nonEmpty(List<ItemStack> in) {
		if (in == null || in.isEmpty()) {
			return Collections.emptyList();
		}
		List<ItemStack> out = Lists.newArrayList();
		for (ItemStack s : in) {
			if (s != null && !s.isEmpty()) {
				out.add(s);
			}
		}
		return out;
	}

	/** The recording item group — captures init() positions and set() stacks. */
	static final class ItemGroup implements IGuiItemStackGroup {
		final TreeMap<Integer, Slot> slots = new TreeMap<>();

		@Override
		public void init(int slotIndex, boolean input, int xPosition, int yPosition) {
			slots.put(slotIndex, new Slot(slotIndex, input, xPosition, yPosition));
		}

		@Override
		public void init(int slotIndex, boolean input, IIngredientRenderer<ItemStack> renderer,
				int xPosition, int yPosition, int width, int height, int xPadding, int yPadding) {
			// Custom-renderer slot: record its outer position (padding is JEI's internal draw inset).
			slots.put(slotIndex, new Slot(slotIndex, input, xPosition + xPadding, yPosition + yPadding));
		}

		@Override
		public void set(IIngredients ingredients) {
			List<List<ItemStack>> inputs = ingredients.getInputs(VanillaTypes.ITEM);
			List<List<ItemStack>> outputs = ingredients.getOutputs(VanillaTypes.ITEM);
			int ii = 0, oi = 0;
			for (Slot s : slots.values()) {
				if (s.input) {
					if (ii < inputs.size()) {
						s.stacks = nonEmpty(inputs.get(ii++));
					}
				} else {
					if (oi < outputs.size()) {
						s.stacks = nonEmpty(outputs.get(oi++));
					}
				}
			}
		}

		@Override
		public void set(int slotIndex, List<ItemStack> ingredients) {
			Slot s = slots.get(slotIndex);
			if (s != null) {
				s.stacks = nonEmpty(ingredients);
			}
		}

		@Override
		public void set(int slotIndex, ItemStack value) {
			Slot s = slots.get(slotIndex);
			if (s != null) {
				s.stacks = (value == null || value.isEmpty()) ? Collections.emptyList() : Collections.singletonList(value);
			}
		}

		@Override
		public void setBackground(int slotIndex, IDrawable background) {
		}

		@Override
		public void addTooltipCallback(ITooltipCallback<ItemStack> tooltipCallback) {
		}

		@Override
		public void setOverrideDisplayFocus(IFocus<ItemStack> focus) {
		}

		@Override
		public Map<Integer, ? extends IGuiIngredient<ItemStack>> getGuiIngredients() {
			TreeMap<Integer, IGuiIngredient<ItemStack>> map = new TreeMap<>();
			for (Slot s : slots.values()) {
				map.put(s.index, new SlotIngredient(s));
			}
			return map;
		}
	}

	/** No-op fluid group — position-only, fluid rendering deferred (v1). */
	static final class FluidGroup implements IGuiFluidStackGroup {
		@Override
		public void init(int slotIndex, boolean input, int xPosition, int yPosition, int width, int height,
				int fluidCapacityMb, boolean showCapacity, IDrawable overlay) {
		}

		@Override
		public void init(int slotIndex, boolean input, int xPosition, int yPosition) {
		}

		@Override
		public void init(int slotIndex, boolean input, IIngredientRenderer<FluidStack> renderer,
				int xPosition, int yPosition, int width, int height, int xPadding, int yPadding) {
		}

		@Override
		public void set(IIngredients ingredients) {
		}

		@Override
		public void set(int slotIndex, List<FluidStack> ingredients) {
		}

		@Override
		public void set(int slotIndex, FluidStack value) {
		}

		@Override
		public void setBackground(int slotIndex, IDrawable background) {
		}

		@Override
		public void addTooltipCallback(ITooltipCallback<FluidStack> tooltipCallback) {
		}

		@Override
		public void setOverrideDisplayFocus(IFocus<FluidStack> focus) {
		}

		@Override
		public Map<Integer, ? extends IGuiIngredient<FluidStack>> getGuiIngredients() {
			return Collections.emptyMap();
		}
	}

	/** Fallback group for exotic (modded) ingredient types we don't render — swallows everything. */
	static final class NoopGroup<T> implements IGuiIngredientGroup<T> {
		@Override
		public void set(IIngredients ingredients) {
		}

		@Override
		public void set(int slotIndex, List<T> ingredients) {
		}

		@Override
		public void set(int slotIndex, T value) {
		}

		@Override
		public void setBackground(int slotIndex, IDrawable background) {
		}

		@Override
		public void addTooltipCallback(ITooltipCallback<T> tooltipCallback) {
		}

		@Override
		public Map<Integer, ? extends IGuiIngredient<T>> getGuiIngredients() {
			return Collections.emptyMap();
		}

		@Override
		public void init(int slotIndex, boolean input, int xPosition, int yPosition) {
		}

		@Override
		public void init(int slotIndex, boolean input, IIngredientRenderer<T> renderer,
				int xPosition, int yPosition, int width, int height, int xPadding, int yPadding) {
		}

		@Override
		public void setOverrideDisplayFocus(IFocus<T> focus) {
		}
	}

	/** Read-only {@link IGuiIngredient} view of a captured slot (some categories read the group back). */
	static final class SlotIngredient implements IGuiIngredient<ItemStack> {
		private final Slot slot;

		SlotIngredient(Slot slot) {
			this.slot = slot;
		}

		@Override
		public ItemStack getDisplayedIngredient() {
			return slot.stacks.isEmpty() ? ItemStack.EMPTY : slot.stacks.get(0);
		}

		@Override
		public List<ItemStack> getAllIngredients() {
			return slot.stacks;
		}

		@Override
		public boolean isInput() {
			return slot.input;
		}

		@Override
		public void drawHighlight(Minecraft minecraft, Color color, int xOffset, int yOffset) {
		}
	}
}
