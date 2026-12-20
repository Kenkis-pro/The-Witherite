package com.thewitherite.world;

import net.minecraft.network.chat.Component;

/**
 * Selectable world mode for a save. The mode is chosen while creating a world
 * (or with {@code /witherite mode}) and persisted in {@link WitheriteWorldData}.
 */
public enum WorldMode {
    STANDARD("standard"),
    STORY("story"),
    STUDY("study"),
    CHRISTMAS("christmas");

    private final String id;

    WorldMode(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public Component displayName() {
        return Component.translatable("world_mode.witherite." + this.id);
    }

    public Component description() {
        return Component.translatable("world_mode.witherite." + this.id + ".desc");
    }

    public static WorldMode byId(String id) {
        if (id != null) {
            for (WorldMode mode : values()) {
                if (mode.id.equalsIgnoreCase(id)) {
                    return mode;
                }
            }
        }
        return STANDARD;
    }

    public static WorldMode byOrdinal(int ordinal) {
        WorldMode[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return STANDARD;
        }
        return values[ordinal];
    }

    public WorldMode next() {
        WorldMode[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}
