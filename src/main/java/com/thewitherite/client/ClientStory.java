package com.thewitherite.client;

import com.thewitherite.network.ModNetwork;
import com.thewitherite.network.StoryActionMessage;
import com.thewitherite.story.StorySkin;
import com.thewitherite.world.WorldMode;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Client cache of the server's Story Mode, world mode, lore and Study Mode state. */
public final class ClientStory {
    private static volatile boolean active;
    private static volatile int stage;
    private static volatile int cutscene;
    private static volatile int syncedSkin;
    private static volatile int requestedSkin = -1;
    private static volatile int worldMode;
    private static volatile int loreMask;
    private static volatile int studyProgress;
    private static volatile boolean studyComplete;
    private static volatile boolean pendingStart;
    private static boolean skinPreferenceLoaded;

    private ClientStory() {
    }

    public static void set(boolean active, int stage, int cutscene, int skin) {
        set(active, stage, cutscene, skin, worldMode, loreMask, studyProgress, studyComplete);
    }

    public static void set(boolean active, int stage, int cutscene, int skin, int worldMode,
                           int loreMask, int studyProgress, boolean studyComplete) {
        ClientStory.active = active;
        ClientStory.stage = stage;
        ClientStory.cutscene = cutscene;
        ClientStory.syncedSkin = skin;
        ClientStory.worldMode = worldMode;
        ClientStory.loreMask = loreMask;
        ClientStory.studyProgress = studyProgress;
        ClientStory.studyComplete = studyComplete;
    }

    /** The locally selected story skin, falling back to the server-synced one. */
    public static int skin() {
        loadSkinPreference();
        return requestedSkin >= 0 ? requestedSkin : syncedSkin;
    }

    public static int requestedSkin() {
        loadSkinPreference();
        return requestedSkin;
    }

    /** Selects a story skin locally, persists it and sends it to the server when possible. */
    public static void requestSkin(int ordinal) {
        int clamped = StorySkin.byOrdinal(ordinal).ordinal();
        requestedSkin = clamped;
        saveSkinPreference(clamped);
        if (Minecraft.getInstance().getConnection() != null) {
            sendAction("skin", clamped);
        }
    }

    private static Path skinFile() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("thewitherite_story_skin.txt");
    }

    private static void loadSkinPreference() {
        if (skinPreferenceLoaded) {
            return;
        }
        skinPreferenceLoaded = true;
        try {
            Path path = skinFile();
            if (Files.isRegularFile(path)) {
                String text = Files.readString(path, StandardCharsets.UTF_8).trim();
                int parsed = Integer.parseInt(text);
                if (parsed >= 0 && parsed < StorySkin.values().length) {
                    requestedSkin = parsed;
                }
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    private static void saveSkinPreference(int ordinal) {
        try {
            Path path = skinFile();
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, Integer.toString(ordinal), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ignored) {
        }
    }

    public static int loreMask() {
        return loreMask;
    }

    public static int studyProgress() {
        return studyProgress;
    }

    public static boolean studyComplete() {
        return studyComplete;
    }

    public static WorldMode mode() {
        return WorldMode.byOrdinal(worldMode);
    }

    public static boolean isActive() {
        return active;
    }

    public static int stage() {
        return stage;
    }

    public static int cutscene() {
        return cutscene;
    }

    public static void requestStart() {
        pendingStart = true;
    }

    public static boolean hasPendingStart() {
        return pendingStart;
    }

    public static void clearPendingStart() {
        pendingStart = false;
    }

    public static void sendAction(String action, int value) {
        if (Minecraft.getInstance().getConnection() != null) {
            ModNetwork.CHANNEL.sendToServer(new StoryActionMessage(action, value));
        }
    }

    /** Called by the cutscene screen when it finishes, before the server answers. */
    public static void markCutsceneDoneLocally(int id) {
        if (cutscene == id) {
            cutscene = 0;
        }
    }
}
