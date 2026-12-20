package com.thewitherite.client;

import com.thewitherite.story.StorySkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Resolves the Story Mode player skin used by the {@code PlayerRendererMixin}.
 * Only the local story player wears the selected skin, so other players keep
 * their normal Mojang skins.
 */
public final class ClientSkins {
    private ClientSkins() {
    }

    public static ResourceLocation textureFor(AbstractClientPlayer player) {
        Minecraft minecraft = Minecraft.getInstance();
        if (player == null || player != minecraft.player) {
            return null;
        }
        if (!ClientStory.isActive()) {
            return null;
        }
        if (!com.thewitherite.config.WitheriteConfig.customStorySkins()) {
            return null;
        }
        return StorySkin.byOrdinal(ClientStory.skin()).texture();
    }
}
