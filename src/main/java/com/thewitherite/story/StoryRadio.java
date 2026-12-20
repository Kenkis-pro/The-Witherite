package com.thewitherite.story;

import java.util.List;
import java.util.Map;

/**
 * GLaDOS radio lines shown as subtitles during Story Mode. The keys point to
 * {@code subtitle.witherite.radio.<stage>.<line>} translations.
 */
public final class StoryRadio {
    private static final Map<StoryStage, List<String>> LINES = Map.ofEntries(
            Map.entry(StoryStage.PORTAL_TRIALS, List.of(
                    "subtitle.witherite.radio.portal_trials.0",
                    "subtitle.witherite.radio.portal_trials.1",
                    "subtitle.witherite.radio.portal_trials.2")),
            Map.entry(StoryStage.ARSENAL, List.of(
                    "subtitle.witherite.radio.arsenal.0",
                    "subtitle.witherite.radio.arsenal.1",
                    "subtitle.witherite.radio.arsenal.2")),
            Map.entry(StoryStage.ENTER_DIMENSION, List.of(
                    "subtitle.witherite.radio.enter_dimension.0",
                    "subtitle.witherite.radio.enter_dimension.1")),
            Map.entry(StoryStage.DEFEAT_SYMBIONT, List.of(
                    "subtitle.witherite.radio.defeat_symbiont.0",
                    "subtitle.witherite.radio.defeat_symbiont.1")),
            Map.entry(StoryStage.CRAFT_REVERSE, List.of(
                    "subtitle.witherite.radio.craft_reverse.0",
                    "subtitle.witherite.radio.craft_reverse.1")),
            Map.entry(StoryStage.SUMMON_REVERSE, List.of(
                    "subtitle.witherite.radio.summon_reverse.0",
                    "subtitle.witherite.radio.summon_reverse.1")),
            Map.entry(StoryStage.ACTIVATE_GLADOS, List.of(
                    "subtitle.witherite.radio.activate_glados.0",
                    "subtitle.witherite.radio.activate_glados.1",
                    "subtitle.witherite.radio.activate_glados.2")),
            Map.entry(StoryStage.EPILOGUE, List.of(
                    "subtitle.witherite.radio.epilogue.0",
                    "subtitle.witherite.radio.epilogue.1",
                    "subtitle.witherite.radio.epilogue.2",
                    "subtitle.witherite.radio.epilogue.3",
                    "subtitle.witherite.radio.epilogue.4"))
    );

    private StoryRadio() {
    }

    public static List<String> lines(StoryStage stage) {
        return LINES.getOrDefault(stage, List.of());
    }
}
