package cc.respawned.beyond_the_clouds.versioned;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Items, food and item use, which differ between Minecraft versions.
 * <p>
 * Minecraft 1.21.1: food is a component with its effects built in, and items that place a block but have a name
 * of their own are {@link ItemNameBlockItem}s.
 */
public final class ItemSupport {
    private ItemSupport() {
    }

    /** Items don't know their registry key on this version, so there is nothing to set. */
    public static Item.Properties withId(Item.Properties properties, ResourceKey<Item> key) {
        return properties;
    }

    /** The item form of {@code block}, named like the block. */
    public static BlockItem blockItem(Block block, Item.Properties properties) {
        return new BlockItem(block, properties);
    }

    /** An item that places {@code block}, named like an item of its own (as sweet berries are). */
    public static BlockItem namedBlockItem(Block block, Item.Properties properties) {
        return new ItemNameBlockItem(block, properties);
    }

    /** Makes the item a food that can be eaten even when full, and gives {@code effects} when eaten. */
    public static Item.Properties alwaysEdibleFood(Item.Properties properties, int nutrition, float saturation,
                                                   MobEffectInstance... effects) {
        FoodProperties.Builder food = new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturation)
                .alwaysEdible();
        for (MobEffectInstance effect : effects) {
            food.effect(effect, 1.0F);
        }
        return properties.food(food.build());
    }

    /**
     * Uses one of the item in {@code hand} up: a tool such as flint and steel loses durability, anything else is
     * consumed. Players in creative mode keep the item unchanged.
     */
    public static void useUp(ItemStack stack, Player player, InteractionHand hand) {
        if (stack.isDamageableItem()) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        } else {
            stack.consume(1, player);
        }
    }
}
