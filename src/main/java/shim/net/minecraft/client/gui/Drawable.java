package shim.net.minecraft.client.gui;

/**
 * Backport shim for {@code net.minecraft.client.gui.Drawable} (the modern "renders into a DrawContext"
 * interface). 1.12.2 has no such interface; EMI's {@code Widget} implements it.
 */
public interface Drawable {
    void render(DrawContext context, int mouseX, int mouseY, float delta);
}
