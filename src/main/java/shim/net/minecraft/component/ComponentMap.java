package shim.net.minecraft.component;

import org.jetbrains.annotations.Nullable;

/**
 * Backport shim for {@code net.minecraft.component.ComponentMap} (the read view of an item/stack's
 * default data components). 1.12.2 has no data components, so the default map is {@link #EMPTY} and
 * {@link #get} returns {@code null} (no defaults); real per-stack data lives in NBT via
 * {@link ComponentChanges}.
 */
public interface ComponentMap {
    ComponentMap EMPTY = new ComponentMap() {
        @Override
        public <T> @Nullable T get(ComponentType<? extends T> type) {
            return null;
        }
    };

    <T> @Nullable T get(ComponentType<? extends T> type);
}
