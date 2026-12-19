package com.thewitherite.story;

/**
 * The stages of Story Mode, persisted by ordinal in {@link com.thewitherite.world.WitheriteWorldData}.
 */
public enum StoryStage {
    /** Story mode has not been started in this world. */
    NOT_STARTED,
    /** Non-interactive opening cutscene in the Aperture Science chamber. */
    CUTSCENE,
    /** Stabilize GLaDOS in the ruined lab with the four gels, then build the full arsenal. */
    ARSENAL,
    /** Travel to the Witherite Dimension; arriving starts the cascade resonance scene. */
    ENTER_DIMENSION,
    /** Defeat the Storm Star Symbiont and claim the Star of Witherite. */
    DEFEAT_SYMBIONT,
    /** Return to the overworld and craft the Reverse Command Block. */
    CRAFT_REVERSE,
    /** Release the Reverse Wither Storm. */
    SUMMON_REVERSE,
    /** Reach the ruined Vought laboratory and switch on the GLaDOS core. */
    ACTIVATE_GLADOS,
    /** Farewell at the broken wheat field. */
    FAREWELL,
    /** Story complete. */
    COMPLETED;

    public static StoryStage byOrdinal(int ordinal) {
        StoryStage[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return NOT_STARTED;
        }
        return values[ordinal];
    }

    public StoryStage next() {
        StoryStage[] values = values();
        int next = this.ordinal() + 1;
        return next < values.length ? values[next] : this;
    }
}
