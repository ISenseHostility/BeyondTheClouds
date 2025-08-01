package cc.respawned.beyond_the_clouds.block;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BeyondTheClouds.MOD_ID, Registries.BLOCK);

    public static RegistrySupplier<Block> FLOATBERRY_BUSH;
    public static RegistrySupplier<Block> GASEOUS_VENT;
    public static RegistrySupplier<Block> ACTIVE_GASEOUS_VENT;
    public static RegistrySupplier<Block> UPDRAFT_COLUMN;

    public static void init() {
        FLOATBERRY_BUSH = register("floatberry_bush", FloatberryBushBlock::new);
        GASEOUS_VENT = register("gaseous_vent", GaseousVentBlock::new);
        ACTIVE_GASEOUS_VENT = register("active_gaseous_vent", ActiveGaseousVentBlock::new);
        UPDRAFT_COLUMN = register("updraft_column", UpdraftColumnBlock::new);

        BLOCKS.register();
    }

    private static RegistrySupplier<Block> register(String name, Supplier<Block> block) {
        return BLOCKS.register(ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, name), block);
    }

    private static BlockBehaviour.Properties propertiesFor(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, name)));
    }
}
