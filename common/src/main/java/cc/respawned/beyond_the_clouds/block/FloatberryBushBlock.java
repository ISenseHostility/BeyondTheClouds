package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.item.ModItems;
import cc.respawned.beyond_the_clouds.versioned.BonemealableBushBlock;
import cc.respawned.beyond_the_clouds.versioned.EntityTags;
import cc.respawned.beyond_the_clouds.versioned.Ids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A bush that grows floatberries. It has two stages: growing, then ripe. Picking the berries takes it back to
 * growing. Like a sweet berry bush, it slows down mobs that walk through it, but it doesn't hurt them.
 */
public class FloatberryBushBlock extends BonemealableBushBlock<FloatberryBushBlock> {
    /** 0 while the bush grows, {@link #RIPE} once it has berries. */
    public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
    private static final int RIPE = 1;

    /** Mobs that walk through floatberry bushes without being slowed down, like foxes and bees in sweet berry bushes. */
    public static final TagKey<EntityType<?>> NOT_SLOWED_BY = TagKey.create(Registries.ENTITY_TYPE,
            Ids.mod("not_slowed_by_floatberry_bushes"));

    /** How much a mob inside a bush keeps of its speed, sideways and up or down: the same as in a sweet berry bush. */
    private static final Vec3 SLOWDOWN = new Vec3(0.8F, 0.75, 0.8F);
    /** A growing bush ripens on one random tick in this many, like a sweet berry bush. */
    private static final int RIPENING_CHANCE = 5;
    /** The light level a growing bush needs to ripen, like a sweet berry bush. */
    private static final int MIN_LIGHT_TO_RIPEN = 9;
    /** Picking a ripe bush gives this many berries, plus one half of the time. */
    private static final int BERRIES_PICKED = 2;

    public FloatberryBushBlock(Block.Properties properties) {
        super(properties, FloatberryBushBlock::new);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < RIPE;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(AGE) < RIPE && random.nextInt(RIPENING_CHANCE) == 0
                && level.getRawBrightness(pos.above(), 0) >= MIN_LIGHT_TO_RIPEN) {
            BlockState ripe = state.setValue(AGE, RIPE);
            level.setBlock(pos, ripe, Block.UPDATE_CLIENTS);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(ripe));
        }
    }

    @Override
    public void onEntityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof LivingEntity && !EntityTags.is(entity, NOT_SLOWED_BY)) {
            entity.makeStuckInBlock(state, SLOWDOWN);
        }
    }

    @Override
    public InteractionResult onUseWithItem(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        // Bone meal on a growing bush: let the bone meal grow it instead of trying to pick berries.
        return state.getValue(AGE) < RIPE && stack.is(Items.BONE_MEAL) ? InteractionResult.PASS : null;
    }

    @Override
    public InteractionResult onUseWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                              BlockHitResult hit) {
        if (state.getValue(AGE) < RIPE) {
            return InteractionResult.PASS;
        }

        int berries = BERRIES_PICKED + level.getRandom().nextInt(2);
        popResource(level, pos, new ItemStack(ModItems.FLOATBERRIES.get(), berries));
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
                0.8F + level.getRandom().nextFloat() * 0.4F);
        BlockState picked = state.setValue(AGE, 0);
        level.setBlock(pos, picked, Block.UPDATE_CLIENTS);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean canGrowWithBonemeal(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < RIPE;
    }

    @Override
    protected boolean isBonemealSuccessful(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    protected void growWithBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, RIPE), Block.UPDATE_CLIENTS);
    }
}
