package cc.respawned.beyond_the_clouds.forge;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

/**
 * The Forge entry point.
 * <p>
 * Minecraft 26.1 and newer: each event has a bus of its own, and the mod's events are found through its bus group.
 * The game picks each block's render layer from its textures, so there is no client-only setup to do here.
 */
@Mod(BeyondTheClouds.MOD_ID)
public final class BeyondTheCloudsForge {
    public BeyondTheCloudsForge(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(BeyondTheCloudsForge::register);
        BuildCreativeModeTabContentsEvent.BUS.addListener(BeyondTheCloudsForge::buildCreativeTab);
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
