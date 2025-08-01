package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class UpdraftColumnBlock extends Block {
    public static final MapCodec<UpdraftColumnBlock> CODEC = simpleCodec(UpdraftColumnBlock::new);

    public UpdraftColumnBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public UpdraftColumnBlock() {
        this(Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK,
                        ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, "updraft_column")))
                .noOcclusion()
                .noLootTable()
                .noTerrainParticles()
                .noCollission()
                .replaceable()
        );
    }

    @Override
    public MapCodec<UpdraftColumnBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.below());
        return below.is(ModBlocks.UPDRAFT_COLUMN.get()) || below.is(ModBlocks.ACTIVE_GASEOUS_VENT.get());
    }

    @Override
    protected BlockState updateShape(BlockState blockState, LevelReader levelReader, ScheduledTickAccess scheduledTickAccess, BlockPos blockPos, Direction direction, BlockPos blockPos2, BlockState blockState2, RandomSource randomSource) {
        if (direction == Direction.DOWN && !blockState.canSurvive(levelReader, blockPos)) {
            return Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(blockState, levelReader, scheduledTickAccess, blockPos, direction, blockPos2, blockState2, randomSource);
    }

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return Shapes.empty();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                             InsideBlockEffectApplier effectApplier) {
        Vec3 motion = entity.getDeltaMovement();
        double newY = Math.min(0.7, motion.y + 0.06);
        entity.setDeltaMovement(motion.x, newY, motion.z);
        entity.resetFallDistance();
    }



}
