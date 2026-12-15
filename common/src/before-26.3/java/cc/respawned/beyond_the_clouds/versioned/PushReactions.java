package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.world.level.material.PushReaction;

/**
 * Piston push reactions under the names of the Minecraft version being built for.
 * <p>
 * Minecraft 26.1 and 26.2.
 */
public final class PushReactions {
    /** The block breaks when a piston pushes it. */
    public static final PushReaction BREAK = PushReaction.DESTROY;

    private PushReactions() {
    }
}
