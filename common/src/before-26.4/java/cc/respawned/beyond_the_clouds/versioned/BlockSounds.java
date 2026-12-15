package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Block sound settings, which differ between Minecraft versions.
 * <p>
 * Minecraft 26.1 to 26.3: sounds are a {@link SoundType}.
 */
public final class BlockSounds {
    private BlockSounds() {
    }

    /** Makes the block play no sounds when it's broken, placed or walked on. */
    public static BlockBehaviour.Properties silent(BlockBehaviour.Properties properties) {
        return properties.sound(SoundType.EMPTY);
    }
}
