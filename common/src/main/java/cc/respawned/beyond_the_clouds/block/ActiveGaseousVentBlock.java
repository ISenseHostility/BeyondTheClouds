package cc.respawned.beyond_the_clouds.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A lit vent that sustains an {@link UpdraftColumnBlock} above it.
 * <p>
 * The column is event-driven rather than polled: the vent builds it once after being lit, and
 * the column repairs itself through shape updates when blocks around it change. Random ticks are a
 * cheap fallback that also start the column for vents placed by world generation.
 */
public class ActiveGaseousVentBlock extends Block {
    public static final MapCodec<ActiveGaseousVentBlock> CODEC = simpleCodec(ActiveGaseousVentBlock::new);
    public static final int LIGHT_LEVEL = 7;

    /** Ticks between lighting the vent and the updraft appearing. */
    private static final int IGNITION_DELAY = 10;
    /** Ticks before the updraft regrows after the space above the vent is cleared. */
    private static final int REGROW_DELAY = 1;

    public ActiveGaseousVentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ActiveGaseousVentBlock> codec() {
        return CODEC;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, IGNITION_DELAY);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        UpdraftColumnBlock.grow(level, pos.above(), 1);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        UpdraftColumnBlock.grow(level, pos.above(), 1);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.UP && neighborState.isAir()) {
            scheduledTickAccess.scheduleTick(pos, this, REGROW_DELAY);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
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
