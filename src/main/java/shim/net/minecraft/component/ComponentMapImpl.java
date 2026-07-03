package shim.net.minecraft.component;

import org.jetbrains.annotations.Nullable;

/**
 * Backport shim for {@code net.minecraft.component.ComponentMapImpl}. Placeholder concrete map; no
 * data components on 1.12.2 (see {@link ComponentMap}).
 */
public class ComponentMapImpl implements ComponentMap {
    @Override
    public <T> @Nullable T get(ComponentType<? extends T> type) {
        return null;
    }
}
