package com.thewitherite.client;

import com.thewitherite.network.ModNetwork;
import com.thewitherite.network.StoryActionMessage;
import net.minecraft.client.Minecraft;

/** Client cache of the server's Story Mode state. */
public final class ClientStory {
    private static volatile boolean active;
    private static volatile int stage;
    private static volatile int cutscene;
    private static volatile boolean pendingStart;

    private ClientStory() {
    }

    public static void set(boolean active, int stage, int cutscene) {
        ClientStory.active = active;
        ClientStory.stage = stage;
        ClientStory.cutscene = cutscene;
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
