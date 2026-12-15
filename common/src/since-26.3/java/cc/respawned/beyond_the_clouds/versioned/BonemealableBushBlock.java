package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Function;

/**
 * Base class for a plant that bone meal can grow, holding what differs between Minecraft versions.
 * Subclasses implement the version-independent {@code canGrowWithBonemeal}, {@code isBonemealSuccessful}
 * and {@code growWithBonemeal}.
 * <p>
 * Minecraft 26.3 and newer: blocks no longer have codecs, and the bone meal methods say whether a
 * player or a mob applied the bone meal. The plant grows the same either way.
 *
 * @param <B> the block class itself
 */
public abstract class BonemealableBushBlock<B extends VegetationBlock> extends VegetationBlock implements BonemealableBlock {
    /**
     * @param factory the block's own constructor, e.g. {@code FloatberryBushBlock::new}. Unused on this version.
     */
    protected BonemealableBushBlock(Properties properties, Function<Properties, B> factory) {
        super(properties);
    }

    protected abstract boolean canGrowWithBonemeal(LevelReader level, BlockPos pos, BlockState state);

    protected abstract boolean isBonemealSuccessful(Level level, RandomSource random, BlockPos pos, BlockState state);

    protected abstract void growWithBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state);

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return canGrowWithBonemeal(level, pos, state);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return isBonemealSuccessful(level, random, pos, state);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        growWithBonemeal(level, random, pos, state);
    }
}
