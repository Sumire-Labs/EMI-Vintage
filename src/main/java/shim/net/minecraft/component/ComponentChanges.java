package shim.net.minecraft.component;

import java.util.Objects;
import java.util.Optional;

import net.minecraft.nbt.NBTTagCompound;
import org.jetbrains.annotations.Nullable;

/**
 * Backport shim for {@code net.minecraft.component.ComponentChanges} (MC 1.20.5 data components).
 *
 * <p>On MC 1.12.2 the "extra data" that distinguishes two otherwise-identical item/fluid stacks is
 * an {@link NBTTagCompound} (plus item metadata, which lives on the stack key separately). This shim
 * wraps that NBT and reproduces the two properties EMI actually relies on:
 * <ul>
 *   <li>a canonical {@link #EMPTY} instance (no extra data), and</li>
 *   <li>value-based {@link #equals(Object)}/{@link #hashCode()} so that {@code EmiStack} dedup,
 *       search indexing and {@code Comparison.compareComponents()} treat equal NBT as equal.</li>
 * </ul>
 *
 * <p>Per-{@link ComponentType} decoding ({@link #get(ComponentType)}) is intentionally a no-op here;
 * the few places EMI reads concrete components (potions, banners) are handled in the version-shim
 * layer (EmiPort) against real 1.12.2 NBT, not through this generic accessor.
 *
 * <p>Instances are immutable: any NBT handed in is defensively copied.
 */
public final class ComponentChanges {
    /** The canonical "no extra data" instance. Backed by a {@code null} tag. */
    public static final ComponentChanges EMPTY = new ComponentChanges(null);

    @Nullable
    private final NBTTagCompound nbt;

    private ComponentChanges(@Nullable NBTTagCompound nbt) {
        this.nbt = nbt;
    }

    /**
     * @param nbt the backing tag, or {@code null}/empty for no changes. Defensively copied.
     * @return {@link #EMPTY} when {@code nbt} is null or has no entries, otherwise a wrapper over a copy.
     */
    public static ComponentChanges of(@Nullable NBTTagCompound nbt) {
        if (nbt == null || nbt.isEmpty()) {
            return EMPTY;
        }
        return new ComponentChanges(nbt.copy());
    }

    public boolean isEmpty() {
        return nbt == null;
    }

    /** @return the backing tag (live reference is never exposed for non-empty instances except via copy). */
    @Nullable
    public NBTTagCompound getNbt() {
        return nbt == null ? null : nbt.copy();
    }

    /**
     * Modern semantics are: {@code null} = unchanged (fall back to the item default), {@code Optional.empty()}
     * = explicitly removed, {@code Optional.of(v)} = present. This shim does not decode typed components, so it
     * always reports "unchanged" ({@code null}). Concrete component reads happen in EmiPort.
     */
    @Nullable
    public <T> Optional<T> get(ComponentType<? extends T> type) {
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ComponentChanges other)) {
            return false;
        }
        return Objects.equals(this.nbt, other.nbt);
    }

    @Override
    public int hashCode() {
        return nbt == null ? 0 : nbt.hashCode();
    }

    @Override
    public String toString() {
        return nbt == null ? "{}" : nbt.toString();
    }
}
