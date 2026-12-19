package cc.respawned.beyond_the_clouds.fabric;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Supplier;

/**
 * Adds items to vanilla creative tabs through Fabric API, whose events differ between Minecraft versions.
 * <p>
 * Minecraft 26.1 and newer: {@link CreativeModeTabEvents}.
 */
final class CreativeTabs {
    private CreativeTabs() {
    }

    /** Adds {@code items} to the end of {@code tab} each time its contents are built. */
    static void addToEnd(ResourceKey<CreativeModeTab> tab, Supplier<List<Item>> items) {
        CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> items.get().forEach(output::accept));
    }
}
