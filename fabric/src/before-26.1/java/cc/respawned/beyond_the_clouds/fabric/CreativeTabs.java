package cc.respawned.beyond_the_clouds.fabric;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

/**
 * Adds items to vanilla creative tabs through Fabric API, whose events differ between Minecraft versions.
 * <p>
 * Before Minecraft 26.1: {@link ItemGroupEvents}.
 */
final class CreativeTabs {
    private CreativeTabs() {
    }

    /** Adds {@code items} to the end of {@code tab} each time its contents are built. */
    static void addToEnd(ResourceKey<CreativeModeTab> tab, Supplier<List<Item>> items) {
        ItemGroupEvents.modifyEntriesEvent(tab).register(entries -> items.get().forEach(entries::accept));
    }
}
