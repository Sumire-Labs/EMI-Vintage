package shim.net.minecraft.client.render;

import net.minecraft.client.Minecraft;

/**
 * Backport shim for {@code net.minecraft.client.render.RenderTickCounter}. EMI only calls
 * {@code getTickDelta(false)} to obtain the render partial-tick. Maps to
 * {@code Minecraft.getRenderPartialTicks()}.
 */
public class RenderTickCounter {
    public float getTickDelta(boolean inGameRenderTick) {
        return Minecraft.getMinecraft().getRenderPartialTicks();
    }
}
