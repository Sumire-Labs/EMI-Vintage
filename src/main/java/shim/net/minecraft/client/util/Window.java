package shim.net.minecraft.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Backport shim for {@code net.minecraft.client.util.Window}. Maps the bits EMI uses onto 1.12.2's
 * {@code ScaledResolution}. {@link #getHandle()} (the GLFW window handle) isn't wired in v1 — EMI's
 * only consumer is {@code InputUtil.isKeyPressed}, which is itself stubbed until the input phase.
 */
public class Window {
    public long getHandle() {
        return 0L;
    }

    public int getScaleFactor() {
        return new ScaledResolution(Minecraft.getMinecraft()).getScaleFactor();
    }

    public int getScaledWidth() {
        return new ScaledResolution(Minecraft.getMinecraft()).getScaledWidth();
    }

    public int getScaledHeight() {
        return new ScaledResolution(Minecraft.getMinecraft()).getScaledHeight();
    }
}
