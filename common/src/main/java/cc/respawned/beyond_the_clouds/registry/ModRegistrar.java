package cc.respawned.beyond_the_clouds.registry;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * The mod's entries for one game registry, such as all of its blocks.
 *
 * <p>Common code declares the entries. Each loader then creates and registers them when it allows,
 * by calling {@link #registerAll}: Fabric while the mod initializes, NeoForge in its {@code RegisterEvent}.
 */
public final class ModRegistrar<T> {
    private final ResourceKey<? extends Registry<T>> registry;
    private final List<PendingEntry<T, ?>> entries = new ArrayList<>();

    public ModRegistrar(ResourceKey<? extends Registry<T>> registry) {
        this.registry = registry;
    }

    /**
     * Declares an entry named {@code beyond_the_clouds:<name>}. The factory gets the entry's registry key and
     * creates the object; it runs during {@link #registerAll}, so it may use entries registered before it.
     */
    public <E extends T> RegistryEntry<E> add(String name, Function<ResourceKey<T>, E> factory) {
        ResourceKey<T> key = ResourceKey.create(registry, BeyondTheClouds.id(name));
        RegistryEntry<E> entry = new RegistryEntry<>(key);
        entries.add(new PendingEntry<>(key, factory, entry));
        return entry;
    }

    /**
     * Creates every entry, in the order it was declared, and passes it to {@code register}, which stores it
     * in the game registry.
     */
    public void registerAll(BiConsumer<Identifier, T> register) {
        for (PendingEntry<T, ?> entry : entries) {
            entry.register(register);
        }
    }

    private record PendingEntry<T, E extends T>(ResourceKey<T> key,
                                                Function<ResourceKey<T>, E> factory,
                                                RegistryEntry<E> entry) {
        void register(BiConsumer<Identifier, T> register) {
            E value = factory.apply(key);
            register.accept(entry.id(), value);
            entry.set(value);
        }
    }
}
