package dev.emi.emi.runtime;

import org.jetbrains.annotations.Nullable;

import shim.net.minecraft.registry.tag.TagKey;
import shim.net.minecraft.util.Identifier;

/**
 * v1 STUB. EMI's real EmiTagKey is tied to the modern typed-tag + dynamic-registry system, which has
 * no 1.12.2 equivalent (decision D8: tag consolidation disabled for v1; Forge OreDictionary backing
 * is a later phase). This minimal wrapper preserves the {@code of(...)}/{@code id()} surface EMI's
 * ingredient code touches; tag membership resolves to empty (see {@link dev.emi.emi.registry.EmiTags}).
 */
public class EmiTagKey<T> {
	private final TagKey<T> raw;

	private EmiTagKey(TagKey<T> raw) {
		this.raw = raw;
	}

	public TagKey<T> raw() {
		return raw;
	}

	public Identifier id() {
		return raw.id();
	}

	public @Nullable Identifier getCustomModel() {
		return null;
	}

	public boolean hasCustomModel() {
		return false;
	}

	public static <T> EmiTagKey<T> of(TagKey<T> raw) {
		return new EmiTagKey<>(raw);
	}

	@Override
	public int hashCode() {
		return raw.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		return obj instanceof EmiTagKey<?> other && raw.equals(other.raw);
	}
}
