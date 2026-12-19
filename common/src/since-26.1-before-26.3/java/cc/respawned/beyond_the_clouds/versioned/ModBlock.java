package cc.respawned.beyond_the_clouds.versioned;

import cc.respawned.beyond_the_clouds.block.BlockHooks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Function;
import java.util.function.IntConsumer;

/**
 * Base class for the mod's plain blocks, holding what differs between Minecraft versions.
 * <p>
 * The game's methods whose signatures differ between versions are overridden here and call the {@link BlockHooks}
 * methods and {@code onShapeUpdate}, which the mod's blocks override instead.
 * <p>
 * Minecraft 26.1: every block class names a codec that can rebuild it from its properties.
 *
 * @param <B> the block class itself
 */
public abstract class ModBlock<B extends Block> extends Block implements BlockHooks {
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

    /**
     * The block next to this one, in {@code direction}, changed to {@code neighborState}.
     *
     * @param scheduleTick schedules a tick of this block, this many ticks ahead
     * @return the state this block changes to, or {@code state} to stay as it is
     */
    protected BlockState onShapeUpdate(BlockState state, Direction direction, BlockState neighborState, BlockPos pos,
                                       IntConsumer scheduleTick) {
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return onShapeUpdate(state, direction, neighborState, pos, delay -> scheduledTickAccess.scheduleTick(pos, this, delay));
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
