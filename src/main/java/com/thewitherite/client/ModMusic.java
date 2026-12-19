package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import com.thewitherite.entity.StormStarSymbiontEntity;
import com.thewitherite.registry.ModSounds;
import com.thewitherite.story.StoryManager;
import com.thewitherite.story.StoryStage;
import com.thewitherite.storm.EnhancedStorms;
import com.thewitherite.world.WitheriteDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;

import java.util.function.Supplier;

/**
 * Client-side playback of the mod's six original music tracks.
 *
 * <p>Priority, highest first:</p>
 * <ol>
 *     <li>{@link StoryModeScreen} - the Story Mode menu theme;</li>
 *     <li>Theme while a story cutscene or chapter is active:
 *         <ul>
 *             <li>cascade resonance cutscene - Story Mode menu theme;</li>
 *             <li>farewell cutscene / {@link StoryStage#FAREWELL} - "You are free";</li>
 *             <li>opening cutscene and all other story stages - the story theme;</li>
 *         </ul>
 *     </li>
 *     <li>awakened Storm Star Symbiont nearby - boss theme;</li>
 *     <li>Witherite / Reverse Wither Storm nearby - storm theme;</li>
 *     <li>Witherite Dimension - dimension ambience.</li>
 * </ol>
 *
 * <p>Tracks are played on the MUSIC sound source, so the player's music volume
 * slider and vanilla pause behaviour apply. Each track is replayed after a
 * short pause once it finishes, and stopped as soon as the situation changes.</p>
 */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModMusic {
    /**
     * The sound events are resolved lazily when a track starts: this class is
     * an early Forge subscriber and its static initializer runs before the mod
     * event bus has fired the sound registry event, so calling
     * {@link net.minecraftforge.registries.RegistryObject#get()} here would crash.
     */
    private static final Track DIMENSION =
            new Track(ModSounds.MUSIC_DIMENSION, 20 * 90, 20 * 12, 0.55F);
    private static final Track STORM =
            new Track(ModSounds.MUSIC_STORM, 20 * 80, 20 * 10, 0.70F);
    private static final Track STORM_STAR =
            new Track(ModSounds.MUSIC_STORM_STAR, 20 * 80, 20 * 8, 0.80F);
    private static final Track STORY =
            new Track(ModSounds.MUSIC_STORY, 20 * 84, 20 * 8, 0.65F);
    private static final Track STORY_MENU =
            new Track(ModSounds.MUSIC_STORY_MENU, 20 * 72, 20 * 6, 0.65F);
    private static final Track YOU_ARE_FREE =
            new Track(ModSounds.MUSIC_YOU_ARE_FREE, 20 * 80, 20 * 10, 0.75F);

    private static final double STORM_RADIUS = 128.0D;
    private static final double BOSS_RADIUS = 80.0D;

    private static Track active;
    private static SoundInstance activeSound;
    private static long playedAtMillis;

    private ModMusic() {
    }

    private record Track(Supplier<net.minecraft.sounds.SoundEvent> sound, int durationTicks,
                         int gapTicks, float volume) {
        net.minecraft.sounds.SoundEvent resolve() {
            return this.sound.get();
        }

        long totalMillis() {
            return (long) (this.durationTicks + this.gapTicks) * 50L;
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Track wanted = selectTrack(minecraft);
        long now = System.currentTimeMillis();
        if (wanted != active) {
            stop();
            active = wanted;
            if (wanted != null) {
                play(minecraft, wanted, now);
            }
            return;
        }
        if (active != null && now - playedAtMillis >= active.totalMillis()) {
            stop();
            play(minecraft, active, now);
        }
    }

    private static Track selectTrack(Minecraft minecraft) {
        // The Story Mode menu has its own theme, even without a loaded world.
        if (minecraft.screen instanceof StoryModeScreen) {
            return STORY_MENU;
        }
        Player player = minecraft.player;
        Level level = minecraft.level;
        if (player == null || level == null) {
            return null;
        }
        if (ClientStory.isActive()) {
            int cutscene = ClientStory.cutscene();
            int stage = ClientStory.stage();
            if (cutscene == StoryManager.CUTSCENE_CASCADE) {
                return STORY_MENU;
            }
            if (cutscene == StoryManager.CUTSCENE_FAREWELL || stage == StoryStage.FAREWELL.ordinal()
                    || stage == StoryStage.COMPLETED.ordinal()) {
                return YOU_ARE_FREE;
            }
            return STORY;
        }
        // The awakened boss has the highest priority in normal play.
        if (!level.getEntitiesOfClass(StormStarSymbiontEntity.class,
                player.getBoundingBox().inflate(BOSS_RADIUS),
                boss -> boss.isAlive() && !boss.isDisguised()).isEmpty()) {
            return STORM_STAR;
        }
        if (!level.getEntitiesOfClass(WitherStormEntity.class,
                player.getBoundingBox().inflate(STORM_RADIUS),
                storm -> storm.isAlive() && !(storm instanceof WitherStormSegmentEntity)
                        && EnhancedStorms.isEnhancedClient(storm)).isEmpty()) {
            return STORM;
        }
        if (level.dimension().equals(WitheriteDimension.KEY)) {
            return DIMENSION;
        }
        return null;
    }

    private static void play(Minecraft minecraft, Track track, long now) {
        activeSound = new SimpleSoundInstance(
                track.resolve().getLocation(),
                SoundSource.MUSIC,
                track.volume(),
                1.0F,
                SoundInstance.createUnseededRandom(),
                false,
                0,
                SoundInstance.Attenuation.NONE,
                0.0D,
                0.0D,
                0.0D,
                true);
        playedAtMillis = now;
        // Avoid overlapping with vanilla background music.
        minecraft.getMusicManager().stopPlaying();
        minecraft.getSoundManager().play(activeSound);
    }

    private static void stop() {
        if (activeSound != null) {
            Minecraft.getInstance().getSoundManager().stop(activeSound);
            activeSound = null;
        }
    }
}
