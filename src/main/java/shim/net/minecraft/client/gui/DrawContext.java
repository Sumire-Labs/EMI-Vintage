package shim.net.minecraft.client.gui;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.item.ItemStack;

import shim.net.minecraft.client.font.TextRenderer;
import shim.net.minecraft.client.render.VertexConsumerProvider;
import shim.net.minecraft.client.util.math.MatrixStack;
import shim.net.minecraft.text.OrderedText;
import shim.net.minecraft.text.Text;
import shim.net.minecraft.util.Identifier;

/**
 * Backport shim for {@code net.minecraft.client.gui.DrawContext} — the single largest rendering shim.
 *
 * <p>Modern Minecraft draws everything through a {@code DrawContext} carrying a software
 * {@link MatrixStack}. 1.12.2 is immediate-mode, so each primitive draw here bridges by pushing the
 * current matrix onto the GL stack ({@code multMatrix}) before delegating to {@code Gui}/{@code RenderItem}/
 * {@code GlStateManager}, then popping. This is GL-bound: it compiles standalone but its visual
 * correctness can only be confirmed under {@code runClient}.
 *
 * <p>EMI wraps this in {@code EmiDrawContext}/{@code EmiRenderHelper}; this shim's surface is exactly
 * the set of methods those wrappers (and EMI's stack renderers) call.
 */
public class DrawContext {
    private final MatrixStack matrices = new MatrixStack();
    private final VertexConsumerProvider.Immediate vertexConsumers = VertexConsumerProvider.Immediate.create();
    private final FloatBuffer matrixBuffer = ByteBuffer.allocateDirect(16 * Float.BYTES)
            .order(ByteOrder.nativeOrder()).asFloatBuffer();

    public MatrixStack getMatrices() {
        return matrices;
    }

    public VertexConsumerProvider.Immediate getVertexConsumers() {
        return vertexConsumers;
    }

    public void push() {
        matrices.push();
    }

    public void pop() {
        matrices.pop();
    }

    /** Pushes the current software transform onto the GL matrix stack so legacy draws are transformed. */
    private void applyMatrices() {
        GlStateManager.pushMatrix();
        matrixBuffer.clear();
        matrices.peek().getPositionMatrix().get(matrixBuffer);
        GlStateManager.multMatrix(matrixBuffer);
    }

    private void restoreMatrices() {
        GlStateManager.popMatrix();
    }

    // ---- fills / textures ----

    public void fill(int x1, int y1, int x2, int y2, int color) {
        applyMatrices();
        Gui.drawRect(x1, y1, x2, y2, color);
        // Gui.drawRect calls GlStateManager.color(...) from the packed color and NEVER restores it. Left as-is,
        // that colour leaks into the NEXT draw that doesn't set its own colour. Concretely: a slot hover
        // highlight (drawSlotHightlight -> fill) is the last draw for a recipe card; the following card's
        // RecipeBackground (a nine-patch that does not reset colour) then renders TINTED with the highlight
        // colour — so the recipe one row below the hovered one looks lit/brighter ("一つ下のカードが明るくなる").
        // Reset to white so every fill is self-contained and cannot bleed its colour into later GUI draws.
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        restoreMatrices();
    }

    public void drawTexture(Identifier texture, int x, int y, int z, float u, float v, int width, int height,
                            int textureWidth, int textureHeight) {
        beginGuiTextureState();
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        applyMatrices();
        Gui.drawModalRectWithCustomSizedTexture(x, y, u, v, width, height, textureWidth, textureHeight);
        restoreMatrices();
    }

    public void drawTexture(Identifier texture, int x, int y, int width, int height, float u, float v,
                            int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        // Honor regionWidth/regionHeight so nine-patch / grid sprites scale correctly when the sampled
        // texture region differs from the on-screen draw size (region != draw size).
        beginGuiTextureState();
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        applyMatrices();
        Gui.drawScaledCustomSizeModalRect(x, y, u, v, regionWidth, regionHeight, width, height, textureWidth, textureHeight);
        restoreMatrices();
    }

    /**
     * Canonical GUI-sprite GL state for 1.12.2's fixed-function pipeline. {@code drawModalRect…} buffers a
     * {@code POSITION_TEX} quad (no per-vertex color/normal), so the on-screen pixel is the sampled texel ×
     * the sticky {@code GlStateManager} color, shaded by whatever lighting is currently enabled. EMI's
     * overlay draws at {@code GuiContainer.drawScreen} TAIL — AFTER the vanilla slot items rendered with
     * {@code enableGUIStandardItemLighting()} — so GL_LIGHTING is still on and texture2D may be off, which
     * lit the flat emi/tree button quads to solid BLACK (the texture bound fine; lighting/blend killed it).
     * Re-establish the flat textured-quad state every sprite draw: lighting OFF, texture2D ON, alpha blend
     * ON with the default func. Color is intentionally NOT touched here so an upstream {@code resetColor()}
     * (white) or a deliberate tint set via {@code setShaderColor} still applies.
     */
    private void beginGuiTextureState() {
        GlStateManager.disableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0); // SRC_ALPHA, ONE_MINUS_SRC_ALPHA
        GlStateManager.enableAlpha();
    }

    // ---- text ----

    public void drawText(TextRenderer textRenderer, Text text, int x, int y, int color, boolean shadow) {
        applyMatrices();
        textRenderer.draw(text, x, y, color, shadow);
        restoreMatrices();
    }

    public void drawText(TextRenderer textRenderer, OrderedText text, int x, int y, int color, boolean shadow) {
        applyMatrices();
        textRenderer.draw(text, x, y, color, shadow);
        restoreMatrices();
    }

    public void drawCenteredTextWithShadow(TextRenderer textRenderer, OrderedText text, int x, int y, int color) {
        drawText(textRenderer, text, x - textRenderer.getWidth(text) / 2, y, color, true);
    }

    // ---- tooltips ----

    /**
     * Modern {@code drawTooltip(TextRenderer, List<Text>, x, y)}. 1.12.2 has no DrawContext tooltip path;
     * delegate to the vanilla {@code GuiScreen.drawHoveringText(List<String>, x, y)} on the current screen,
     * mapping each {@link Text} line to its string. GL-bound; visual needs runClient.
     */
    public void drawTooltip(TextRenderer textRenderer, java.util.List<? extends Text> lines, int x, int y) {
        net.minecraft.client.gui.GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (screen == null || lines == null || lines.isEmpty()) {
            return;
        }
        java.util.List<String> strings = new java.util.ArrayList<>(lines.size());
        for (Text line : lines) {
            strings.add(line == null ? "" : line.getString());
        }
        applyMatrices();
        screen.drawHoveringText(strings, x, y);
        restoreMatrices();
    }

    // ---- colour ----

    public void setShaderColor(float r, float g, float b, float a) {
        GlStateManager.color(r, g, b, a);
    }

    // ---- items ----

    public void drawItemWithoutEntity(ItemStack stack, int x, int y) {
        applyMatrices();
        RenderItem ri = Minecraft.getMinecraft().getRenderItem();
        ri.renderItemAndEffectIntoGUI(stack, x, y);
        restoreMatrices();
    }

    public void drawItemInSlot(TextRenderer textRenderer, ItemStack stack, int x, int y, String countLabel) {
        applyMatrices();
        RenderItem ri = Minecraft.getMinecraft().getRenderItem();
        ri.renderItemOverlayIntoGUI(textRenderer.raw(), stack, x, y, countLabel == null || countLabel.isEmpty() ? null : countLabel);
        restoreMatrices();
    }
}
