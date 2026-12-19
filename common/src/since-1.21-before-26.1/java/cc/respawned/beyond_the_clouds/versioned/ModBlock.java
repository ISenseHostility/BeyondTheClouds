package cc.respawned.beyond_the_clouds.versioned;

import cc.respawned.beyond_the_clouds.block.BlockHooks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
 * Minecraft 1.21.1: every block class names a codec that can rebuild it from its properties, and using a block
 * with an item gives an {@link ItemInteractionResult}.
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
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return onShapeUpdate(state, direction, neighborState, pos, delay -> level.scheduleTick(pos, this, delay));
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        onEntityInside(state, level, pos, entity);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        return itemResult(onUseWithItem(stack, state, level, pos, player, hand, hit), level);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        return sided(onUseWithoutItem(state, level, pos, player, hit), level);
    }

    /** What the game expects back from {@code useItemOn} for a {@link BlockHooks#onUseWithItem} result. */
    static ItemInteractionResult itemResult(InteractionResult result, Level level) {
        if (result == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return switch (result) {
            case PASS -> ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            case FAIL -> ItemInteractionResult.FAIL;
            case CONSUME -> ItemInteractionResult.CONSUME;
            case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
            case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.sidedSuccess(level.isClientSide());
        };
    }

    /** A success as the game expects it, which differs between the client and the server. */
    static InteractionResult sided(InteractionResult result, Level level) {
        return result == InteractionResult.SUCCESS ? InteractionResult.sidedSuccess(level.isClientSide()) : result;
    }
}
