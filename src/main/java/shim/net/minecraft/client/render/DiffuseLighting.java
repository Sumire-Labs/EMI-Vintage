package shim.net.minecraft.client.render;

import net.minecraft.client.renderer.RenderHelper;

/**
 * Backport shim for {@code net.minecraft.client.render.DiffuseLighting}. EMI toggles GUI item
 * lighting around item icon rendering; maps to 1.12.2 {@code RenderHelper}.
 */
public final class DiffuseLighting {
    private DiffuseLighting() {}

    public static void enableGuiDepthLighting() {
        RenderHelper.enableGUIStandardItemLighting();
    }

    public static void disableGuiDepthLighting() {
        RenderHelper.disableStandardItemLighting();
    }
}
