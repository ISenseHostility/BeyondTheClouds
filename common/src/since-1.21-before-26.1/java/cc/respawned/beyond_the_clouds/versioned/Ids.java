package cc.respawned.beyond_the_clouds.versioned;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import net.minecraft.resources.ResourceLocation;

/**
 * Builds the identifiers of registry entries, tags and the like. Their class differs between Minecraft versions.
 * <p>
 * Minecraft 1.21 to 26.1: a {@link ResourceLocation}, built with its factory methods.
 */
public final class Ids {
    private Ids() {
    }

    /** {@code beyond_the_clouds:<path>} */
    public static ResourceLocation mod(String path) {
        return ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, path);
    }

    /** {@code minecraft:<path>} */
    public static ResourceLocation vanilla(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }
}
