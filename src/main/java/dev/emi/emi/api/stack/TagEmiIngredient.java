package dev.emi.emi.api.stack;

import java.util.List;

import shim.net.minecraft.client.gui.DrawContext;
import shim.net.minecraft.client.gui.tooltip.TooltipComponent;
import shim.net.minecraft.registry.tag.TagKey;

/**
 * v1 STUB (tags disabled per D8/R5). EMI's real TagEmiIngredient resolves a tag to its members and
 * renders a cycling icon. v1 carries only the {@code key} field the facade reads via {@code instanceof};
 * it resolves to no concrete stacks.
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class TagEmiIngredient implements EmiIngredient {
	public final TagKey<?> key;
	private final List<EmiStack> stacks;
	private long amount;
	private float chance = 1;

	public TagEmiIngredient(TagKey<?> key, long amount) {
		this.key = key;
		this.amount = amount;
		this.stacks = List.of(EmiStack.EMPTY);
	}

	@Override
	public List<EmiStack> getEmiStacks() {
		return stacks;
	}

	@Override
	public EmiIngredient copy() {
		return new TagEmiIngredient(key, amount);
	}

	@Override
	public long getAmount() {
		return amount;
	}

	@Override
	public EmiIngredient setAmount(long amount) {
		this.amount = amount;
		return this;
	}

	@Override
	public float getChance() {
		return chance;
	}

	@Override
	public EmiIngredient setChance(float chance) {
		this.chance = chance;
		return this;
	}

	@Override
	public void render(DrawContext draw, int x, int y, float delta, int flags) {
	}

	@Override
	public List<TooltipComponent> getTooltip() {
		return List.of();
	}
}
