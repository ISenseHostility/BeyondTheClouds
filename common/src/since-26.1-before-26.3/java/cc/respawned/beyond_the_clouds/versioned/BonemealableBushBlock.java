package cc.respawned.beyond_the_clouds.versioned;

import cc.respawned.beyond_the_clouds.block.BlockHooks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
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
 * Minecraft 26.1: the block names a codec, and the bone meal methods don't say what applied the bone meal.
 *
 * @param <B> the block class itself
 */
public abstract class BonemealableBushBlock<B extends VegetationBlock> extends VegetationBlock implements BonemealableBlock, BlockHooks {
    private final MapCodec<B> codec;

    /**
     * @param factory the block's own constructor, e.g. {@code FloatberryBushBlock::new}
     */
    protected BonemealableBushBlock(Properties properties, Function<Properties, B> factory) {
        super(properties);
        this.codec = simpleCodec(factory);
    }

    @Override
    protected MapCodec<B> codec() {
        return codec;
    }

    protected abstract boolean canGrowWithBonemeal(LevelReader level, BlockPos pos, BlockState state);

    protected abstract boolean isBonemealSuccessful(Level level, RandomSource random, BlockPos pos, BlockState state);

    protected abstract void growWithBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state);

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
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
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        onEntityInside(state, level, pos, entity);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = onUseWithItem(stack, state, level, pos, player, hand, hit);
        return result != null ? result : InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        return onUseWithoutItem(state, level, pos, player, hit);
    }
}
