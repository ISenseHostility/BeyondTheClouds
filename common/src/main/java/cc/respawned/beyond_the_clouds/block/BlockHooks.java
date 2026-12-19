package cc.respawned.beyond_the_clouds.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Stand-ins for block methods whose signatures differ between Minecraft versions. The versioned base classes
 * ({@code ModBlock} and {@code BonemealableBushBlock}) override the game's methods and call these, so the
 * mod's blocks override these instead and compile for every version.
 */
public interface BlockHooks {

    /** An entity is inside the block. */
    default void onEntityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
    }

    /**
     * A player uses the block with {@code stack} in {@code hand}; the stack may be empty.
     *
     * @return what happened, with {@code PASS} letting the item act on the block instead; or {@code null} to
     * carry on as if the hand were empty, with {@link #onUseWithoutItem}
     */
    default InteractionResult onUseWithItem(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                            Player player, InteractionHand hand, BlockHitResult hit) {
        return null;
    }

    /** A player uses the block, and the item in hand (if any) had nothing to do with it. */
    default InteractionResult onUseWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        return InteractionResult.PASS;
    }
}
