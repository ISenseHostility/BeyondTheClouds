package cc.respawned.beyond_the_clouds.fabric;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BeyondTheCloudsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // Blocks first: the items for blocks look their block up when they are created.
        ModBlocks.BLOCKS.registerAll((key, block) -> Registry.register(BuiltInRegistries.BLOCK, key, block));
        ModItems.ITEMS.registerAll((key, item) -> Registry.register(BuiltInRegistries.ITEM, key, item));
        ModItems.addCompostingChances();

        for (var tab : ModItems.creativeTabs()) {
            CreativeTabs.addToEnd(tab, () -> ModItems.creativeTabItems(tab));
        }
    }
}
