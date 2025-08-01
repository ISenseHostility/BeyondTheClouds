package cc.respawned.beyond_the_clouds;

import cc.respawned.beyond_the_clouds.block.ModBlocks;
import cc.respawned.beyond_the_clouds.item.ModItems;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public final class BeyondTheClouds {
    public static final String MOD_ID = "beyond_the_clouds";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init() {
        ModBlocks.init();
        ModItems.init();
    }
}
