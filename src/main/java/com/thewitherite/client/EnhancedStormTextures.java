package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Selects the dimension-specific recolor of the CWSM Wither Storm textures.
 *
 * <p>Only textures living in CWSM's {@code textures/entity/wither_storm/}
 * directory are touched. Anything else (resource-pack overrides with custom paths,
 * April Fools textures, other mods) is returned unchanged.</p>
 */
public final class EnhancedStormTextures {
    private static final String CWSM_NAMESPACE = "witherstormmod";
    private static final String STORM_TEXTURE_DIR = "textures/entity/wither_storm/";
    private static final String OUR_TEXTURE_DIR = "textures/entity/wither_storm/";

    private static final String[] FOLDERS = {"overworld", "nether", "end"};

    private EnhancedStormTextures() {
    }

    public static ResourceLocation remap(WitherStormEntity storm, ResourceLocation original) {
        if (original == null || !CWSM_NAMESPACE.equals(original.getNamespace())) {
            return original;
        }
        String path = original.getPath();
        if (!path.startsWith(STORM_TEXTURE_DIR)) {
            return original;
        }
        String file = path.substring(STORM_TEXTURE_DIR.length());
        // Keep the original file name only for the known set; custom phase textures
        // fall back to the main body texture.
        if (!file.equals("wither_storm.png")
                && !file.equals("wither_storm_exploding.png")
                && !file.equals("wither_storm_pulse.png")
                && !file.equals("wither_storm_emissive_decal.png")
                && !file.equals("wither_storm_invulnerable.png")) {
            file = "wither_storm.png";
        }
        return new ResourceLocation(WitheriteMod.MOD_ID, OUR_TEXTURE_DIR + folder(storm) + "/" + file);
    }

    private static String folder(WitherStormEntity storm) {
        ResourceKey<Level> dimension = storm.level().dimension();
        if (dimension.equals(Level.OVERWORLD)) {
            return "overworld";
        }
        if (dimension.equals(Level.NETHER)) {
            return "nether";
        }
        if (dimension.equals(Level.END)) {
            return "end";
        }
        // Modded dimensions get a stable palette based on their id, so different
        // worlds visibly differ from each other.
        int index = Math.floorMod(dimension.location().hashCode(), FOLDERS.length);
        return FOLDERS[index];
    }
}
