package shim.net.minecraft.client.render;

/**
 * Backport shim for {@code net.minecraft.client.render.OverlayTexture}. EMI only references the
 * {@link #DEFAULT_UV} constant (no damage/hurt overlay) when calling the modern item renderer.
 * 1.12.2 has no overlay-texture concept, so the {@code ItemRenderer} shim ignores it.
 */
public final class OverlayTexture {
    /** Packed "no overlay" UV: u=0, v=10. */
    public static final int DEFAULT_UV = 0 | (10 << 16);

    private OverlayTexture() {}
}
