package com.thewitherite.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * All player-facing settings of The Witherite, shown in the dedicated
 * {@code The Witherite options} screen. The options are split into three
 * Forge config files (client, common and server) so that visual preferences
 * stay local while gameplay rules live on the server.
 */
public final class WitheriteConfig {
    public enum Kind {
        BOOLEAN,
        INTEGER,
        DOUBLE,
        CHOICE
    }

    /** One editable row in the options screen. */
    public record Option(String category, String langKey, Kind kind, ForgeConfigSpec.ConfigValue<?> value,
                         double min, double max, List<String> choices) {
        public String nameKey() {
            return "config.witherite." + this.langKey.replace('.', '_');
        }

        public String tooltipKey() {
            return this.nameKey() + ".tooltip";
        }
    }

    // ------------------------------------------------------------------
    // Specs
    // ------------------------------------------------------------------
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec SERVER_SPEC;

    public static final List<Option> OPTIONS = new ArrayList<>();

    // Client - Story HUD and interface
    public static final ForgeConfigSpec.BooleanValue CUSTOM_STORY_SKINS;
    public static final ForgeConfigSpec.BooleanValue STORY_HUD_ENABLED;
    public static final ForgeConfigSpec.IntValue STORY_HUD_SCALE;
    public static final ForgeConfigSpec.BooleanValue SHOW_SUBTITLES;
    public static final ForgeConfigSpec.BooleanValue SHOW_STUDY_SUBTITLES;
    public static final ForgeConfigSpec.BooleanValue STORY_RADIO_CHAT;
    public static final ForgeConfigSpec.BooleanValue SHOW_OPTIONS_BUTTON;
    public static final ForgeConfigSpec.BooleanValue SHOW_WORLD_MODE_BUTTON;
    public static final ForgeConfigSpec.BooleanValue LORE_CODEX_HINTS;
    public static final ForgeConfigSpec.IntValue SUBTITLE_SIZE;

    // Client - animations, particles and festive visuals
    public static final ForgeConfigSpec.BooleanValue ANIMATED_CUTSCENES;
    public static final ForgeConfigSpec.IntValue CUTSCENE_ACT_SPEED;
    public static final ForgeConfigSpec.BooleanValue REDUCED_FLASHES;
    public static final ForgeConfigSpec.BooleanValue PORTAL_PARTICLES;
    public static final ForgeConfigSpec.IntValue PORTAL_RENDER_DISTANCE;
    public static final ForgeConfigSpec.BooleanValue PORTAL_GUN_HUD;
    public static final ForgeConfigSpec.BooleanValue GEL_PARTICLES;
    public static final ForgeConfigSpec.IntValue GEL_PARTICLE_DENSITY;
    public static final ForgeConfigSpec.BooleanValue GEL_SHADERS;
    public static final ForgeConfigSpec.BooleanValue CHRISTMAS_SNOW;
    public static final ForgeConfigSpec.BooleanValue CHRISTMAS_MOB_HATS;
    public static final ForgeConfigSpec.BooleanValue CHRISTMAS_BELLS;
    public static final ForgeConfigSpec.BooleanValue STUDIO_AMBIENCE;

    // Common - gameplay features
    public static final ForgeConfigSpec.BooleanValue ENABLE_PORTAL_GUN;
    public static final ForgeConfigSpec.BooleanValue ENABLE_PORTAL_GUN_MODIFIERS;
    public static final ForgeConfigSpec.IntValue PORTAL_GUN_RANGE;
    public static final ForgeConfigSpec.IntValue PORTAL_GUN_COOLDOWN;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WORLD_MODES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STUDY_MODE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LORE_CODEX;
    public static final ForgeConfigSpec.BooleanValue ENABLE_NEW_YEAR_MOBS;
    public static final ForgeConfigSpec.BooleanValue GEL_MODIFIER_EFFECTS;
    public static final ForgeConfigSpec.IntValue GEL_MODIFIER_DURATION;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STORY_DIALOGUE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_EXTENDED_STORY;

    // Server - world rules
    public static final ForgeConfigSpec.BooleanValue AUTO_START_STORY_IN_STORY_WORLDS;
    public static final ForgeConfigSpec.BooleanValue ALLOW_CUTSCENE_SKIP;
    public static final ForgeConfigSpec.IntValue PORTAL_TELEPORT_COOLDOWN;
    public static final ForgeConfigSpec.DoubleValue BUREWITHERITE_SLOW_RADIUS;
    public static final ForgeConfigSpec.IntValue BUREWITHERITE_SLOW_AMPLIFIER;
    public static final ForgeConfigSpec.IntValue BUREWITHERITE_CHRONO_SECONDS;
    public static final ForgeConfigSpec.IntValue BUREWITHERITE_CHRONO_COOLDOWN;
    public static final ForgeConfigSpec.IntValue BUREWITHERITE_CHRONO_RADIUS;
    public static final ForgeConfigSpec.IntValue STUDY_SUBTITLE_INTERVAL;
    public static final ForgeConfigSpec.BooleanValue STUDY_BUILD_ON_START;
    public static final ForgeConfigSpec.IntValue STORY_RADIO_INTERVAL;
    public static final ForgeConfigSpec.BooleanValue PORTAL_PRESERVE_MOMENTUM;
    public static final ForgeConfigSpec.BooleanValue CHRISTMAS_SNOW_IN_WORLD_MODES;
    public static final ForgeConfigSpec.ConfigValue<String> DEFAULT_WORLD_MODE;

    static {
        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        client.comment("The Witherite options - client visuals, HUD, animations and festive effects.").push("client");

        client.comment("Story HUD and skins").push("story");
        CUSTOM_STORY_SKINS = client.comment("Show the story skin chosen on the story hub on your player.")
                .define("custom_story_skins", true);
        STORY_HUD_ENABLED = client.comment("Show the Story Mode objective panel in the top-left corner.")
                .define("story_hud_enabled", true);
        STORY_HUD_SCALE = client.comment("Story HUD size in percent.").defineInRange("story_hud_scale", 100, 50, 200);
        SHOW_SUBTITLES = client.comment("Show cinematic subtitles for Story Mode radio lines.")
                .define("show_subtitles", true);
        SHOW_STUDY_SUBTITLES = client.comment("Show the famous Aperture subtitles in Study Mode.")
                .define("show_study_subtitles", true);
        STORY_RADIO_CHAT = client.comment("Also print Story Mode radio lines to chat.")
                .define("story_radio_chat", true);
        SUBTITLE_SIZE = client.comment("Subtitle text size in percent.").defineInRange("subtitle_size", 100, 75, 200);
        client.pop();

        client.comment("Interface buttons").push("interface");
        SHOW_OPTIONS_BUTTON = client.comment("Show 'The Witherite options' on the title screen.")
                .define("show_options_button", true);
        SHOW_WORLD_MODE_BUTTON = client.comment("Show the world mode selector in the world creation screen.")
                .define("show_world_mode_button", true);
        LORE_CODEX_HINTS = client.comment("Show a hint when a new Aperture archive entry is unlocked.")
                .define("lore_codex_hints", true);
        client.pop();

        client.comment("Cutscene animation and particles").push("visuals");
        ANIMATED_CUTSCENES = client.comment("Use the animated opening, cascade and epilogue instead of text slides.")
                .define("animated_cutscenes", true);
        CUTSCENE_ACT_SPEED = client.comment("Cutscene animation length in percent (lower is faster).")
                .defineInRange("cutscene_act_speed", 100, 40, 200);
        REDUCED_FLASHES = client.comment("Tone down lightning and portal flashes.")
                .define("reduced_flashes", false);
        PORTAL_PARTICLES = client.comment("Draw glowing rims and particles around portals.")
                .define("portal_particles", true);
        PORTAL_RENDER_DISTANCE = client.comment("Maximum distance at which portals are drawn.")
                .defineInRange("portal_render_distance", 96, 16, 256);
        PORTAL_GUN_HUD = client.comment("Show the portal gun modifier panel on the HUD while holding the gun.")
                .define("portal_gun_hud", true);
        GEL_PARTICLES = client.comment("Extra splash particles around gel pads.")
                .define("gel_particles", true);
        GEL_PARTICLE_DENSITY = client.comment("Gel particle density in percent.").defineInRange("gel_particle_density", 100, 25, 200);
        GEL_SHADERS = client.comment("Render gels with a glossy highlight layer.")
                .define("gel_shaders", true);
        STUDIO_AMBIENCE = client.comment("Enable the subtle Aperture ambience sound layer in Story Mode.")
                .define("studio_ambience", true);
        client.pop();

        client.comment("Christmas and New Year").push("christmas");
        CHRISTMAS_SNOW = client.comment("Snowfall particles while Christmas mode is active.")
                .define("christmas_snow", true);
        CHRISTMAS_MOB_HATS = client.comment("Every mob wears a festive hat in Christmas mode.")
                .define("christmas_mob_hats", true);
        CHRISTMAS_BELLS = client.comment("Jingle bells and festive sounds in Christmas mode.")
                .define("christmas_bells", true);
        client.pop();
        client.pop();
        CLIENT_SPEC = client.build();

        ForgeConfigSpec.Builder common = new ForgeConfigSpec.Builder();
        common.comment("The Witherite options - shared gameplay features.").push("common");

        common.comment("Portal gun").push("portal_gun");
        ENABLE_PORTAL_GUN = common.comment("Enable the Handheld Portal Device and its portals.")
                .define("enable_portal_gun", true);
        ENABLE_PORTAL_GUN_MODIFIERS = common.comment("Allow gel, Witherite and Burewitherite modifiers on the portal gun.")
                .define("enable_portal_gun_modifiers", true);
        PORTAL_GUN_RANGE = common.comment("Maximum firing range of the portal gun in blocks.")
                .defineInRange("portal_gun_range", 72, 8, 256);
        PORTAL_GUN_COOLDOWN = common.comment("Ticks between portal gun shots.").defineInRange("portal_gun_cooldown", 6, 0, 100);
        common.pop();

        common.comment("World modes and Study Mode").push("world_modes");
        ENABLE_WORLD_MODES = common.comment("Enable the world mode selector (Standard, Story, Study, Christmas).")
                .define("enable_world_modes", true);
        ENABLE_STUDY_MODE = common.comment("Enable the Study Mode complex from the 1960s Aperture labs to the wheat field.")
                .define("enable_study_mode", true);
        ENABLE_LORE_CODEX = common.comment("Enable the Aperture Archives lore codex (key K by default).")
                .define("enable_lore_codex", true);
        ENABLE_NEW_YEAR_MOBS = common.comment("Mobs wear festive hats and drop presents in Christmas mode.")
                .define("enable_new_year_mobs", true);
        common.pop();

        common.comment("Story and gels").push("story");
        GEL_MODIFIER_EFFECTS = common.comment("Portals absorb the gel modifier of the portal gun.")
                .define("gel_modifier_effects", true);
        GEL_MODIFIER_DURATION = common.comment("Duration in ticks of the gel bonus received from a gel portal.")
                .defineInRange("gel_modifier_duration", 100, 20, 600);
        ENABLE_STORY_DIALOGUE = common.comment("Show GLaDOS radio lines and archive hints during Story Mode.")
                .define("enable_story_dialogue", true);
        ENABLE_EXTENDED_STORY = common.comment("Use the extended story with the epilogue at the wheat field.")
                .define("enable_extended_story", true);
        common.pop();
        common.pop();
        COMMON_SPEC = common.build();

        ForgeConfigSpec.Builder server = new ForgeConfigSpec.Builder();
        server.comment("The Witherite options - world rules evaluated by the server.").push("server");
        AUTO_START_STORY_IN_STORY_WORLDS = server.comment("A world created in Story Mode starts the story on first join.")
                .define("auto_start_story_in_story_worlds", true);
        ALLOW_CUTSCENE_SKIP = server.comment("Allow skipping cinematic acts with Space / Enter.")
                .define("allow_cutscene_skip", true);
        PORTAL_TELEPORT_COOLDOWN = server.comment("Ticks before a teleported entity can use a portal again.")
                .defineInRange("portal_teleport_cooldown", 12, 2, 100);
        PORTAL_PRESERVE_MOMENTUM = server.comment("Keep the entity's speed through portals.")
                .define("portal_preserve_momentum", true);
        BUREWITHERITE_SLOW_RADIUS = server.comment("Radius of the passive time-slowing field around a Burewitherite portal.")
                .defineInRange("burewitherite_slow_radius", 20.0D, 4.0D, 64.0D);
        BUREWITHERITE_SLOW_AMPLIFIER = server.comment("Slowness amplifier applied inside a Burewitherite time field (0-9).")
                .defineInRange("burewitherite_slow_amplifier", 3, 0, 9);
        BUREWITHERITE_CHRONO_SECONDS = server.comment("Duration of the active time-slow ability of a Burewitherite portal gun.")
                .defineInRange("burewitherite_chrono_seconds", 8, 1, 30);
        BUREWITHERITE_CHRONO_COOLDOWN = server.comment("Cooldown of the active time-slow ability in seconds.")
                .defineInRange("burewitherite_chrono_cooldown", 25, 5, 120);
        BUREWITHERITE_CHRONO_RADIUS = server.comment("Radius of the active time-slow field around the player.")
                .defineInRange("burewitherite_chrono_radius", 16, 4, 48);
        STUDY_SUBTITLE_INTERVAL = server.comment("Ticks between Study Mode signs / subtitle triggers check.")
                .defineInRange("study_subtitle_interval", 10, 5, 100);
        STUDY_BUILD_ON_START = server.comment("Build the whole Study Mode complex as soon as Study Mode starts.")
                .define("study_build_on_start", true);
        STORY_RADIO_INTERVAL = server.comment("Ticks between Story Mode radio line checks.")
                .defineInRange("story_radio_interval", 40, 10, 200);
        CHRISTMAS_SNOW_IN_WORLD_MODES = server.comment("Christmas world mode forces snowfall.")
                .define("christmas_snow_in_world_modes", true);
        DEFAULT_WORLD_MODE = server.comment("Default world mode for new worlds.")
                .defineInList("default_world_mode", "standard", List.of("standard", "story", "study", "christmas"));
        server.pop();
        SERVER_SPEC = server.build();

        // Screen metadata (order of the tabs and rows)
        add("client", "story.customStorySkins", Kind.BOOLEAN, CUSTOM_STORY_SKINS, 0, 0, List.of());
        add("client", "story.storyHudEnabled", Kind.BOOLEAN, STORY_HUD_ENABLED, 0, 0, List.of());
        add("client", "story.storyHudScale", Kind.INTEGER, STORY_HUD_SCALE, 50, 200, List.of());
        add("client", "story.showSubtitles", Kind.BOOLEAN, SHOW_SUBTITLES, 0, 0, List.of());
        add("client", "story.showStudySubtitles", Kind.BOOLEAN, SHOW_STUDY_SUBTITLES, 0, 0, List.of());
        add("client", "story.storyRadioChat", Kind.BOOLEAN, STORY_RADIO_CHAT, 0, 0, List.of());
        add("client", "story.subtitleSize", Kind.INTEGER, SUBTITLE_SIZE, 75, 200, List.of());
        add("client", "interface.showOptionsButton", Kind.BOOLEAN, SHOW_OPTIONS_BUTTON, 0, 0, List.of());
        add("client", "interface.showWorldModeButton", Kind.BOOLEAN, SHOW_WORLD_MODE_BUTTON, 0, 0, List.of());
        add("client", "interface.loreCodexHints", Kind.BOOLEAN, LORE_CODEX_HINTS, 0, 0, List.of());
        add("client", "visuals.animatedCutscenes", Kind.BOOLEAN, ANIMATED_CUTSCENES, 0, 0, List.of());
        add("client", "visuals.cutsceneActSpeed", Kind.INTEGER, CUTSCENE_ACT_SPEED, 40, 200, List.of());
        add("client", "visuals.reducedFlashes", Kind.BOOLEAN, REDUCED_FLASHES, 0, 0, List.of());
        add("client", "visuals.portalParticles", Kind.BOOLEAN, PORTAL_PARTICLES, 0, 0, List.of());
        add("client", "visuals.portalRenderDistance", Kind.INTEGER, PORTAL_RENDER_DISTANCE, 16, 256, List.of());
        add("client", "visuals.portalGunHud", Kind.BOOLEAN, PORTAL_GUN_HUD, 0, 0, List.of());
        add("client", "visuals.gelParticles", Kind.BOOLEAN, GEL_PARTICLES, 0, 0, List.of());
        add("client", "visuals.gelParticleDensity", Kind.INTEGER, GEL_PARTICLE_DENSITY, 25, 200, List.of());
        add("client", "visuals.gelShaders", Kind.BOOLEAN, GEL_SHADERS, 0, 0, List.of());
        add("client", "visuals.studioAmbience", Kind.BOOLEAN, STUDIO_AMBIENCE, 0, 0, List.of());
        add("client", "christmas.christmasSnow", Kind.BOOLEAN, CHRISTMAS_SNOW, 0, 0, List.of());
        add("client", "christmas.christmasMobHats", Kind.BOOLEAN, CHRISTMAS_MOB_HATS, 0, 0, List.of());
        add("client", "christmas.christmasBells", Kind.BOOLEAN, CHRISTMAS_BELLS, 0, 0, List.of());

        add("common", "portalGun.enablePortalGun", Kind.BOOLEAN, ENABLE_PORTAL_GUN, 0, 0, List.of());
        add("common", "portalGun.enablePortalGunModifiers", Kind.BOOLEAN, ENABLE_PORTAL_GUN_MODIFIERS, 0, 0, List.of());
        add("common", "portalGun.portalGunRange", Kind.INTEGER, PORTAL_GUN_RANGE, 8, 256, List.of());
        add("common", "portalGun.portalGunCooldown", Kind.INTEGER, PORTAL_GUN_COOLDOWN, 0, 100, List.of());
        add("common", "worldModes.enableWorldModes", Kind.BOOLEAN, ENABLE_WORLD_MODES, 0, 0, List.of());
        add("common", "worldModes.enableStudyMode", Kind.BOOLEAN, ENABLE_STUDY_MODE, 0, 0, List.of());
        add("common", "worldModes.enableLoreCodex", Kind.BOOLEAN, ENABLE_LORE_CODEX, 0, 0, List.of());
        add("common", "worldModes.enableNewYearMobs", Kind.BOOLEAN, ENABLE_NEW_YEAR_MOBS, 0, 0, List.of());
        add("common", "story.gelModifierEffects", Kind.BOOLEAN, GEL_MODIFIER_EFFECTS, 0, 0, List.of());
        add("common", "story.gelModifierDuration", Kind.INTEGER, GEL_MODIFIER_DURATION, 20, 600, List.of());
        add("common", "story.enableStoryDialogue", Kind.BOOLEAN, ENABLE_STORY_DIALOGUE, 0, 0, List.of());
        add("common", "story.enableExtendedStory", Kind.BOOLEAN, ENABLE_EXTENDED_STORY, 0, 0, List.of());

        add("server", "autoStartStoryInStoryWorlds", Kind.BOOLEAN, AUTO_START_STORY_IN_STORY_WORLDS, 0, 0, List.of());
        add("server", "allowCutsceneSkip", Kind.BOOLEAN, ALLOW_CUTSCENE_SKIP, 0, 0, List.of());
        add("server", "portalTeleportCooldown", Kind.INTEGER, PORTAL_TELEPORT_COOLDOWN, 2, 100, List.of());
        add("server", "portalPreserveMomentum", Kind.BOOLEAN, PORTAL_PRESERVE_MOMENTUM, 0, 0, List.of());
        add("server", "burewitheriteSlowRadius", Kind.DOUBLE, BUREWITHERITE_SLOW_RADIUS, 4.0D, 64.0D, List.of());
        add("server", "burewitheriteSlowAmplifier", Kind.INTEGER, BUREWITHERITE_SLOW_AMPLIFIER, 0, 9, List.of());
        add("server", "burewitheriteChronoSeconds", Kind.INTEGER, BUREWITHERITE_CHRONO_SECONDS, 1, 30, List.of());
        add("server", "burewitheriteChronoCooldown", Kind.INTEGER, BUREWITHERITE_CHRONO_COOLDOWN, 5, 120, List.of());
        add("server", "burewitheriteChronoRadius", Kind.INTEGER, BUREWITHERITE_CHRONO_RADIUS, 4, 48, List.of());
        add("server", "studySubtitleInterval", Kind.INTEGER, STUDY_SUBTITLE_INTERVAL, 5, 100, List.of());
        add("server", "studyBuildOnStart", Kind.BOOLEAN, STUDY_BUILD_ON_START, 0, 0, List.of());
        add("server", "storyRadioInterval", Kind.INTEGER, STORY_RADIO_INTERVAL, 10, 200, List.of());
        add("server", "christmasSnowInWorldModes", Kind.BOOLEAN, CHRISTMAS_SNOW_IN_WORLD_MODES, 0, 0, List.of());
        add("server", "defaultWorldMode", Kind.CHOICE, DEFAULT_WORLD_MODE, 0, 0,
                List.of("standard", "story", "study", "christmas"));
    }

    private WitheriteConfig() {
    }

    private static void add(String category, String langKey, Kind kind, ForgeConfigSpec.ConfigValue<?> value,
                            double min, double max, List<String> choices) {
        OPTIONS.add(new Option(category, langKey, kind, value, min, max, choices));
    }

    private static <T> T get(ForgeConfigSpec.ConfigValue<T> value, T fallback) {
        try {
            T result = value.get();
            return result != null ? result : fallback;
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    // ------------------------------------------------------------------
    // Client accessors
    // ------------------------------------------------------------------
    public static boolean customStorySkins() {
        return get(CUSTOM_STORY_SKINS, true);
    }

    public static boolean storyHudEnabled() {
        return get(STORY_HUD_ENABLED, true);
    }

    public static int storyHudScale() {
        return get(STORY_HUD_SCALE, 100);
    }

    public static boolean showSubtitles() {
        return get(SHOW_SUBTITLES, true);
    }

    public static boolean showStudySubtitles() {
        return get(SHOW_STUDY_SUBTITLES, true);
    }

    public static boolean storyRadioChat() {
        return get(STORY_RADIO_CHAT, true);
    }

    public static boolean showOptionsButton() {
        return get(SHOW_OPTIONS_BUTTON, true);
    }

    public static boolean showWorldModeButton() {
        return get(SHOW_WORLD_MODE_BUTTON, true);
    }

    public static boolean loreCodexHints() {
        return get(LORE_CODEX_HINTS, true);
    }

    public static int subtitleSize() {
        return get(SUBTITLE_SIZE, 100);
    }

    public static boolean animatedCutscenes() {
        return get(ANIMATED_CUTSCENES, true);
    }

    public static int cutsceneActSpeed() {
        return get(CUTSCENE_ACT_SPEED, 100);
    }

    public static boolean reducedFlashes() {
        return get(REDUCED_FLASHES, false);
    }

    public static boolean portalParticles() {
        return get(PORTAL_PARTICLES, true);
    }

    public static int portalRenderDistance() {
        return get(PORTAL_RENDER_DISTANCE, 96);
    }

    public static boolean portalGunHud() {
        return get(PORTAL_GUN_HUD, true);
    }

    public static boolean gelParticles() {
        return get(GEL_PARTICLES, true);
    }

    public static int gelParticleDensity() {
        return get(GEL_PARTICLE_DENSITY, 100);
    }

    public static boolean gelShaders() {
        return get(GEL_SHADERS, true);
    }

    public static boolean studioAmbience() {
        return get(STUDIO_AMBIENCE, true);
    }

    public static boolean christmasSnow() {
        return get(CHRISTMAS_SNOW, true);
    }

    public static boolean christmasMobHats() {
        return get(CHRISTMAS_MOB_HATS, true);
    }

    public static boolean christmasBells() {
        return get(CHRISTMAS_BELLS, true);
    }

    // ------------------------------------------------------------------
    // Common accessors
    // ------------------------------------------------------------------
    public static boolean enablePortalGun() {
        return get(ENABLE_PORTAL_GUN, true);
    }

    public static boolean enablePortalGunModifiers() {
        return get(ENABLE_PORTAL_GUN_MODIFIERS, true);
    }

    public static int portalGunRange() {
        return get(PORTAL_GUN_RANGE, 72);
    }

    public static int portalGunCooldown() {
        return get(PORTAL_GUN_COOLDOWN, 6);
    }

    public static boolean enableWorldModes() {
        return get(ENABLE_WORLD_MODES, true);
    }

    public static boolean enableStudyMode() {
        return get(ENABLE_STUDY_MODE, true);
    }

    public static boolean enableLoreCodex() {
        return get(ENABLE_LORE_CODEX, true);
    }

    public static boolean enableNewYearMobs() {
        return get(ENABLE_NEW_YEAR_MOBS, true);
    }

    public static boolean gelModifierEffects() {
        return get(GEL_MODIFIER_EFFECTS, true);
    }

    public static int gelModifierDuration() {
        return get(GEL_MODIFIER_DURATION, 100);
    }

    public static boolean enableStoryDialogue() {
        return get(ENABLE_STORY_DIALOGUE, true);
    }

    public static boolean enableExtendedStory() {
        return get(ENABLE_EXTENDED_STORY, true);
    }

    // ------------------------------------------------------------------
    // Server accessors
    // ------------------------------------------------------------------
    public static boolean autoStartStory() {
        return get(AUTO_START_STORY_IN_STORY_WORLDS, true);
    }

    public static boolean allowCutsceneSkip() {
        return get(ALLOW_CUTSCENE_SKIP, true);
    }

    public static int portalTeleportCooldown() {
        return get(PORTAL_TELEPORT_COOLDOWN, 12);
    }

    public static boolean portalPreserveMomentum() {
        return get(PORTAL_PRESERVE_MOMENTUM, true);
    }

    public static double burewitheriteSlowRadius() {
        return get(BUREWITHERITE_SLOW_RADIUS, 20.0D);
    }

    public static int burewitheriteSlowAmplifier() {
        return get(BUREWITHERITE_SLOW_AMPLIFIER, 3);
    }

    public static int burewitheriteChronoSeconds() {
        return get(BUREWITHERITE_CHRONO_SECONDS, 8);
    }

    public static int burewitheriteChronoCooldown() {
        return get(BUREWITHERITE_CHRONO_COOLDOWN, 25);
    }

    public static int burewitheriteChronoRadius() {
        return get(BUREWITHERITE_CHRONO_RADIUS, 16);
    }

    public static int studySubtitleInterval() {
        return get(STUDY_SUBTITLE_INTERVAL, 10);
    }

    public static boolean studyBuildOnStart() {
        return get(STUDY_BUILD_ON_START, true);
    }

    public static int storyRadioInterval() {
        return get(STORY_RADIO_INTERVAL, 40);
    }

    public static boolean christmasSnowInWorldModes() {
        return get(CHRISTMAS_SNOW_IN_WORLD_MODES, true);
    }

    public static String defaultWorldMode() {
        return get(DEFAULT_WORLD_MODE, "standard");
    }

    public static List<Option> optionsFor(String category) {
        List<Option> result = new ArrayList<>();
        for (Option option : OPTIONS) {
            if (option.category().equals(category)) {
                result.add(option);
            }
        }
        return result;
    }

    public static void saveAll() {
        try {
            CLIENT_SPEC.save();
        } catch (RuntimeException ignored) {
        }
        try {
            COMMON_SPEC.save();
        } catch (RuntimeException ignored) {
        }
        try {
            SERVER_SPEC.save();
        } catch (RuntimeException ignored) {
        }
    }
}
