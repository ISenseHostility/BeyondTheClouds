package cc.respawned.beyond_the_clouds.forge;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

/**
 * The Forge entry point.
 * <p>
 * Before Minecraft 26.1: the mod's events, registration and creative tabs included, are posted on its mod bus.
 * Forge reads each block's render layer from the block models' {@code render_type}, so there is no client-only
 * setup to do here.
 */
@Mod(BeyondTheClouds.MOD_ID)
public final class BeyondTheCloudsForge {
    @SuppressWarnings("removal") // FMLJavaModLoadingContext.get() is how Forge 1.20.1 hands the mod bus out.
    public BeyondTheCloudsForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(BeyondTheCloudsForge::register);
        modBus.addListener(BeyondTheCloudsForge::buildCreativeTab);
    }

    /** Forge posts this once per registry, blocks before items. */
    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ModBlocks.BLOCKS.registerAll(helper::register));
        event.register(Registries.ITEM, helper -> {
            ModItems.ITEMS.registerAll(helper::register);
            ModItems.addCompostingChances();
        });
    }

    private static void buildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        ModItems.creativeTabItems(event.getTabKey()).forEach(event::accept);
    }
}
