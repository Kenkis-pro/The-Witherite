package com.thewitherite.world;

import net.minecraft.network.chat.Component;

/** Global challenge levels added by the witherite mode. */
public enum WitheriteDifficulty {
    NORMAL("normal"),
    HARD("hard"),
    IMPOSSIBLE("impossible");

    private final String id;

    WitheriteDifficulty(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public static WitheriteDifficulty byId(String id) {
        for (WitheriteDifficulty value : values()) {
            if (value.id.equalsIgnoreCase(id)) {
                return value;
            }
        }
        return NORMAL;
    }

    public Component displayName() {
        return Component.translatable("message.witherite.difficulty." + this.id);
    }

    public boolean atLeast(WitheriteDifficulty other) {
        return this.ordinal() >= other.ordinal();
    }
}
