package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.world.level.material.PushReaction;

/**
 * Piston push reactions under the names of the Minecraft version being built for.
 * <p>
 * Minecraft 26.3 and newer, where {@code DESTROY} was renamed to {@code POPPED}.
 */
public final class PushReactions {
    /** The block breaks when a piston pushes it. */
    public static final PushReaction BREAK = PushReaction.POPPED;

    private PushReactions() {
    }
}
