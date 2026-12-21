package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * How likely an item is to raise a composter's level, which is kept differently between Minecraft versions.
 * <p>
 * Minecraft 26.3 and newer: the chance is the item's compostable component, set on its properties.
 */
public final class Composting {
    private Composting() {
    }

    /** Gives the item the chance of sweet berries: 30%. */
    public static Item.Properties lowChance(Item.Properties properties) {
        return properties.compostable(ContextIntProviders.COMPOSTABLE_LOW);
    }

    /** Nothing to do: {@link #lowChance} already made the chance part of the item. */
    public static void addLowChance(ItemLike item) {
    }
}
