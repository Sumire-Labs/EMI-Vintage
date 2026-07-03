package shim.net.minecraft.registry;

import java.util.Iterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.RegistryNamespaced;

import shim.net.minecraft.registry.entry.RegistryEntry;
import shim.net.minecraft.util.Identifier;

/**
 * Backport shim for {@code net.minecraft.registry.Registry<T>}, wrapping 1.12.2's
 * {@code RegistryNamespaced<ResourceLocation, T>} (e.g. {@code Item.REGISTRY}, {@code Block.REGISTRY}).
 * Provides the read surface EMI uses: id lookup, value lookup, entry wrapping, iteration, streaming.
 */
public class Registry<T> implements Iterable<T> {
    private final RegistryNamespaced<ResourceLocation, T> backing;

    public Registry(RegistryNamespaced<ResourceLocation, T> backing) {
        this.backing = backing;
    }

    public RegistryNamespaced<ResourceLocation, T> raw() {
        return backing;
    }

    public Identifier getId(T value) {
        ResourceLocation rl = backing.getNameForObject(value);
        return rl == null ? null : Identifier.of(rl);
    }

    public T get(Identifier id) {
        return backing.getObject(id);
    }

    public RegistryEntry<T> getEntry(T value) {
        return RegistryEntry.of(value);
    }

    public boolean containsId(Identifier id) {
        return backing.containsKey(id);
    }

    public int getRawId(T value) {
        return backing.getIDForObject(value);
    }

    public T get(int rawId) {
        return backing.getObjectById(rawId);
    }

    public int size() {
        return backing.getKeys().size();
    }

    @Override
    public Iterator<T> iterator() {
        return backing.iterator();
    }

    public Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }
}
