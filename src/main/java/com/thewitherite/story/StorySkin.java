package com.thewitherite.story;

import com.thewitherite.WitheriteMod;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Selectable player skins for Story Mode: Chell, GLaDOS, Cave Johnson and
 * Caroline. The skins are ordinary 64x64 player-model textures stored under
 * {@code assets/witherite/textures/entity/skin/}.
 */
public enum StorySkin {
    CHELL("chell", "Chell"),
    GLADOS("glados", "GLaDOS"),
    CAVE_JOHNSON("cave_johnson", "Cave Johnson"),
    CAROLINE("caroline", "Caroline");

    private final String id;
    private final String englishName;

    StorySkin(String id, String englishName) {
        this.id = id;
        this.englishName = englishName;
    }

    public String id() {
        return this.id;
    }

    public String englishName() {
        return this.englishName;
    }

    public ResourceLocation texture() {
        return new ResourceLocation(WitheriteMod.MOD_ID, "textures/entity/skin/" + this.id + ".png");
    }

    public Component displayName() {
        return Component.translatable("skin.witherite." + this.id);
    }

    public Component description() {
        return Component.translatable("screen.witherite.story_mode.skin." + this.id);
    }

    public StorySkin cycle(int direction) {
        StorySkin[] values = values();
        int index = (this.ordinal() + direction) % values.length;
        if (index < 0) {
            index += values.length;
        }
        return values[index];
    }

    public static StorySkin byOrdinal(int ordinal) {
        StorySkin[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return CHELL;
        }
        return values[ordinal];
    }

    public static StorySkin byId(String id) {
        if (id != null) {
            for (StorySkin skin : values()) {
                if (skin.id.equals(id)) {
                    return skin;
                }
            }
        }
        return CHELL;
    }
}
