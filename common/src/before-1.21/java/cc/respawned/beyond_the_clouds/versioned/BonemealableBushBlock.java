package cc.respawned.beyond_the_clouds.versioned;

import cc.respawned.beyond_the_clouds.block.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Function;

/**
 * Base class for a plant that bone meal can grow, holding what differs between Minecraft versions.
 * Subclasses implement the version-independent {@code canGrowWithBonemeal}, {@code isBonemealSuccessful}
 * and {@code growWithBonemeal}.
 * <p>
 * The game's methods whose signatures differ between versions are overridden here and call the {@link BlockHooks}
 * methods, which the mod's blocks override instead.
 * <p>
 * Minecraft 1.20.1: plants are {@link BushBlock}s without codecs, and bone meal is told whether it's used on the
 * client.
 *
 * @param <B> the block class itself
 */
@SuppressWarnings("deprecation") // Block methods were marked deprecated only to say "call them on the block state".
public abstract class BonemealableBushBlock<B extends BushBlock> extends BushBlock implements BonemealableBlock, BlockHooks {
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
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return canGrowWithBonemeal(level, pos, state);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return isBonemealSuccessful(level, random, pos, state);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        growWithBonemeal(level, random, pos, state);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        onEntityInside(state, level, pos, entity);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        return ModBlock.use(this, state, level, pos, player, hand, hit);
    }
}
