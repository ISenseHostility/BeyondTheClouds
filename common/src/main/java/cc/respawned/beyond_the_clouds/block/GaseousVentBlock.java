package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.versioned.ItemSupport;
import cc.respawned.beyond_the_clouds.versioned.ModBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A dormant vent. Igniting it (with anything that can ignite a creeper) turns it into an
 * {@link ActiveGaseousVentBlock}.
 */
public class GaseousVentBlock extends ModBlock<GaseousVentBlock> {

    public GaseousVentBlock(Properties properties) {
        super(properties, GaseousVentBlock::new);
    }

    @Override
    public InteractionResult onUseWithItem(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (!itemStack.is(ItemTags.CREEPER_IGNITERS)) {
            return null;
        }

        if (!level.isClientSide()) {
            level.setBlock(blockPos, ModBlocks.ACTIVE_GASEOUS_VENT.get().defaultBlockState(), Block.UPDATE_ALL);

            SoundEvent sound = itemStack.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE;
            level.playSound(null, blockPos, sound, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, blockPos);

            // Flint and steel wears down; fire charges are used up. Both respect creative mode.
            ItemSupport.useUp(itemStack, player, interactionHand);
        }

        return InteractionResult.SUCCESS;
    }
}
