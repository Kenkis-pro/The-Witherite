package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client glue for Story Mode: the Title Screen button, the pending start
 * handshake and opening/closing the cutscene screen from synced state.
 */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StoryClientEvents {
    private static int shownCutscene;

    private StoryClientEvents() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen titleScreen)) {
            return;
        }
        // Backing out of the world-creation flow returns to the title screen.
        ClientStory.clearPendingStart();

        Button button = Button.builder(
                        Component.translatable("screen.witherite.title.story_mode"),
                        b -> Minecraft.getInstance().setScreen(new StoryModeScreen(titleScreen)))
                .bounds(titleScreen.width / 2 - 100, titleScreen.height / 4 + 48 + 108, 200, 20)
                .build();
        event.addListener(button);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            shownCutscene = 0;
            return;
        }

        // Start Story Mode in the world the player just entered.
        if (ClientStory.hasPendingStart() && minecraft.getConnection() != null) {
            ClientStory.clearPendingStart();
            ClientStory.sendAction("start", 0);
        }

        int cutscene = ClientStory.isActive() ? ClientStory.cutscene() : 0;
        if (cutscene > 0) {
            if (!(minecraft.screen instanceof StoryCutsceneScreen screen) || screen.cutsceneId() != cutscene) {
                minecraft.setScreen(new StoryCutsceneScreen(cutscene));
                shownCutscene = cutscene;
            }
        } else if (minecraft.screen instanceof StoryCutsceneScreen) {
            minecraft.setScreen(null);
            shownCutscene = 0;
        }
    }
}
