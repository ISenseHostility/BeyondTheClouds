package cc.respawned.beyond_the_clouds.neoforge;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import net.neoforged.fml.common.Mod;

@Mod(BeyondTheClouds.MOD_ID)
public final class BeyondTheCloudsNeoForge {
    public BeyondTheCloudsNeoForge() {
        // Run our common setup.
        // Since Minecraft 26.1 the game picks each block's render layer from its textures, so there is
        // no client-only setup to do here.
        BeyondTheClouds.init();
    }
}
