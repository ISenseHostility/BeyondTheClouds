package cc.respawned.beyond_the_clouds.neoforge;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(BeyondTheClouds.MOD_ID)
public final class BeyondTheCloudsNeoForge {
    // Since Minecraft 26.1 the game picks each block's render layer from its textures; before that, NeoForge
    // reads it from the block models' render_type. Either way there is no client-only setup to do here.
    public BeyondTheCloudsNeoForge(IEventBus modBus) {
        modBus.addListener(BeyondTheCloudsNeoForge::register);
        modBus.addListener(BeyondTheCloudsNeoForge::buildCreativeTab);
    }

    /**
     * NeoForge posts this once per registry, blocks before items. Unlike Fabric and Forge, NeoForge doesn't call
     * {@link ModItems#addCompostingChances}: before Minecraft 26.3 it reads the chances from its compostables data
     * map, and since then they are part of the items.
     */
    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ModBlocks.BLOCKS.registerAll(helper::register));
        event.register(Registries.ITEM, helper -> ModItems.ITEMS.registerAll(helper::register));
    }

    private static void buildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        ModItems.creativeTabItems(event.getTabKey()).forEach(event::accept);
    }
}
