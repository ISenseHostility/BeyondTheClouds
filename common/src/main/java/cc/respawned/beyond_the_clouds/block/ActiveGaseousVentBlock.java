package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ActiveGaseousVentBlock extends Block {
    private static final int TICK_DELAY = 10;
    private static final int MAX_HEIGHT = 11;

    public ActiveGaseousVentBlock(Properties properties) {
        super(properties);
    }

    public ActiveGaseousVentBlock() {
        this(Properties.ofFullCopy(Blocks.STONE)
                .setId(ResourceKey.create(Registries.BLOCK,
                        ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, "active_gaseous_vent")))
        );
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean moved) {
        if (!world.isClientSide) {
            world.scheduleTick(pos, this, TICK_DELAY);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos().set(pos);
        for (int i = 1; i <= MAX_HEIGHT; i++) {
            m.move(Direction.UP);
            BlockState above = world.getBlockState(m);

            if (above.is(ModBlocks.UPDRAFT_COLUMN.get())) {
                continue;
            }

            else if (above.isAir()) {
                world.setBlock(m, ModBlocks.UPDRAFT_COLUMN.get().defaultBlockState(), 3);
            }

            else {
                break;
            }
        }

        // keep the cycle going
        world.scheduleTick(pos, this, TICK_DELAY);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        // Optional: spawn particles or play ambient sound
        if (random.nextInt(100) == 0) {
            world.playSound(null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.5F + random.nextFloat() * 0.5F, 1.0F);
        }
    }
}
