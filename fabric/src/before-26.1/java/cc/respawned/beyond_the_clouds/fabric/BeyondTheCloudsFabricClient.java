package cc.respawned.beyond_the_clouds.fabric;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/**
 * Sets the render layers of the see-through blocks. Before Minecraft 26.1 the game doesn't read them from the
 * block models (Forge and NeoForge do, from the models' {@code render_type}), so Fabric needs them set here.
 */
public final class BeyondTheCloudsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.FLOATBERRY_BUSH.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.UPDRAFT_COLUMN.get(), RenderType.translucent());
    }
}
