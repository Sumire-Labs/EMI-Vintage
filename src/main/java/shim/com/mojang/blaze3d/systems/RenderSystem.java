package shim.com.mojang.blaze3d.systems;

import net.minecraft.client.renderer.GlStateManager;

/**
 * Backport shim for {@code com.mojang.blaze3d.systems.RenderSystem} (the modern GL state facade),
 * mapped onto 1.12.2's {@code GlStateManager}. EMI funnels most GL-state toggles through this class
 * (and through EmiDrawContext, which delegates here).
 *
 * <p>The modern programmable-pipeline hooks (shader programs, projection-matrix uploads) have no
 * fixed-function 1.12.2 analogue and are intentionally no-ops; EmiPort's {@code setPositionTexShader}
 * etc. become no-ops on 1.12.2.
 */
public final class RenderSystem {
    // Raw GL blend factor constants (avoids depending on LWJGL GL11 here).
    private static final int GL_ZERO = 0;
    private static final int GL_ONE = 1;
    private static final int GL_SRC_ALPHA = 770;
    private static final int GL_ONE_MINUS_SRC_ALPHA = 771;

    private RenderSystem() {}

    public static void enableDepthTest() {
        GlStateManager.enableDepth();
    }

    public static void disableDepthTest() {
        GlStateManager.disableDepth();
    }

    public static void enableBlend() {
        GlStateManager.enableBlend();
    }

    public static void disableBlend() {
        GlStateManager.disableBlend();
    }

    public static void defaultBlendFunc() {
        GlStateManager.tryBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ZERO);
    }

    public static void blendFunc(int srcFactor, int dstFactor) {
        GlStateManager.blendFunc(srcFactor, dstFactor);
    }

    public static void enableAlphaTest() {
        GlStateManager.enableAlpha();
    }

    public static void disableAlphaTest() {
        GlStateManager.disableAlpha();
    }

    public static void enableTexture() {
        GlStateManager.enableTexture2D();
    }

    public static void disableTexture() {
        GlStateManager.disableTexture2D();
    }

    public static void setShaderColor(float r, float g, float b, float a) {
        GlStateManager.color(r, g, b, a);
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        GlStateManager.colorMask(red, green, blue, alpha);
    }

    public static void color4f(float r, float g, float b, float a) {
        GlStateManager.color(r, g, b, a);
    }

    // ---- Modern programmable-pipeline hooks: no-ops on 1.12.2 fixed-function ----

    /**
     * Modern EMI pushes/translates this software modelview stack and then {@link #applyModelViewMatrix()}s
     * it. On 1.12.2 fixed-function GL the matrix is tracked by GL itself, so this is a compile-only software
     * stack EMI can push/translate/pop against; {@code applyModelViewMatrix} is a no-op (visual needs runClient).
     */
    private static final org.joml.Matrix4fStack MODEL_VIEW_STACK = new org.joml.Matrix4fStack(16);

    public static org.joml.Matrix4fStack getModelViewStack() {
        return MODEL_VIEW_STACK;
    }

    public static void applyModelViewMatrix() {
        // Fixed-function GL already tracks the modelview matrix; nothing to upload.
    }
}
