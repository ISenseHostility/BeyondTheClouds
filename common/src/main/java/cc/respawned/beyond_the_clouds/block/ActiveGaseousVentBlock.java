package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.versioned.Ids;
import cc.respawned.beyond_the_clouds.versioned.ItemSupport;
import cc.respawned.beyond_the_clouds.versioned.ModBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.IntConsumer;

/**
 * A lit vent that sustains an {@link UpdraftColumnBlock} above it.
 * <p>
 * The column is event-driven rather than polled: the vent builds it once after being lit, and
 * the column repairs itself through shape updates when blocks around it change. Random ticks are a
 * cheap fallback that also start the column for vents placed by world generation. An item in
 * {@link #EXTINGUISHERS} turns it back into a {@link GaseousVentBlock}.
 */
public class ActiveGaseousVentBlock extends ModBlock<ActiveGaseousVentBlock> {
    public static final int LIGHT_LEVEL = 7;
    /** The items that put a vent out. The tag holds {@code #minecraft:shovels}, which put out campfires too. */
    public static final TagKey<Item> EXTINGUISHERS = TagKey.create(Registries.ITEM, Ids.mod("vent_extinguishers"));

    /** Ticks between lighting the vent and the updraft appearing. */
    private static final int IGNITION_DELAY = 10;
    /** Ticks before the updraft regrows after the space above the vent is cleared. */
    private static final int REGROW_DELAY = 1;

    public ActiveGaseousVentBlock(Properties properties) {
        super(properties, ActiveGaseousVentBlock::new);
    }

    @Override
    public InteractionResult onUseWithItem(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                           InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(EXTINGUISHERS)) {
            return null;
        }

        if (!level.isClientSide()) {
            // The updraft disappears by itself: its lowest block no longer stands on an active vent.
            level.setBlock(pos, ModBlocks.GASEOUS_VENT.get().defaultBlockState(), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.0F + level.getRandom().nextFloat() * 0.4F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            ItemSupport.useUp(stack, player, hand);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, IGNITION_DELAY);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        UpdraftColumnBlock.grow(level, pos.above(), 1);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        UpdraftColumnBlock.grow(level, pos.above(), 1);
    }

    @Override
    protected BlockState onShapeUpdate(BlockState state, Direction direction, BlockState neighborState, BlockPos pos, IntConsumer scheduleTick) {
        if (direction == Direction.UP && neighborState.isAir()) {
            scheduleTick.accept(REGROW_DELAY);
        }
        return state;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // playLocalSound, not playSound(null, ...): on the client the latter only plays for the local player.
        if (random.nextInt(100) == 0) {
            level.playLocalSound(pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.5F + random.nextFloat() * 0.5F, 1.0F, false);
        }

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;
        for (int i = 0; i < 2; i++) {
            level.addParticle(ParticleTypes.SMOKE,
                    x + (random.nextDouble() - 0.5) * 0.6, y, z + (random.nextDouble() - 0.5) * 0.6,
                    0.0, 0.05 + random.nextDouble() * 0.05, 0.0);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME,
                    x + (random.nextDouble() - 0.5) * 0.4, y, z + (random.nextDouble() - 0.5) * 0.4,
                    0.0, 0.02, 0.0);
        }
    }
}
