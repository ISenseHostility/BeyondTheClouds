package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.versioned.ModBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The rising air above an {@link ActiveGaseousVentBlock}. Each block knows its distance above the
 * vent, so the column can cap its own height and grow or collapse through shape updates without
 * the vent having to poll it.
 */
public class UpdraftColumnBlock extends ModBlock<UpdraftColumnBlock> {

    /** Tallest column a vent sustains, in blocks above the vent. */
    public static final int MAX_HEIGHT = 11;
    /** How far above the vent this block is: 1 sits directly on the vent. */
    public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 1, MAX_HEIGHT);
    /** Entities the column leaves alone, such as dropped items, so they can't be lost off an island's edge. */
    public static final TagKey<EntityType<?>> NOT_LIFTED_BY = TagKey.create(Registries.ENTITY_TYPE,
            BeyondTheClouds.id("not_lifted_by_updrafts"));

    /** Upward acceleration per tick. Applied once per entity, so it must beat gravity (0.08) on its own. */
    private static final double LIFT_PER_TICK = 0.15;
    private static final double MAX_RISE_SPEED = 0.7;
    /** Sneaking turns the lift off and caps the fall speed instead, for a controlled descent. */
    private static final double MAX_SNEAK_FALL_SPEED = 0.2;
    /** Ticks before a column regrows after the space above its top is cleared. */
    private static final int REGROW_DELAY = 1;

    public UpdraftColumnBlock(BlockBehaviour.Properties properties) {
        super(properties, UpdraftColumnBlock::new);
        this.registerDefaultState(this.stateDefinition.any().setValue(DISTANCE, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE);
    }

    /**
     * Fills the air above a vent with column blocks, starting at {@code start} (which is
     * {@code distance} blocks above the vent), until it reaches a non-air block or the height limit.
     * Column blocks already in place are kept, with their distance corrected if needed.
     */
    public static void grow(LevelAccessor level, BlockPos start, int distance) {
        BlockState column = ModBlocks.UPDRAFT_COLUMN.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = start.mutable();

        for (int d = distance; d <= MAX_HEIGHT; d++, cursor.move(Direction.UP)) {
            BlockState current = level.getBlockState(cursor);
            if (current.is(ModBlocks.UPDRAFT_COLUMN.get())) {
                if (current.getValue(DISTANCE) != d) {
                    level.setBlock(cursor, current.setValue(DISTANCE, d), Block.UPDATE_ALL);
                }
                continue;
            }
            if (!current.isAir() || !level.setBlock(cursor, column.setValue(DISTANCE, d), Block.UPDATE_ALL)) {
                return;
            }
        }
    }

    /**
     * The distance a column block resting on {@code below} should have, or 0 if {@code below}
     * cannot carry a column.
     */
    private static int distanceAbove(BlockState below) {
        if (below.is(ModBlocks.ACTIVE_GASEOUS_VENT.get())) {
            return 1;
        }
        if (below.is(ModBlocks.UPDRAFT_COLUMN.get())) {
            int distance = below.getValue(DISTANCE) + 1;
            return distance <= MAX_HEIGHT ? distance : 0;
        }
        return 0;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return distanceAbove(level.getBlockState(pos.below())) != 0;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN) {
            // Lost support: vanish, which in turn collapses the rest of the column above.
            int distance = distanceAbove(neighborState);
            return distance == 0 ? Blocks.AIR.defaultBlockState() : state.setValue(DISTANCE, distance);
        }
        if (direction == Direction.UP && neighborState.isAir() && state.getValue(DISTANCE) < MAX_HEIGHT) {
            scheduledTickAccess.scheduleTick(pos, this, REGROW_DELAY);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int distance = state.getValue(DISTANCE);
        if (distance < MAX_HEIGHT) {
            grow(level, pos.above(), distance + 1);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        // An entity usually overlaps several column blocks. Only the block at its feet acts, so the
        // lift is the same for every entity regardless of its height or how many columns it touches.
        if (!entity.blockPosition().equals(pos) || !isLifted(entity)) {
            return;
        }

        Vec3 motion = entity.getDeltaMovement();
        double newY = entity.isShiftKeyDown()
                ? Math.max(-MAX_SNEAK_FALL_SPEED, motion.y)
                : Math.min(MAX_RISE_SPEED, motion.y + LIFT_PER_TICK);
        entity.setDeltaMovement(motion.x, newY, motion.z);
        entity.resetFallDistance();
    }

    private static boolean isLifted(Entity entity) {
        if (entity.is(NOT_LIFTED_BY)) {
            return false;
        }
        // A flying player steers on its own; the lift would only fight that.
        return !(entity instanceof Player player && player.getAbilities().flying);
    }
}
