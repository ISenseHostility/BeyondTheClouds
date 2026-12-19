package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Block properties whose methods differ between Minecraft versions.
 * <p>
 * Minecraft 26.1 and newer.
 */
public final class BlockProperties {
    private BlockProperties() {
    }

    /** The properties of {@code block}, to base a new block on. */
    public static BlockBehaviour.Properties copy(Block block) {
        return BlockBehaviour.Properties.ofFullCopy(block);
    }

    /** Sets the block's registry key, which the game needs before the block is created. */
    public static BlockBehaviour.Properties withId(BlockBehaviour.Properties properties, ResourceKey<Block> key) {
        return properties.setId(key);
    }

    /** Lets entities pass through the block. */
    public static BlockBehaviour.Properties noCollision(BlockBehaviour.Properties properties) {
        return properties.noCollision();
    }

    /** Stops the block giving off particles when it's broken or walked on. */
    public static BlockBehaviour.Properties noTerrainParticles(BlockBehaviour.Properties properties) {
        return properties.noTerrainParticles();
    }
}
