package shim.net.minecraft.client.render;

/**
 * Backport shim for {@code net.minecraft.client.render.LightmapTextureManager}. EMI only references
 * the {@link #MAX_LIGHT_COORDINATE} constant (full-bright) when passing light to the modern item
 * renderer. 1.12.2 GUI item rendering is fixed-function full-bright, so the value is informational —
 * the {@code ItemRenderer} shim ignores it.
 */
public final class LightmapTextureManager {
    /** Full-bright packed lightmap coordinate (block 15, sky 15) — {@code 0xF000F0}. */
    public static final int MAX_LIGHT_COORDINATE = 0xF000F0;

    private LightmapTextureManager() {}
}
