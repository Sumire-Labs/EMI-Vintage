package dev.emi.emi.jemi;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiStack;
import mezz.jei.api.recipe.IRecipeCategory;
import shim.net.minecraft.text.Text;

/**
 * Bridges a HEI / JEI-4.x {@link IRecipeCategory} into an EMI {@link EmiRecipeCategory}.
 *
 * <p>The EMI category id is {@code jei:<sanitized-uid>} (JEI's uid is a raw {@code String} like
 * {@code "minecraft.crafting"}) and the title comes from {@link IRecipeCategory#getTitle()}. For the
 * TAB ICON we use the category's first recipe CATALYST (e.g. the anvil block for the anvil category,
 * the brewing stand for brewing) supplied by {@link HeiBridge} — this matches EMI's own convention
 * (crafting table = crafting, furnace = smelting) and avoids bridging JEI's {@code IDrawable} icon
 * (whose {@code draw} needs a real {@code Minecraft} while EMI renders through a shim {@code DrawContext}).
 * Categories with no catalyst fall back to {@link EmiStack#EMPTY}.
 */
public class JeiRecipeCategoryAdapter extends EmiRecipeCategory {
	/** Held for catalyst lookup at registration time. */
	public final IRecipeCategory<?> jeiCategory;
	private final String title;

	public JeiRecipeCategoryAdapter(IRecipeCategory<?> category) {
		this(category, EmiStack.EMPTY);
	}

	public JeiRecipeCategoryAdapter(IRecipeCategory<?> category, EmiRenderable icon) {
		super(EmiPort.id("jei", sanitize(category.getUid())), icon);
		this.jeiCategory = category;
		String t;
		try {
			t = category.getTitle();
		} catch (Throwable th) {
			t = category.getUid();
		}
		this.title = t == null ? category.getUid() : t;
	}

	@Override
	public Text getName() {
		return EmiPort.literal(title);
	}

	/**
	 * JEI uids are dotted/colon strings (e.g. {@code "minecraft.crafting"}, {@code "thermal:furnace"});
	 * EMI {@code Identifier} paths only permit {@code [a-z0-9/._-]}, so map everything else to '_'.
	 */
	public static String sanitize(String uid) {
		if (uid == null) {
			return "unknown";
		}
		StringBuilder sb = new StringBuilder(uid.length());
		for (int i = 0; i < uid.length(); i++) {
			char c = uid.charAt(i);
			if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '/' || c == '.' || c == '_' || c == '-') {
				sb.append(c);
			} else if (c >= 'A' && c <= 'Z') {
				sb.append(Character.toLowerCase(c));
			} else {
				sb.append('_');
			}
		}
		return sb.length() == 0 ? "unknown" : sb.toString();
	}
}
