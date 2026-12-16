package cc.respawned.beyond_the_clouds.fabric;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BeyondTheCloudsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // Blocks first: the items for blocks look their block up when they are created.
        ModBlocks.BLOCKS.registerAll((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        ModItems.ITEMS.registerAll((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));

        for (var tab : ModItems.creativeTabs()) {
            CreativeModeTabEvents.modifyOutputEvent(tab)
                    .register(output -> ModItems.creativeTabItems(tab).forEach(output::accept));
        }
    }
}
