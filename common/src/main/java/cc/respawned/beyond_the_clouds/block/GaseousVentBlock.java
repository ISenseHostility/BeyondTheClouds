package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.versioned.Ids;
import cc.respawned.beyond_the_clouds.versioned.ItemSupport;
import cc.respawned.beyond_the_clouds.versioned.ModBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A dormant vent. Igniting it with an item in {@link #IGNITERS} or a burning projectile turns it into an
 * {@link ActiveGaseousVentBlock}.
 */
public class GaseousVentBlock extends ModBlock<GaseousVentBlock> {
    /**
     * The items that light a vent. The tag holds {@code #minecraft:creeper_igniters} (flint and steel and fire
     * charges), so data packs can add items to either.
     */
    public static final TagKey<Item> IGNITERS = TagKey.create(Registries.ITEM, Ids.mod("vent_igniters"));

    public GaseousVentBlock(Properties properties) {
        super(properties, GaseousVentBlock::new);
    }

    @Override
    public InteractionResult onUseWithItem(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        if (!itemStack.is(IGNITERS)) {
            return null;
        }

        if (!level.isClientSide()) {
            light(level, blockPos, player, itemStack.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE);

            // Flint and steel wears down; fire charges are used up. Both respect creative mode.
            ItemSupport.useUp(itemStack, player, interactionHand);
        }

        return InteractionResult.SUCCESS;
    }

    /**
     * Burning projectiles light a vent, as they light a campfire: flaming arrows, and the fire charges that dispensers
     * and blazes shoot. Public here because Minecraft 1.20.1 has it public.
     */
    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        BlockPos pos = hit.getBlockPos();
        if (level instanceof ServerLevel serverLevel && projectile.isOnFire() && projectile.mayInteract(serverLevel, pos)) {
            light(level, pos, projectile, SoundEvents.FIRECHARGE_USE);
        }
    }

    private static void light(Level level, BlockPos pos, Entity source, SoundEvent sound) {
        level.setBlock(pos, ModBlocks.ACTIVE_GASEOUS_VENT.get().defaultBlockState(), Block.UPDATE_ALL);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
        level.gameEvent(source, GameEvent.BLOCK_CHANGE, pos);
    }
}
