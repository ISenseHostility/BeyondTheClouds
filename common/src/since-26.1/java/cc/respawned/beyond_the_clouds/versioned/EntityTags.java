package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * Entity type tag checks, which differ between Minecraft versions.
 * <p>
 * Minecraft 26.1 and newer: the entity checks its own type.
 */
public final class EntityTags {
    private EntityTags() {
    }

    /** Whether {@code entity}'s type is in {@code tag}. */
    public static boolean is(Entity entity, TagKey<EntityType<?>> tag) {
        return entity.is(tag);
    }
}
