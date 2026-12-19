package cc.respawned.beyond_the_clouds.versioned;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import net.minecraft.resources.Identifier;

/**
 * Builds the identifiers of registry entries, tags and the like. Their class differs between Minecraft versions.
 * <p>
 * Minecraft 26.1 and newer: {@link Identifier}.
 */
public final class Ids {
    private Ids() {
    }

    /** {@code beyond_the_clouds:<path>} */
    public static Identifier mod(String path) {
        return Identifier.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, path);
    }

    /** {@code minecraft:<path>} */
    public static Identifier vanilla(String path) {
        return Identifier.withDefaultNamespace(path);
    }
}
