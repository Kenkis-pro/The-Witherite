package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import com.thewitherite.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import nonamecrackers2.witherstormmod.client.renderer.entity.WitherStormRenderer;

/** Client-only renderer registration. */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.STORM_STAR.get(), StormStarRenderer::new);
        event.registerEntityRenderer(ModEntities.WITHERITE_WITHER_STORM.get(), WitherStormRenderer::new);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "story_objective", StoryHudOverlay::render);
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "story_subtitles", ClientSubtitles::render);
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "chrono_slow", ClientTimeSlow::render);
    }
}
