package jp.s12kuma01.emivintage.shim;

import org.junit.jupiter.api.Test;
import shim.net.minecraft.client.util.math.Rect2i;
import shim.net.minecraft.registry.entry.RegistryEntry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pure-logic shims: {@link RegistryEntry} holder semantics and {@link Rect2i} geometry. */
public class RegistryEntryAndRect2iTest {

    @Test
    void registryEntryWrapsAndUnwraps() {
        String v = "diamond";
        RegistryEntry<String> e = RegistryEntry.of(v);
        assertSame(v, e.value());
        assertTrue(e.hasKeyAndValue());
        assertEquals(RegistryEntry.of("diamond"), e);
        assertEquals(RegistryEntry.of("diamond").hashCode(), e.hashCode());
        assertFalse(RegistryEntry.of("gold").equals(e));
    }

    @Test
    void rect2iGeometry() {
        Rect2i r = new Rect2i(10, 20, 30, 40);
        assertEquals(10, r.getX());
        assertEquals(20, r.getY());
        assertEquals(30, r.getWidth());
        assertEquals(40, r.getHeight());
        assertTrue(r.contains(10, 20), "top-left corner is inside");
        assertTrue(r.contains(39, 59), "bottom-right interior is inside");
        assertFalse(r.contains(40, 60), "far edge is exclusive");
        assertFalse(r.contains(9, 20), "left of box is outside");
    }
}
