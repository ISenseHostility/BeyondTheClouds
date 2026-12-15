package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;
import java.util.function.Supplier;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BeyondTheClouds.MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<FloatberryBushBlock> FLOATBERRY_BUSH = register("floatberry_bush",
            FloatberryBushBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH));

    public static final RegistrySupplier<GaseousVentBlock> GASEOUS_VENT = register("gaseous_vent",
            GaseousVentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));

    public static final RegistrySupplier<ActiveGaseousVentBlock> ACTIVE_GASEOUS_VENT = register("active_gaseous_vent",
            ActiveGaseousVentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .lightLevel(state -> ActiveGaseousVentBlock.LIGHT_LEVEL)
                    // Random ticks let a vent repair its updraft, and start one when the vent
                    // was placed by world generation (which never calls onPlace).
                    .randomTicks());

    public static final RegistrySupplier<UpdraftColumnBlock> UPDRAFT_COLUMN = register("updraft_column",
            UpdraftColumnBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .noLootTable()
                    .noTerrainParticles()
                    .noCollission()
                    .replaceable()
                    .pushReaction(PushReaction.DESTROY)
                    .sound(SoundType.EMPTY));

    private ModBlocks() {
    }

    public static void init() {
        BLOCKS.register();
    }

    /**
     * Registers a block, setting its registry id on the properties so the id is only written once.
     */
    private static <T extends Block> RegistrySupplier<T> register(String name,
                                                                 Function<BlockBehaviour.Properties, T> factory,
                                                                 Supplier<BlockBehaviour.Properties> properties) {
        ResourceLocation id = BeyondTheClouds.id(name);
        return BLOCKS.register(id, () -> factory.apply(properties.get().setId(ResourceKey.create(Registries.BLOCK, id))));
    }
}
