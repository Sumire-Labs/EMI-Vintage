package shim.net.minecraft.client.util.math;

import java.util.ArrayDeque;
import java.util.Deque;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Backport shim for {@code net.minecraft.client.util.math.MatrixStack}.
 *
 * <p>Modern Minecraft threads a software transform stack (JOML {@link Matrix4f}) through draw calls.
 * Cleanroom ships LWJGL3 + JOML, so this shim is a faithful pure-software stack — fully testable
 * without a GL context. The legacy immediate-mode renderers don't read this stack themselves; the
 * {@code DrawContext}/item-render shims apply {@link Entry#getPositionMatrix()} to the GL matrix at
 * draw time (the only step that needs a live GL context).
 */
public class MatrixStack {

    /** Mirror of {@code MatrixStack.Entry}: the current position + normal matrices. */
    public static final class Entry {
        private final Matrix4f positionMatrix;
        private final Matrix3f normalMatrix;

        private Entry(Matrix4f positionMatrix, Matrix3f normalMatrix) {
            this.positionMatrix = positionMatrix;
            this.normalMatrix = normalMatrix;
        }

        private Entry copy() {
            return new Entry(new Matrix4f(positionMatrix), new Matrix3f(normalMatrix));
        }

        public Matrix4f getPositionMatrix() {
            return positionMatrix;
        }

        public Matrix3f getNormalMatrix() {
            return normalMatrix;
        }
    }

    private final Deque<Entry> stack = new ArrayDeque<>();

    public MatrixStack() {
        stack.addLast(new Entry(new Matrix4f(), new Matrix3f()));
    }

    public void push() {
        stack.addLast(stack.getLast().copy());
    }

    public void pop() {
        stack.removeLast();
    }

    public Entry peek() {
        return stack.getLast();
    }

    public boolean isEmpty() {
        return stack.size() == 1;
    }

    public void loadIdentity() {
        Entry e = peek();
        e.positionMatrix.identity();
        e.normalMatrix.identity();
    }

    public void translate(double x, double y, double z) {
        translate((float) x, (float) y, (float) z);
    }

    public void translate(float x, float y, float z) {
        peek().positionMatrix.translate(x, y, z);
    }

    public void scale(float x, float y, float z) {
        Entry e = peek();
        e.positionMatrix.scale(x, y, z);
        if (x == y && y == z) {
            if (x < 0.0f) {
                e.normalMatrix.scale(-1.0f);
            }
        } else {
            // Normal matrix uses the inverse scale (inverse-transpose of a pure scale).
            e.normalMatrix.scale(1.0f / x, 1.0f / y, 1.0f / z);
        }
    }

    public void multiplyPositionMatrix(Matrix4f matrix) {
        peek().positionMatrix.mul(matrix);
    }
}
