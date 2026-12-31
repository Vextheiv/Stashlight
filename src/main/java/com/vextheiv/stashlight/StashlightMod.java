package com.vextheiv.stashlight;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class StashlightMod implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("Stashlight");

    @Override
    public void onInitializeClient() {
        Config.load();
    }
}
