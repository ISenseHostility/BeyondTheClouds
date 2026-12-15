package cc.respawned.beyond_the_clouds;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class BeyondTheClouds {
    public static final String MOD_ID = "beyond_the_clouds";
    public static final Logger LOGGER = LogUtils.getLogger();

    private BeyondTheClouds() {
    }

    public static void init() {
        ModBlocks.init();
        ModItems.init();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
