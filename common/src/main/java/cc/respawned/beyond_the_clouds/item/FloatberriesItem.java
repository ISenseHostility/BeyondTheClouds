package cc.respawned.beyond_the_clouds.item;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class FloatberriesItem extends Item {

    public FloatberriesItem() {
        super(new Properties()
                .setId(ResourceKey.create(Registries.ITEM,
                        ResourceLocation.fromNamespaceAndPath(BeyondTheClouds.MOD_ID, "floatberries")))
                .food(new FoodProperties.Builder()
                        .nutrition(2)
                        .saturationModifier(0.1F)
                        .alwaysEdible()
                        .build())
                .arch$tab(CreativeModeTabs.FOOD_AND_DRINKS));
    }

    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        BlockPos pos = useOnContext.getClickedPos();
        BlockState state = useOnContext.getLevel().getBlockState(pos);

        if (state == Blocks.GRASS_BLOCK.defaultBlockState()) {
            BlockPos bushPos = new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ());
            BlockState potentialBushState = useOnContext.getLevel().getBlockState(bushPos);

            if (potentialBushState == Blocks.AIR.defaultBlockState()) {
                useOnContext.getLevel().setBlock(bushPos, ModBlocks.FLOATBERRY_BUSH.get().defaultBlockState(), 3);
                useOnContext.getItemInHand().shrink(1);

                return InteractionResult.SUCCESS;
            }

            return InteractionResult.FAIL;
        }

        return InteractionResult.PASS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity livingEntity) {
        livingEntity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200, 0, false, true));

        return super.finishUsingItem(itemStack, level, livingEntity);
    }

    // todo drift ray?
    @Override
    public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity livingEntity, InteractionHand interactionHand) {
        return super.interactLivingEntity(itemStack, player, livingEntity, interactionHand);
    }
}
