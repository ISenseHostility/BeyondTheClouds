package cc.respawned.beyond_the_clouds.versioned;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;

/**
 * Base class for the mod's plain blocks, holding what differs between Minecraft versions.
 * <p>
 * Minecraft 26.1 and 26.2: every block class names a codec that can rebuild it from its properties.
 *
 * @param <B> the block class itself
 */
public abstract class ModBlock<B extends Block> extends Block {
    private final MapCodec<B> codec;

    /**
     * @param factory the block's own constructor, e.g. {@code GaseousVentBlock::new}
     */
    protected ModBlock(Properties properties, Function<Properties, B> factory) {
        super(properties);
        this.codec = simpleCodec(factory);
    }

    @Override
    protected MapCodec<B> codec() {
        return codec;
    }
}
