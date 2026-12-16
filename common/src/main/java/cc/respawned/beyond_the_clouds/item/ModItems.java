package cc.respawned.beyond_the_clouds.item;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.registry.ModRegistrar;
import cc.respawned.beyond_the_clouds.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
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

    /**
     * Floatberries are eaten for a short burst of levitation and, like sweet berries,
     * plant a floatberry bush when used on a block.
     */
    public static final RegistryEntry<BlockItem> FLOATBERRIES = register("floatberries",
            properties -> new BlockItem(ModBlocks.FLOATBERRY_BUSH.get(), properties.useItemDescriptionPrefix()),
            () -> new Item.Properties()
                    .food(new FoodProperties.Builder()
                                    .nutrition(2)
                                    .saturationModifier(0.1F)
                                    .alwaysEdible()
                                    .build(),
                            floatberriesConsumable()),
            FOOD_AND_DRINKS);

    public static final RegistryEntry<BlockItem> GASEOUS_VENT =
            registerBlockItem("gaseous_vent", ModBlocks.GASEOUS_VENT, NATURAL_BLOCKS);

    public static final RegistryEntry<BlockItem> ACTIVE_GASEOUS_VENT =
            registerBlockItem("active_gaseous_vent", ModBlocks.ACTIVE_GASEOUS_VENT, NATURAL_BLOCKS);

    private ModItems() {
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
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(name));
    }

    private static Consumable floatberriesConsumable() {
        return Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.LEVITATION, 200)))
                .build();
    }

    /**
     * Declares an item that is shown in a creative tab, setting its registry id on the properties so the id is
     * only written once.
     */
    private static <T extends Item> RegistryEntry<T> register(String name,
                                                             Function<Item.Properties, T> factory,
                                                             Supplier<Item.Properties> properties,
                                                             ResourceKey<CreativeModeTab> tab) {
        RegistryEntry<T> entry = ITEMS.add(name, key -> factory.apply(properties.get().setId(key)));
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
                properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()),
                Item.Properties::new,
                tab);
    }
}
