package cc.respawned.beyond_the_clouds.neoforge;

import cc.respawned.beyond_the_clouds.BeyondTheClouds;
import net.neoforged.fml.common.Mod;

@Mod(BeyondTheClouds.MOD_ID)
public final class BeyondTheCloudsNeoForge {
    public BeyondTheCloudsNeoForge() {
        // Run our common setup.
        // Block render layers come from the "render_type" field in the block model JSON on NeoForge,
        // so there is no client-only setup to do here.
        BeyondTheClouds.init();
    }
}
