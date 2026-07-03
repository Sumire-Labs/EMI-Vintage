package shim.net.minecraft.registry.tag;

import java.util.Objects;

import shim.net.minecraft.util.Identifier;

/**
 * Backport shim for {@code net.minecraft.registry.tag.TagKey<T>}. 1.12.2 has no typed tag system
 * (Forge OreDictionary is the analogue). EMI wraps tags in {@code EmiTagKey}; for v1 tag consolidation
 * is disabled, so this just carries the tag {@link Identifier}.
 */
public final class TagKey<T> {
    private final Identifier id;

    private TagKey(Identifier id) {
        this.id = id;
    }

    public static <T> TagKey<T> of(Object registryRef, Identifier id) {
        return new TagKey<>(id);
    }

    public Identifier id() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TagKey<?> other && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "TagKey[" + id + "]";
    }
}
