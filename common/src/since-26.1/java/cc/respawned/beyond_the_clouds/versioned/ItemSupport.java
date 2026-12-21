package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Items, food and item use, which differ between Minecraft versions.
 * <p>
 * Minecraft 26.1 and newer: items name themselves through their properties, and food is a component.
 */
public final class ItemSupport {
    private ItemSupport() {
    }

    /** Sets the item's registry key, which the game needs before the item is created. */
    public static Item.Properties withId(Item.Properties properties, ResourceKey<Item> key) {
        return properties.setId(key);
    }

    /** The item form of {@code block}, named like the block. */
    public static BlockItem blockItem(Block block, Item.Properties properties) {
        return new BlockItem(block, properties.useBlockDescriptionPrefix());
    }

    /** An item that places {@code block}, named like an item of its own (as sweet berries are). */
    public static BlockItem namedBlockItem(Block block, Item.Properties properties) {
        return new BlockItem(block, properties.useItemDescriptionPrefix());
    }

    /** Makes the item a food that can be eaten even when full, and gives {@code effects} when eaten. */
    public static Item.Properties alwaysEdibleFood(Item.Properties properties, int nutrition, float saturation,
                                                   MobEffectInstance... effects) {
        return properties.food(new FoodProperties.Builder()
                        .nutrition(nutrition)
                        .saturationModifier(saturation)
                        .alwaysEdible()
                        .build(),
                Consumables.defaultFood()
                        .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effects)))
                        .build());
    }

    /**
     * Uses one of the item in {@code hand} up: a tool such as flint and steel loses durability, anything else is
     * consumed. Players in creative mode keep the item unchanged.
     */
    public static void useUp(ItemStack stack, Player player, InteractionHand hand) {
        if (stack.isDamageableItem()) {
            stack.hurtAndBreak(1, player, hand);
        } else {
            stack.consume(1, player);
        }
    }
}
