package cc.respawned.beyond_the_clouds.neoforge;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import cc.respawned.beyond_the_clouds.block.ModBlocks;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(BeyondTheClouds.MOD_ID)
public final class BeyondTheCloudsNeoForge {
    public BeyondTheCloudsNeoForge() {
        // Run our common setup.
        BeyondTheClouds.init();

        IEventBus modEventBus = ModLoadingContext.get().getActiveContainer().getEventBus();

        modEventBus.addListener(this::clientSetup);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FLOATBERRY_BUSH.get(), ChunkSectionLayer.CUTOUT);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.UPDRAFT_COLUMN.get(), ChunkSectionLayer.TRANSLUCENT);
        });
    }
}
