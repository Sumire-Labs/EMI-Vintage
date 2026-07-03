package jp.s12kuma01.emivintage.shim;

import net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.Test;
import shim.net.minecraft.component.ComponentChanges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Spike 1a (highest-risk one-way door): proves the {@link ComponentChanges} NBT shim has correct
 * value-equality / hashing, which is what {@code EmiStack} dedup, search indexing and
 * {@code Comparison.compareComponents()} key off. Getting this subtly wrong silently corrupts the
 * whole item list, so it is pinned here.
 */
public class ComponentChangesTest {

    private static NBTTagCompound tag(String key, String value) {
        NBTTagCompound t = new NBTTagCompound();
        t.setString(key, value);
        return t;
    }

    @Test
    void emptyIsCanonical() {
        assertTrue(ComponentChanges.EMPTY.isEmpty());
        assertSame(ComponentChanges.EMPTY, ComponentChanges.of(null), "null -> EMPTY");
        assertSame(ComponentChanges.EMPTY, ComponentChanges.of(new NBTTagCompound()), "empty tag -> EMPTY");
        assertEquals(ComponentChanges.EMPTY, ComponentChanges.of(null));
    }

    @Test
    void equalNbtMeansEqualChanges() {
        ComponentChanges a = ComponentChanges.of(tag("display", "Excalibur"));
        ComponentChanges b = ComponentChanges.of(tag("display", "Excalibur"));
        assertEquals(a, b, "same NBT content must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "equal values must hash equal (dedup contract)");
        assertFalse(a.isEmpty());
    }

    @Test
    void differentNbtMeansDistinct() {
        ComponentChanges a = ComponentChanges.of(tag("display", "Excalibur"));
        ComponentChanges b = ComponentChanges.of(tag("display", "Caliburn"));
        assertNotEquals(a, b, "different NBT content must be distinct");
        assertNotEquals(ComponentChanges.EMPTY, a);
    }

    @Test
    void multiKeyOrderInsensitive() {
        NBTTagCompound t1 = new NBTTagCompound();
        t1.setString("a", "1");
        t1.setInteger("b", 2);
        NBTTagCompound t2 = new NBTTagCompound();
        t2.setInteger("b", 2);
        t2.setString("a", "1");
        assertEquals(ComponentChanges.of(t1), ComponentChanges.of(t2), "NBTTagCompound equality is key-order insensitive");
        assertEquals(ComponentChanges.of(t1).hashCode(), ComponentChanges.of(t2).hashCode());
    }

    @Test
    void instancesAreImmutableToSourceMutation() {
        NBTTagCompound src = tag("display", "Excalibur");
        ComponentChanges cc = ComponentChanges.of(src);
        src.setString("display", "MUTATED");
        assertEquals(ComponentChanges.of(tag("display", "Excalibur")), cc,
                "mutating the source tag after construction must not affect the wrapper");
    }
}
