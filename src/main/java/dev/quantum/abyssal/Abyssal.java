package dev.quantum.abyssal;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entry point for ABYSSAL. */
public final class Abyssal implements ModInitializer {
    public static final String MOD_ID = "abyssal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("ABYSSAL is awakening beneath the waves...");
    }
}
