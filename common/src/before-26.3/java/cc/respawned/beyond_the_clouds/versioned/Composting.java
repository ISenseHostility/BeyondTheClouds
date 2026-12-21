package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;

/**
 * How likely an item is to raise a composter's level, which is kept differently between Minecraft versions.
 * <p>
 * Before Minecraft 26.3: the composter keeps the chances in a map of items, which Fabric (whose composting registry
 * writes to the same map) and Forge read. NeoForge reads its compostables data map instead, which this mod fills
 * from {@code data/neoforge/data_maps/item/compostables.json}.
 */
public final class Composting {
    /** The chance of sweet berries. */
    private static final float LOW = 0.3F;

    private Composting() {
    }

    /** Nothing to set on the item: the chance is added to the composter by {@link #addLowChance} once it exists. */
    public static Item.Properties lowChance(Item.Properties properties) {
        return properties;
    }

    /** Gives {@code item} the chance of sweet berries: 30%. */
    public static void addLowChance(ItemLike item) {
        ComposterBlock.COMPOSTABLES.put(item.asItem(), LOW);
    }
}
