package cc.respawned.beyond_the_clouds.registry;

import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * A block, item or other object the mod registers. {@link #get()} returns it once its loader has registered it.
 */
public final class RegistryEntry<T> implements Supplier<T> {
    private final ResourceKey<? super T> key;
    private T value;

    RegistryEntry(ResourceKey<? super T> key) {
        this.key = key;
    }

    /** The entry's key in its game registry. */
    public ResourceKey<? super T> key() {
        return key;
    }

    @Override
    public T get() {
        if (value == null) {
            throw new IllegalStateException(key + " is not registered yet");
        }
        return value;
    }

    void set(T value) {
        this.value = value;
    }
}
