package shim.net.minecraft.client.render;

/**
 * Backport shim for {@code net.minecraft.client.render.VertexConsumerProvider} (1.15+ batched-render
 * sink provider). EMI threads an {@code Immediate} through tooltip/text draw calls. 1.12.2 renders
 * text/items immediately via FontRenderer/RenderItem, so the {@code Immediate} carrier is effectively
 * a no-op flush point here; the full buffer-sink surface is only needed by StackBatcher (deferred).
 */
public interface VertexConsumerProvider {

    /** Immediate-mode batch sink. On 1.12.2 draws happen eagerly, so flush is a no-op. */
    class Immediate implements VertexConsumerProvider {
        public static Immediate create() {
            return new Immediate();
        }

        public void draw() {
            // Immediate-mode: nothing buffered to flush.
        }

        public void drawCurrentLayer() {
            // Immediate-mode: nothing buffered to flush.
        }
    }
}
