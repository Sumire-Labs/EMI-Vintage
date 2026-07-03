package shim.net.minecraft.registry.entry;

/**
 * Backport shim for {@code net.minecraft.registry.entry.RegistryEntry<T>} (a {@code Holder<T>} — the
 * 1.18.2+ indirection wrapping a registered value). 1.12.2 registries hand back the value directly,
 * so this is a thin holder. Tag-membership ({@code isIn(TagKey)}) is deferred until the tag shim
 * exists; EMI mostly uses {@link #value()} to unwrap.
 */
public class RegistryEntry<T> {
    private final T value;

    public RegistryEntry(T value) {
        this.value = value;
    }

    public static <T> RegistryEntry<T> of(T value) {
        return new RegistryEntry<>(value);
    }

    public T value() {
        return value;
    }

    public boolean hasKeyAndValue() {
        return value != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RegistryEntry<?> other)) {
            return false;
        }
        return java.util.Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return value == null ? 0 : value.hashCode();
    }
}
