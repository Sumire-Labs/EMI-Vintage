package dev.emi.emi.jemi;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import dev.emi.emi.VanillaPlugin;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiRecipes;
import jp.s12kuma01.emivintage.EmiVintage;
import mezz.jei.api.IRecipeRegistry;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

/**
 * Orchestrator for the P4 HEI → EMI recipe bridge (Model A: read FROM HEI). Iterates HEI's JEI-4.x
 * {@link IRecipeRegistry}, wraps each non-vanilla {@link IRecipeCategory} into a
 * {@link JeiRecipeCategoryAdapter} and each {@link IRecipeWrapper} into a {@link JeiRecipeAdapter},
 * and writes them to the static {@link EmiRecipes} manager exactly like {@code VanillaPlugin} — so the
 * subsequent {@code EmiRecipes.bake()} indexes JEI recipes alongside vanilla with no further changes.
 *
 * <p>Called from {@code EmiReloadManager.reload()} between {@code VanillaPlugin.registerRecipes()} and
 * {@code EmiRecipes.bake()}, guarded by {@code JeiRuntimeHolder.get() != null}. No-ops if HEI is absent
 * or the runtime hasn't been captured yet.
 *
 * <p>Dedup (P4_PLAN §4): JEI's vanilla CRAFTING/SMELTING categories are skipped (EMI's native ones win
 * via {@code VanillaPlugin}), but their JEI catalysts are still registered onto EMI's native categories
 * so modded crafting/smelting stations appear. Category-id collisions are also skipped.
 */
public final class HeiBridge {

	private HeiBridge() {}

	public static void readInto() {
		if (!Loader.isModLoaded("jei")) {
			return;
		}
		IRecipeRegistry reg;
		try {
			if (JeiRuntimeHolder.get() == null) {
				return;
			}
			reg = JeiRuntimeHolder.get().getRecipeRegistry();
		} catch (Throwable t) {
			EmiVintage.LOGGER.warn("[EMI Vintage] HEI bridge: could not access recipe registry", t);
			return;
		}
		if (reg == null) {
			return;
		}

		Set<String> existing = EmiRecipes.categories.stream()
			.map(c -> c.getId().toString())
			.collect(Collectors.toSet());

		int catCount = 0;
		int recipeCount = 0;
		for (IRecipeCategory category : reg.getRecipeCategories()) {
			try {
				String uid = category.getUid();
				if (isVanillaHandled(uid)) {
					// EMI already fills crafting/smelting — just absorb JEI's catalysts (modded stations).
					EmiRecipeCategory nativeCat = vanillaCategoryFor(uid);
					if (nativeCat != null) {
						registerCatalysts(reg, category, nativeCat);
					}
					continue;
				}

				JeiRecipeCategoryAdapter cat = new JeiRecipeCategoryAdapter(category, categoryIcon(reg, category));
				if (existing.contains(cat.getId().toString())) {
					continue; // a native EMI category already owns this id
				}
				EmiRecipes.addCategory(cat);
				existing.add(cat.getId().toString());
				catCount++;

				registerCatalysts(reg, category, cat);

				int idx = 0;
				// IRecipeCategory<T> is generic; with the raw category the wrapper list is raw (Object
				// elements). Capture raw + cast each element — every entry is an IRecipeWrapper by contract.
				@SuppressWarnings("rawtypes")
				List wrappers = reg.getRecipeWrappers(category);
				if (wrappers != null) {
					for (Object o : wrappers) {
						try {
							IRecipeWrapper wrapper = (IRecipeWrapper) o;
							EmiRecipes.addRecipe(new JeiRecipeAdapter(cat, category, wrapper, idx++));
							recipeCount++;
						} catch (Throwable t) {
							EmiVintage.LOGGER.warn("[EMI Vintage] HEI bridge: skipped a bad recipe in category " + uid, t);
						}
					}
				}
			} catch (Throwable t) {
				EmiVintage.LOGGER.warn("[EMI Vintage] HEI bridge: skipped a bad category", t);
			}
		}
		EmiVintage.LOGGER.info("[EMI Vintage] HEI bridge: imported " + recipeCount + " recipes across " + catCount + " categories");
	}

	/**
	 * The tab icon for a bridged category: its first non-empty item CATALYST (anvil, brewing stand, …),
	 * matching EMI's own crafting-table/furnace convention. Falls back to {@link EmiStack#EMPTY} when the
	 * category has no item catalyst (some info/util categories). Defensive — never throws into the bake.
	 */
	@SuppressWarnings("unchecked")
	private static dev.emi.emi.api.render.EmiRenderable categoryIcon(IRecipeRegistry reg, IRecipeCategory category) {
		try {
			List<Object> catalysts = reg.getRecipeCatalysts(category);
			if (catalysts != null) {
				for (Object o : catalysts) {
					if (o instanceof ItemStack && !((ItemStack) o).isEmpty()) {
						return EmiStack.of((ItemStack) o);
					}
				}
			}
		} catch (Throwable t) {
			// no icon; fall through
		}
		return EmiStack.EMPTY;
	}

	@SuppressWarnings("unchecked")
	private static void registerCatalysts(IRecipeRegistry reg, IRecipeCategory category, EmiRecipeCategory target) {
		List<Object> catalysts;
		try {
			catalysts = reg.getRecipeCatalysts(category);
		} catch (Throwable t) {
			return;
		}
		if (catalysts == null) {
			return;
		}
		for (Object o : catalysts) {
			if (o instanceof ItemStack) {
				ItemStack is = (ItemStack) o;
				if (!is.isEmpty()) {
					EmiRecipes.addWorkstation(target, EmiIngredient.of(List.of(EmiStack.of(is))));
				}
			}
		}
	}

	/** JEI vanilla categories EMI already fills natively (its CRAFTING/SMELTING enumeration wins). */
	private static boolean isVanillaHandled(String uid) {
		return VanillaRecipeCategoryUid.CRAFTING.equals(uid)
			|| VanillaRecipeCategoryUid.SMELTING.equals(uid);
	}

	/** Maps a JEI vanilla uid to EMI's native category for catalyst absorption. */
	private static EmiRecipeCategory vanillaCategoryFor(String uid) {
		if (VanillaRecipeCategoryUid.CRAFTING.equals(uid)) {
			return VanillaPlugin.CRAFTING;
		}
		if (VanillaRecipeCategoryUid.SMELTING.equals(uid)) {
			return VanillaPlugin.SMELTING;
		}
		return null;
	}
}
