package com.thewitherite.client;

import com.thewitherite.config.WitheriteConfig;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

/**
 * Client-only config registration: wires "The Witherite options" into the
 * Mods list config button and prepares the world mode selection hooks.
 */
public final class ClientConfig {
    private ClientConfig() {
    }

    public static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) ->
                        new WitheriteConfigScreen(parent)));
    }
}
