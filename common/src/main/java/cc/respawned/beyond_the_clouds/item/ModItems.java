package cc.respawned.beyond_the_clouds.item;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.block.ModBlocks;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BeyondTheClouds.MOD_ID, Registries.ITEM);

    public static RegistrySupplier<Item> FLOATBERRIES;
    public static RegistrySupplier<Item> GASEOUS_VENT;
    public static RegistrySupplier<Item> ACTIVE_GASEOUS_VENT;

    public static void init() {
        FLOATBERRIES = register("floatberries", FloatberriesItem::new);
        GASEOUS_VENT = register("gaseous_vent", () -> new BlockItem(ModBlocks.GASEOUS_VENT.get(),
                new Item.Properties()
                        .setId(ResourceKey.create(Registries.ITEM,
                                ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, "gaseous_vent")))
                        .arch$tab(CreativeModeTabs.NATURAL_BLOCKS)
        ));
        ACTIVE_GASEOUS_VENT = register("active_gaseous_vent", () -> new BlockItem(ModBlocks.ACTIVE_GASEOUS_VENT.get(),
                new Item.Properties()
                        .setId(ResourceKey.create(Registries.ITEM,
                                ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, "active_gaseous_vent")))
                        .arch$tab(CreativeModeTabs.NATURAL_BLOCKS)
        ));

        ITEMS.register();
    }

    private static RegistrySupplier<Item> register(String name, Supplier<Item> item) {
        return ITEMS.register(ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, name), item);
    }
}
