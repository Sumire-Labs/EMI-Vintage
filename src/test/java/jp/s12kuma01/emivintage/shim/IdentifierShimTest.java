package jp.s12kuma01.emivintage.shim;

import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;
import shim.net.minecraft.util.Identifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validates the {@link Identifier} shim subclasses {@link ResourceLocation} correctly: namespace/path
 * parsing, the {@code of(...)} factories, vanilla interop and value equality (it is used as a map key
 * throughout EMI's registries).
 */
public class IdentifierShimTest {

    @Test
    void parsesNamespaceAndPath() {
        Identifier id = Identifier.of("emi:widget/slot");
        assertEquals("emi", id.getNamespace());
        assertEquals("widget/slot", id.getPath());
        assertEquals("emi:widget/slot", id.toString());
    }

    @Test
    void defaultsNamespaceToMinecraft() {
        Identifier id = Identifier.of("dirt");
        assertEquals("minecraft", id.getNamespace());
        assertEquals("dirt", id.getPath());
    }

    @Test
    void twoArgFactory() {
        Identifier id = Identifier.of("emi", "chess");
        assertEquals("emi", id.getNamespace());
        assertEquals("chess", id.getPath());
    }

    @Test
    void interopsWithVanillaResourceLocation() {
        Identifier id = Identifier.of("emi:foo");
        ResourceLocation vanilla = new ResourceLocation("emi", "foo");
        assertEquals(id, vanilla, "Identifier must equal an equivalent ResourceLocation");
        assertEquals(vanilla, id, "equality must be symmetric");
        assertEquals(id.hashCode(), vanilla.hashCode(), "equal keys must hash equally");
        assertSame(id, Identifier.of(id), "of(Identifier) returns the same instance");
        assertTrue(Identifier.of(vanilla) instanceof Identifier, "of(ResourceLocation) adapts to Identifier");
    }
}
