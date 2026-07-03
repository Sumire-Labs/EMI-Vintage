package shim.net.minecraft.util;

import net.minecraft.util.ResourceLocation;

/**
 * Backport shim for {@code net.minecraft.util.Identifier} (Yarn name for {@code ResourceLocation}).
 *
 * <p>1.12.2's {@link ResourceLocation} (under the Cleanroom MCP mappings) already exposes the modern
 * {@code getNamespace()}/{@code getPath()} accessors and value-based {@code equals}/{@code hashCode},
 * so we simply subclass it and add the {@code Identifier.of(...)} static factories EMI uses. This
 * lets EMI source keep {@code Identifier} / {@code Identifier.of(...)} verbatim (just an import swap),
 * and an {@code Identifier} is-a {@code ResourceLocation} so it interoperates with vanilla/Forge APIs.
 */
public class Identifier extends ResourceLocation {

    public Identifier(String id) {
        super(id);
    }

    public Identifier(String namespace, String path) {
        super(namespace, path);
    }

    /** Parses {@code "namespace:path"} (defaulting the namespace to {@code minecraft}). */
    public static Identifier of(String id) {
        return new Identifier(id);
    }

    public static Identifier of(String namespace, String path) {
        return new Identifier(namespace, path);
    }

    /** Adapts a vanilla/Forge {@link ResourceLocation} into an {@code Identifier} (no-op if already one). */
    public static Identifier of(ResourceLocation location) {
        return location instanceof Identifier id ? id : new Identifier(location.getNamespace(), location.getPath());
    }
}
