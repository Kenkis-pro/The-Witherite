package com.thewitherite.client;

import com.thewitherite.world.WitheriteDifficulty;

/** Client cache of the server's witherite difficulty. */
public final class ClientDifficulty {
    private static volatile WitheriteDifficulty current = WitheriteDifficulty.NORMAL;

    private ClientDifficulty() {
    }

    public static WitheriteDifficulty get() {
        return current;
    }

    public static void set(WitheriteDifficulty difficulty) {
        current = difficulty;
    }
}
