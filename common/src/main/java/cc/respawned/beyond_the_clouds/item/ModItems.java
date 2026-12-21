package cc.respawned.beyond_the_clouds.item;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.registry.ModRegistrar;
import cc.respawned.beyond_the_clouds.registry.RegistryEntry;
import cc.respawned.beyond_the_clouds.versioned.Composting;
import cc.respawned.beyond_the_clouds.versioned.Ids;
import cc.respawned.beyond_the_clouds.versioned.ItemSupport;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ModItems {
    /** Every item of the mod. The Fabric and NeoForge entry points register them, after the blocks. */
    public static final ModRegistrar<Item> ITEMS = new ModRegistrar<>(Registries.ITEM);

    // Vanilla keeps the keys in CreativeModeTabs private, so the tabs are named by their ids.
    private static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS = vanillaTab("food_and_drinks");
    private static final ResourceKey<CreativeModeTab> NATURAL_BLOCKS = vanillaTab("natural_blocks");

    /** The items each vanilla creative tab shows, in order. Declared before the items, which add to it. */
    private static final Map<ResourceKey<CreativeModeTab>, List<Supplier<? extends Item>>> CREATIVE_TAB_ITEMS =
            new LinkedHashMap<>();

    /** How long a floatberry's levitation lasts: 10 seconds, which lifts a player about 10 blocks. */
    private static final int FLOATBERRY_LEVITATION_TICKS = 200;
    /**
     * How long a floatberry's slow falling lasts: 5 seconds longer than the levitation, so whoever ate it floats
     * back down instead of falling. Slow falling has no effect while levitation lifts them.
     */
    private static final int FLOATBERRY_SLOW_FALLING_TICKS = FLOATBERRY_LEVITATION_TICKS + 100;

    /**
     * Floatberries are eaten for a short burst of levitation and, like sweet berries,
     * plant a floatberry bush when used on a block.
     */
    public static final RegistryEntry<BlockItem> FLOATBERRIES = register("floatberries",
            properties -> ItemSupport.namedBlockItem(ModBlocks.FLOATBERRY_BUSH.get(), properties),
            () -> Composting.lowChance(ItemSupport.alwaysEdibleFood(new Item.Properties(), 2, 0.1F,
                    new MobEffectInstance(MobEffects.LEVITATION, FLOATBERRY_LEVITATION_TICKS),
                    new MobEffectInstance(MobEffects.SLOW_FALLING, FLOATBERRY_SLOW_FALLING_TICKS))),
            FOOD_AND_DRINKS);

    public static final RegistryEntry<BlockItem> GASEOUS_VENT =
            registerBlockItem("gaseous_vent", ModBlocks.GASEOUS_VENT, NATURAL_BLOCKS);

    public static final RegistryEntry<BlockItem> ACTIVE_GASEOUS_VENT =
            registerBlockItem("active_gaseous_vent", ModBlocks.ACTIVE_GASEOUS_VENT, NATURAL_BLOCKS);

    private ModItems() {
    }

    /**
     * Gives the items their composting chances where the game keeps those apart from the items: in the composter's
     * map, before Minecraft 26.3. Fabric and Forge call this once the items are registered. NeoForge reads the chances
     * from its compostables data map instead, and since 26.3 they are part of the items.
     */
    public static void addCompostingChances() {
        Composting.addLowChance(FLOATBERRIES.get());
    }

    /** The vanilla creative tabs that show items of this mod. */
    public static Set<ResourceKey<CreativeModeTab>> creativeTabs() {
        return CREATIVE_TAB_ITEMS.keySet();
    }

    /** This mod's items that {@code tab} shows, to be added to the end of its contents. */
    public static List<Item> creativeTabItems(ResourceKey<CreativeModeTab> tab) {
        return CREATIVE_TAB_ITEMS.getOrDefault(tab, List.of()).stream().<Item>map(Supplier::get).toList();
    }

    private static ResourceKey<CreativeModeTab> vanillaTab(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.vanilla(name));
    }

    /**
     * Declares an item that is shown in a creative tab, setting its registry id on the properties so the id is
     * only written once.
     */
    private static <T extends Item> RegistryEntry<T> register(String name,
                                                             Function<Item.Properties, T> factory,
                                                             Supplier<Item.Properties> properties,
                                                             ResourceKey<CreativeModeTab> tab) {
        RegistryEntry<T> entry = ITEMS.add(name, key -> factory.apply(ItemSupport.withId(properties.get(), key)));
        CREATIVE_TAB_ITEMS.computeIfAbsent(tab, t -> new ArrayList<>()).add(entry);
        return entry;
    }

    /**
     * Declares the item form of a block. It is named after the block, so it shares the block's translation.
     */
    private static RegistryEntry<BlockItem> registerBlockItem(String name,
                                                              Supplier<? extends Block> block,
                                                              ResourceKey<CreativeModeTab> tab) {
        return register(name,
                properties -> ItemSupport.blockItem(block.get(), properties),
                Item.Properties::new,
                tab);
    }
}
