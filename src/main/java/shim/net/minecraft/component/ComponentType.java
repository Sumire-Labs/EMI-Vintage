package shim.net.minecraft.component;

/**
 * Backport shim for {@code net.minecraft.component.ComponentType<T>} (MC 1.17+/1.20.5 data
 * components), which has no equivalent on MC 1.12.2 (data lives in {@code NBTTagCompound} +
 * item metadata).
 *
 * <p>In modern Minecraft a {@code ComponentType} is an identity token that keys a typed value on
 * a stack. EMI uses it only as an opaque key passed to {@link ComponentChanges#get(ComponentType)}
 * and {@code Item.getComponents().get(type)}. We therefore model it as an identity token carrying
 * an NBT key name; per-type decoding is layered on later (in EmiPort/the stack model), not here.
 *
 * <p>Each {@code ComponentType} is a distinct singleton — equality is by identity.
 */
public final class ComponentType<T> {
    private final String name;

    private ComponentType(String name) {
        this.name = name;
    }

    /** Creates a fresh, identity-distinct component type. {@code name} is the backing NBT key / debug label. */
    public static <T> ComponentType<T> of(String name) {
        return new ComponentType<>(name);
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "ComponentType[" + name + "]";
    }
}
