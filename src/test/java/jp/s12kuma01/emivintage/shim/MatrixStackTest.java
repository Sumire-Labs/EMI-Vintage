package jp.s12kuma01.emivintage.shim;

import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import shim.net.minecraft.client.util.math.MatrixStack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validates the {@link MatrixStack} shim's pure-JOML transform stack: identity start, translate/scale
 * post-multiply semantics (matching modern Minecraft), and push/pop save-restore. This is the part of
 * the rendering shim that is verifiable without a GL context.
 */
public class MatrixStackTest {
    private static final float EPS = 1e-6f;

    @Test
    void startsAtIdentity() {
        MatrixStack ms = new MatrixStack();
        assertTrue(ms.isEmpty());
        Matrix4f m = ms.peek().getPositionMatrix();
        assertEquals(1f, m.m00(), EPS);
        assertEquals(0f, m.m30(), EPS);
        assertEquals(0f, m.m31(), EPS);
    }

    @Test
    void translateAccumulatesIntoPositionMatrix() {
        MatrixStack ms = new MatrixStack();
        ms.translate(2.0, 3.0, 4.0);
        Matrix4f m = ms.peek().getPositionMatrix();
        assertEquals(2f, m.m30(), EPS);
        assertEquals(3f, m.m31(), EPS);
        assertEquals(4f, m.m32(), EPS);
    }

    @Test
    void scaleMultipliesDiagonal() {
        MatrixStack ms = new MatrixStack();
        ms.scale(2f, 3f, 4f);
        Matrix4f m = ms.peek().getPositionMatrix();
        assertEquals(2f, m.m00(), EPS);
        assertEquals(3f, m.m11(), EPS);
        assertEquals(4f, m.m22(), EPS);
    }

    @Test
    void pushPopSavesAndRestores() {
        MatrixStack ms = new MatrixStack();
        ms.translate(1f, 0f, 0f);
        ms.push();
        assertFalse(ms.isEmpty());
        ms.translate(5f, 0f, 0f);
        assertEquals(6f, ms.peek().getPositionMatrix().m30(), EPS, "child accumulates onto a copy");
        ms.pop();
        assertEquals(1f, ms.peek().getPositionMatrix().m30(), EPS, "pop restores the parent transform");
        assertTrue(ms.isEmpty());
    }
}
