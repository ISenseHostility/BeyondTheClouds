package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.world.level.block.Block;

import java.util.function.Function;

/**
 * Base class for the mod's plain blocks, holding what differs between Minecraft versions.
 * <p>
 * Minecraft 26.3 and newer: blocks no longer have codecs, so there is nothing to add.
 *
 * @param <B> the block class itself
 */
public abstract class ModBlock<B extends Block> extends Block {
    /**
     * @param factory the block's own constructor, e.g. {@code GaseousVentBlock::new}. Unused on this version.
     */
    protected ModBlock(Properties properties, Function<Properties, B> factory) {
        super(properties);
    }
}
