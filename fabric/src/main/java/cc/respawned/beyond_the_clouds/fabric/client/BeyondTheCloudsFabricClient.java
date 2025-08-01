package cc.respawned.beyond_the_clouds.fabric.client;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;

public final class BeyondTheCloudsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // This entrypoint is suitable for setting up client-specific logic, such as rendering.
        BlockRenderLayerMap.putBlock(ModBlocks.FLOATBERRY_BUSH.get(), ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(ModBlocks.UPDRAFT_COLUMN.get(), ChunkSectionLayer.TRANSLUCENT);
    }
}
