package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Block properties whose methods differ between Minecraft versions.
 * <p>
 * Minecraft 1.21.1.
 */
public final class BlockProperties {
    private BlockProperties() {
    }

    /** The properties of {@code block}, to base a new block on. */
    public static BlockBehaviour.Properties copy(Block block) {
        return BlockBehaviour.Properties.ofFullCopy(block);
    }

    /** Blocks don't know their registry key on this version, so there is nothing to set. */
    public static BlockBehaviour.Properties withId(BlockBehaviour.Properties properties, ResourceKey<Block> key) {
        return properties;
    }

    /** Lets entities pass through the block. */
    public static BlockBehaviour.Properties noCollision(BlockBehaviour.Properties properties) {
        return properties.noCollission();
    }

    /** Stops the block giving off particles when it's broken or walked on. */
    public static BlockBehaviour.Properties noTerrainParticles(BlockBehaviour.Properties properties) {
        return properties.noTerrainParticles();
    }
}
