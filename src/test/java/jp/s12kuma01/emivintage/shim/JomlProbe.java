package jp.s12kuma01.emivintage.shim;

import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Probe: confirms org.joml.Matrix4f is on the classpath (Cleanroom/LWJGL3). Drives MatrixStack shim design. */
public class JomlProbe {
    @Test
    void jomlMatrixIsAvailableAndIdentityTranslates() {
        Matrix4f m = new Matrix4f();
        m.translate(2f, 3f, 0f);
        assertEquals(2f, m.m30(), 1e-6f);
        assertEquals(3f, m.m31(), 1e-6f);
    }
}
