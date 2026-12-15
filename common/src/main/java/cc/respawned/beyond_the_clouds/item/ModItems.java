package cc.respawned.beyond_the_clouds.item;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.block.ModBlocks;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;
import java.util.function.Supplier;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BeyondTheClouds.MOD_ID, Registries.ITEM);

    /**
     * Floatberries are eaten for a short burst of levitation and, like sweet berries,
     * plant a floatberry bush when used on a block.
     */
    public static final RegistrySupplier<BlockItem> FLOATBERRIES = register("floatberries",
            properties -> new BlockItem(ModBlocks.FLOATBERRY_BUSH.get(), properties.useItemDescriptionPrefix()),
            () -> new Item.Properties()
                    .food(new FoodProperties.Builder()
                                    .nutrition(2)
                                    .saturationModifier(0.1F)
                                    .alwaysEdible()
                                    .build(),
                            floatberriesConsumable())
                    .arch$tab(CreativeModeTabs.FOOD_AND_DRINKS));

    public static final RegistrySupplier<BlockItem> GASEOUS_VENT =
            registerBlockItem("gaseous_vent", ModBlocks.GASEOUS_VENT, CreativeModeTabs.NATURAL_BLOCKS);

    public static final RegistrySupplier<BlockItem> ACTIVE_GASEOUS_VENT =
            registerBlockItem("active_gaseous_vent", ModBlocks.ACTIVE_GASEOUS_VENT, CreativeModeTabs.NATURAL_BLOCKS);

    private ModItems() {
    }

    public static void init() {
        ITEMS.register();
    }

    private static Consumable floatberriesConsumable() {
        return Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.LEVITATION, 200)))
                .build();
    }

    /**
     * Registers an item, setting its registry id on the properties so the id is only written once.
     */
    private static <T extends Item> RegistrySupplier<T> register(String name,
                                                                Function<Item.Properties, T> factory,
                                                                Supplier<Item.Properties> properties) {
        ResourceLocation id = BeyondTheClouds.id(name);
        return ITEMS.register(id, () -> factory.apply(properties.get().setId(ResourceKey.create(Registries.ITEM, id))));
    }

    /**
     * Registers the item form of a block. It is named after the block, so it shares the block's translation.
     */
    private static RegistrySupplier<BlockItem> registerBlockItem(String name,
                                                                 Supplier<? extends Block> block,
                                                                 ResourceKey<CreativeModeTab> tab) {
        return register(name,
                properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()),
                () -> new Item.Properties().arch$tab(tab));
    }
}
