package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import com.thewitherite.config.WitheriteConfig;
import com.thewitherite.world.WorldMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;

/**
 * Client glue for Story Mode: title screen buttons (Story Mode and
 * "The Witherite options"), the world mode selector on the world creation
 * screen, the pending start handshake and opening the cutscene screen.
 */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StoryClientEvents {
    private static int shownCutscene;
    private static WorldMode selectedWorldMode;
    private static boolean sawCreateWorld;
    private static Object lastConnection;
    private static int sentSkin = -1;
    private static Button createWorldModeButton;

    private StoryClientEvents() {
    }

    public static WorldMode selectedWorldMode() {
        if (selectedWorldMode == null) {
            selectedWorldMode = WorldMode.byId(WitheriteConfig.defaultWorldMode());
        }
        return selectedWorldMode;
    }

    public static void setSelectedWorldMode(WorldMode mode) {
        selectedWorldMode = mode == null ? WorldMode.STANDARD : mode;
    }

    private static Component modeButtonLabel(WorldMode mode) {
        return Component.translatable("screen.witherite.create_world.mode", mode.displayName());
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof TitleScreen titleScreen) {
            // Backing out of the world-creation flow returns to the title screen.
            ClientStory.clearPendingStart();
            sawCreateWorld = false;

            int cx = titleScreen.width / 2;
            int baseY = titleScreen.height / 4 + 48;
            Button story = Button.builder(
                            Component.translatable("screen.witherite.title.story_mode"),
                            b -> Minecraft.getInstance().setScreen(new StoryModeScreen(titleScreen)))
                    .bounds(cx - 100, baseY + 108, 200, 20)
                    .build();
            event.addListener(story);

            if (WitheriteConfig.showOptionsButton()) {
                Button options = Button.builder(
                                Component.translatable("screen.witherite.title.options"),
                                b -> Minecraft.getInstance().setScreen(new WitheriteConfigScreen(titleScreen)))
                        .bounds(cx - 100, baseY + 132, 200, 20)
                        .tooltip(Tooltip.create(Component.translatable("screen.witherite.options.footer")))
                        .build();
                event.addListener(options);
            }
        } else if (event.getScreen() instanceof CreateWorldScreen createWorld) {
            sawCreateWorld = true;
            if (!WitheriteConfig.enableWorldModes() || !WitheriteConfig.showWorldModeButton()) {
                return;
            }
            WorldMode mode = selectedWorldMode();
            createWorldModeButton = Button.builder(modeButtonLabel(mode), b -> {
                        WorldMode next = selectedWorldMode().next();
                        setSelectedWorldMode(next);
                        b.setMessage(modeButtonLabel(next));
                        b.setTooltip(Tooltip.create(next.displayName().copy()
                                .append(Component.literal("\n"))
                                .append(next.description())));
                    })
                    .bounds(createWorld.width - 174, 6, 168, 20)
                    .tooltip(Tooltip.create(mode.displayName().copy()
                            .append(Component.literal("\n"))
                            .append(mode.description())))
                    .build();
            event.addListener(createWorldModeButton);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            shownCutscene = 0;
            if (minecraft.getConnection() == null) {
                lastConnection = null;
                sentSkin = -1;
            }
            if (minecraft.screen instanceof TitleScreen) {
                sawCreateWorld = false;
            }
            return;
        }

        // Send the chosen story skin once per connection.
        Object connection = minecraft.getConnection();
        if (connection != lastConnection) {
            lastConnection = connection;
            sentSkin = -1;
        }
        int requestedSkin = ClientStory.requestedSkin();
        if (requestedSkin >= 0 && sentSkin != requestedSkin) {
            sentSkin = requestedSkin;
            ClientStory.sendAction("skin", requestedSkin);
        }

        // Start Story Mode in the world the player just entered.
        if (ClientStory.hasPendingStart() && minecraft.getConnection() != null) {
            ClientStory.clearPendingStart();
            ClientStory.sendAction("start", 0);
        }

        // Apply the world mode selected on the Create World screen to the fresh world.
        if (sawCreateWorld && minecraft.getConnection() != null) {
            sawCreateWorld = false;
            ClientStory.sendAction("world_mode", selectedWorldMode().ordinal());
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

    /** Reflection fallback used only if a Forge version exposes the screen differently. */
    @SuppressWarnings("unused")
    private static int widthOf(Object screen) {
        try {
            Field field = screen.getClass().getField("width");
            return field.getInt(screen);
        } catch (ReflectiveOperationException ignored) {
            return 320;
        }
    }
}
