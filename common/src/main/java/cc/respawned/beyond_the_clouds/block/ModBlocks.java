package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.registry.ModRegistrar;
import cc.respawned.beyond_the_clouds.registry.RegistryEntry;
import cc.respawned.beyond_the_clouds.versioned.BlockProperties;
import cc.respawned.beyond_the_clouds.versioned.BlockSounds;
import cc.respawned.beyond_the_clouds.versioned.PushReactions;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;
import java.util.function.Supplier;

public final class ModBlocks {
    /** Every block of the mod. The Fabric and NeoForge entry points register them. */
    public static final ModRegistrar<Block> BLOCKS = new ModRegistrar<>(Registries.BLOCK);

    public static final RegistryEntry<FloatberryBushBlock> FLOATBERRY_BUSH = register("floatberry_bush",
            FloatberryBushBlock::new,
            () -> BlockProperties.copy(Blocks.SWEET_BERRY_BUSH));

    public static final RegistryEntry<GaseousVentBlock> GASEOUS_VENT = register("gaseous_vent",
            GaseousVentBlock::new,
            () -> BlockProperties.copy(Blocks.STONE));

    public static final RegistryEntry<ActiveGaseousVentBlock> ACTIVE_GASEOUS_VENT = register("active_gaseous_vent",
            ActiveGaseousVentBlock::new,
            () -> BlockProperties.copy(Blocks.STONE)
                    .lightLevel(state -> ActiveGaseousVentBlock.LIGHT_LEVEL)
                    // Random ticks let a vent repair its updraft, and start one when the vent
                    // was placed by world generation (which never calls onPlace).
                    .randomTicks());

    public static final RegistryEntry<UpdraftColumnBlock> UPDRAFT_COLUMN = register("updraft_column",
            UpdraftColumnBlock::new,
            () -> {
                BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                        .noOcclusion()
                        .noLootTable()
                        .replaceable()
                        .pushReaction(PushReactions.BREAK);
                BlockProperties.noTerrainParticles(properties);
                BlockProperties.noCollision(properties);
                return BlockSounds.silent(properties);
            });

    private ModBlocks() {
    }

    /**
     * Declares a block, setting its registry id on the properties so the id is only written once.
     */
    private static <T extends Block> RegistryEntry<T> register(String name,
                                                              Function<BlockBehaviour.Properties, T> factory,
                                                              Supplier<BlockBehaviour.Properties> properties) {
        return BLOCKS.add(name, key -> factory.apply(BlockProperties.withId(properties.get(), key)));
    }
}
