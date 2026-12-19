package cc.respawned.beyond_the_clouds.versioned;

import cc.respawned.beyond_the_clouds.block.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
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
 * Minecraft 1.20.1: blocks have no codecs, and a single {@code use} method handles using a block with or
 * without an item.
 *
 * @param <B> the block class itself
 */
@SuppressWarnings("deprecation") // Block methods were marked deprecated only to say "call them on the block state".
public abstract class ModBlock<B extends Block> extends Block implements BlockHooks {
    /**
     * @param factory the block's own constructor, e.g. {@code GaseousVentBlock::new}. Unused on this version.
     */
    protected ModBlock(Properties properties, Function<Properties, B> factory) {
        super(properties);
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
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        return onShapeUpdate(state, direction, neighborState, pos, delay -> level.scheduleTick(pos, this, delay));
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        onEntityInside(state, level, pos, entity);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        return use(this, state, level, pos, player, hand, hit);
    }

    /**
     * Uses {@code block} through its hooks: first with the item in hand, then as if the hand were empty.
     * A success is reported as the game expects it, which differs between the client and the server.
     */
    static InteractionResult use(BlockHooks block, BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = block.onUseWithItem(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result == null) {
            result = block.onUseWithoutItem(state, level, pos, player, hit);
        }
        return result == InteractionResult.SUCCESS ? InteractionResult.sidedSuccess(level.isClientSide()) : result;
    }
}
