package com.thewitherite.world;

import com.thewitherite.story.LoreEntry;
import com.thewitherite.story.StoryStage;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.UUID;

/**
 * Persistent world-wide settings for The Witherite: difficulty, Christmas
 * mode and Story Mode progress. The data lives in the overworld's saved data
 * so that it is shared by all dimensions and survives restarts.
 */
public final class WitheriteWorldData extends SavedData {
    private static final String DATA_NAME = "witherite_world_data";

    private WitheriteDifficulty difficulty = WitheriteDifficulty.NORMAL;
    private long hardStartTime;

    private ChristmasMode christmasMode = ChristmasMode.AUTO;
    private WorldMode worldMode = WorldMode.STANDARD;

    private boolean storyActive;
    private int storyStage;
    private int storyCutscene;
    private UUID storyOwner;
    private long storyStartTime;
    private boolean storyBuilt;
    private boolean gladosSaved;
    private int storySkin;
    private int loreMask;
    private int radioStage = -1;
    private int radioLine;
    private BlockPos storyOrigin = BlockPos.ZERO;
    private BlockPos storyAperture = BlockPos.ZERO;
    private BlockPos storyLab = BlockPos.ZERO;
    private BlockPos storyGlados = BlockPos.ZERO;
    private BlockPos storyWheat = BlockPos.ZERO;

    private boolean studyBuilt;
    private boolean studyComplete;
    private int studyProgress;
    private BlockPos studyOrigin = BlockPos.ZERO;
    private BlockPos studyWheat = BlockPos.ZERO;
    private BlockPos studyGlados = BlockPos.ZERO;

    private double freezeX;
    private double freezeY;
    private double freezeZ;
    private float freezeYaw;
    private float freezePitch;
    private String freezeDimension = "";

    /** Last values synced to the client thread. */
    private static volatile WitheriteDifficulty clientDifficulty = WitheriteDifficulty.NORMAL;
    private static volatile ChristmasMode clientChristmasMode = ChristmasMode.AUTO;
    private static volatile boolean clientChristmasActive = false;

    private WitheriteWorldData() {
    }

    private static WitheriteWorldData create() {
        return new WitheriteWorldData();
    }

    private static WitheriteWorldData get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return null;
        }
        return get(serverLevel.getServer());
    }

    public static WitheriteWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                WitheriteWorldData::load, WitheriteWorldData::create, DATA_NAME);
    }

    // ------------------------------------------------------------------
    // Difficulty
    // ------------------------------------------------------------------

    public static void syncFromServer(WitheriteDifficulty value) {
        clientDifficulty = value;
    }

    public static WitheriteDifficulty difficulty(Level level) {
        WitheriteWorldData data = get(level);
        if (data == null) {
            return level.isClientSide() ? clientDifficulty : WitheriteDifficulty.NORMAL;
        }
        return data.difficulty;
    }

    public static WitheriteDifficulty difficulty(MinecraftServer server) {
        return get(server).difficulty;
    }

    public static void setDifficulty(Level level, WitheriteDifficulty value) {
        WitheriteWorldData data = get(level);
        if (data != null) {
            data.difficulty = value;
            data.setDirty();
        }
        syncFromServer(value);
    }

    public static long hardStartTime(Level level) {
        WitheriteWorldData data = get(level);
        return data != null ? data.hardStartTime : 0L;
    }

    public static void setHardStartTime(Level level, long time) {
        WitheriteWorldData data = get(level);
        if (data != null) {
            data.hardStartTime = time;
            data.setDirty();
        }
    }

    // ------------------------------------------------------------------
    // Christmas mode
    // ------------------------------------------------------------------

    public static void syncChristmasClient(String mode, boolean active) {
        clientChristmasMode = ChristmasMode.byId(mode);
        clientChristmasActive = active;
    }

    public static ChristmasMode christmasMode(MinecraftServer server) {
        return get(server).christmasMode;
    }

    public static ChristmasMode christmasMode(Level level) {
        WitheriteWorldData data = get(level);
        if (data == null) {
            return level.isClientSide() ? clientChristmasMode : ChristmasMode.AUTO;
        }
        return data.christmasMode;
    }

    public static void setChristmasMode(MinecraftServer server, ChristmasMode mode) {
        WitheriteWorldData data = get(server);
        data.christmasMode = mode;
        data.setDirty();
    }

    /** True when Christmas textures, snow, bells and festive drops should be active. */
    public static boolean christmasActive(Level level) {
        if (level.isClientSide()) {
            return clientChristmasActive;
        }
        return christmasMode(level).isActive();
    }

    public static boolean christmasActive(MinecraftServer server) {
        return get(server).christmasMode.isActive();
    }

    // ------------------------------------------------------------------
    // World mode
    // ------------------------------------------------------------------

    public WorldMode getWorldMode() {
        return this.worldMode;
    }

    public void setWorldMode(WorldMode mode) {
        this.worldMode = mode == null ? WorldMode.STANDARD : mode;
        this.setDirty();
    }

    public int getStorySkin() {
        return this.storySkin;
    }

    public void setStorySkin(int skin) {
        this.storySkin = Math.max(0, Math.min(3, skin));
        this.setDirty();
    }

    /** Bitmask of unlocked Aperture Archives lore entries. */
    public int getLoreMask() {
        return this.loreMask;
    }

    public void setLoreMask(int loreMask) {
        this.loreMask = loreMask;
        this.setDirty();
    }

    public void unlockLore(int index) {
        if (index >= 0 && index < 31) {
            this.loreMask |= (1 << index);
            this.setDirty();
        }
    }

    public int getRadioStage() {
        return this.radioStage;
    }

    public int getRadioLine() {
        return this.radioLine;
    }

    public void setRadioProgress(int stageOrdinal, int line) {
        this.radioStage = stageOrdinal;
        this.radioLine = line;
        this.setDirty();
    }

    // ------------------------------------------------------------------
    // Study Mode
    // ------------------------------------------------------------------

    public boolean isStudyBuilt() {
        return this.studyBuilt;
    }

    public void setStudyBuilt(boolean studyBuilt) {
        this.studyBuilt = studyBuilt;
        this.setDirty();
    }

    public boolean isStudyComplete() {
        return this.studyComplete;
    }

    public void setStudyComplete(boolean studyComplete) {
        this.studyComplete = studyComplete;
        this.setDirty();
    }

    public int getStudyProgress() {
        return this.studyProgress;
    }

    public void setStudyProgress(int studyProgress) {
        this.studyProgress = studyProgress;
        this.setDirty();
    }

    public BlockPos getStudyOrigin() {
        return this.studyOrigin;
    }

    public void setStudyOrigin(BlockPos pos) {
        this.studyOrigin = pos.immutable();
        this.setDirty();
    }

    public BlockPos getStudyWheat() {
        return this.studyWheat;
    }

    public void setStudyWheat(BlockPos pos) {
        this.studyWheat = pos.immutable();
        this.setDirty();
    }

    public BlockPos getStudyGlados() {
        return this.studyGlados;
    }

    public void setStudyGlados(BlockPos pos) {
        this.studyGlados = pos.immutable();
        this.setDirty();
    }

    // ------------------------------------------------------------------
    // Story mode
    // ------------------------------------------------------------------

    public static WitheriteWorldData story(MinecraftServer server) {
        return get(server);
    }

    public boolean isStoryActive() {
        return this.storyActive;
    }

    public void setStoryActive(boolean storyActive) {
        this.storyActive = storyActive;
        this.setDirty();
    }

    public int getStoryStage() {
        return this.storyStage;
    }

    public void setStoryStage(int storyStage) {
        this.storyStage = storyStage;
        this.setDirty();
    }

    public int getStoryCutscene() {
        return this.storyCutscene;
    }

    public void setStoryCutscene(int storyCutscene) {
        this.storyCutscene = storyCutscene;
        this.setDirty();
    }

    public UUID getStoryOwner() {
        return this.storyOwner;
    }

    public void setStoryOwner(UUID storyOwner) {
        this.storyOwner = storyOwner;
        this.setDirty();
    }

    public long getStoryStartTime() {
        return this.storyStartTime;
    }

    public void setStoryStartTime(long storyStartTime) {
        this.storyStartTime = storyStartTime;
        this.setDirty();
    }

    public boolean isStoryBuilt() {
        return this.storyBuilt;
    }

    public void setStoryBuilt(boolean storyBuilt) {
        this.storyBuilt = storyBuilt;
        this.setDirty();
    }

    /**
     * True once the story owner has used the four gels to hold the cracked
     * GLaDOS core in the ruined Vought lab together. GLaDOS cannot be switched
     * on during the finale until she has been stabilized.
     */
    public boolean isGladosSaved() {
        return this.gladosSaved;
    }

    public void setGladosSaved(boolean gladosSaved) {
        this.gladosSaved = gladosSaved;
        this.setDirty();
    }

    public BlockPos getStoryOrigin() {
        return this.storyOrigin;
    }

    public void setStoryOrigin(BlockPos pos) {
        this.storyOrigin = pos.immutable();
        this.setDirty();
    }

    public BlockPos getStoryAperture() {
        return this.storyAperture;
    }

    public void setStoryAperture(BlockPos pos) {
        this.storyAperture = pos.immutable();
        this.setDirty();
    }

    public BlockPos getStoryLab() {
        return this.storyLab;
    }

    public void setStoryLab(BlockPos pos) {
        this.storyLab = pos.immutable();
        this.setDirty();
    }

    public BlockPos getStoryGlados() {
        return this.storyGlados;
    }

    public void setStoryGlados(BlockPos pos) {
        this.storyGlados = pos.immutable();
        this.setDirty();
    }

    public BlockPos getStoryWheat() {
        return this.storyWheat;
    }

    public void setStoryWheat(BlockPos pos) {
        this.storyWheat = pos.immutable();
        this.setDirty();
    }

    public void setFreezePoint(ResourceKey<Level> dimension, double x, double y, double z, float yaw, float pitch) {
        this.freezeDimension = dimension.location().toString();
        this.freezeX = x;
        this.freezeY = y;
        this.freezeZ = z;
        this.freezeYaw = yaw;
        this.freezePitch = pitch;
        this.setDirty();
    }

    public boolean isFreezeDimension(ResourceKey<Level> dimension) {
        return this.freezeDimension.equals(dimension.location().toString());
    }

    /** True while a story cutscene has a player frozen in place. */
    public boolean isFrozen() {
        return !this.freezeDimension.isEmpty();
    }

    /** Clears the cutscene freeze point, returning control to the player. */
    public void clearFreeze() {
        this.freezeDimension = "";
        this.freezeX = 0.0D;
        this.freezeY = 0.0D;
        this.freezeZ = 0.0D;
        this.freezeYaw = 0.0F;
        this.freezePitch = 0.0F;
        this.setDirty();
    }

    public double getFreezeX() {
        return this.freezeX;
    }

    public double getFreezeY() {
        return this.freezeY;
    }

    public double getFreezeZ() {
        return this.freezeZ;
    }

    public float getFreezeYaw() {
        return this.freezeYaw;
    }

    public float getFreezePitch() {
        return this.freezePitch;
    }

    // ------------------------------------------------------------------
    // NBT
    // ------------------------------------------------------------------

    private static WitheriteWorldData load(CompoundTag tag) {
        WitheriteWorldData data = new WitheriteWorldData();
        data.difficulty = WitheriteDifficulty.byId(tag.getString("Difficulty"));
        data.hardStartTime = tag.getLong("HardStart");
        data.christmasMode = ChristmasMode.byId(tag.getString("ChristmasMode"));
        data.worldMode = WorldMode.byId(tag.getString("WorldMode"));

        data.storyActive = tag.getBoolean("StoryActive");
        data.storyStage = tag.getInt("StoryStage");
        data.storyCutscene = tag.getInt("StoryCutscene");
        int version = tag.getInt("DataVersion");
        if (tag.contains("StoryActive") || tag.contains("StoryStage")) {
            if (version < 2) {
                data.storyStage = StoryStage.byLegacyOrdinal(data.storyStage).ordinal();
            } else if (version < 3) {
                data.storyStage = StoryStage.byVersion2Ordinal(data.storyStage).ordinal();
            }
        }
        data.storySkin = tag.getInt("StorySkin");
        data.loreMask = tag.getInt("LoreMask");
        data.radioStage = tag.contains("RadioStage") ? tag.getInt("RadioStage") : -1;
        data.radioLine = tag.getInt("RadioLine");
        if (version < 3) {
            data.loreMask = LoreEntry.migrateLegacyMask(data.loreMask);
            if (data.radioStage >= 0) {
                if (version < 2) {
                    data.radioStage = StoryStage.byLegacyOrdinal(data.radioStage).ordinal();
                } else {
                    data.radioStage = StoryStage.byVersion2Ordinal(data.radioStage).ordinal();
                }
            }
        }
        if (tag.hasUUID("StoryOwner")) {
            data.storyOwner = tag.getUUID("StoryOwner");
        }
        data.storyStartTime = tag.getLong("StoryStart");
        data.storyBuilt = tag.getBoolean("StoryBuilt");
        data.gladosSaved = tag.getBoolean("GladosSaved");
        data.storyOrigin = readPos(tag, "StoryOrigin");
        data.storyAperture = readPos(tag, "StoryAperture");
        data.storyLab = readPos(tag, "StoryLab");
        data.storyGlados = readPos(tag, "StoryGlados");
        data.storyWheat = readPos(tag, "StoryWheat");

        data.studyBuilt = tag.getBoolean("StudyBuilt");
        data.studyComplete = tag.getBoolean("StudyComplete");
        data.studyProgress = tag.getInt("StudyProgress");
        data.studyOrigin = readPos(tag, "StudyOrigin");
        data.studyWheat = readPos(tag, "StudyWheat");
        data.studyGlados = readPos(tag, "StudyGlados");

        data.freezeX = tag.getDouble("FreezeX");
        data.freezeY = tag.getDouble("FreezeY");
        data.freezeZ = tag.getDouble("FreezeZ");
        data.freezeYaw = tag.getFloat("FreezeYaw");
        data.freezePitch = tag.getFloat("FreezePitch");
        data.freezeDimension = tag.getString("FreezeDim");
        return data;
    }

    private static BlockPos readPos(CompoundTag tag, String key) {
        if (!tag.contains(key)) {
            return BlockPos.ZERO;
        }
        return new BlockPos(tag.getInt(key + "X"), tag.getInt(key + "Y"), tag.getInt(key + "Z"));
    }

    private static void writePos(CompoundTag tag, String key, BlockPos pos) {
        tag.putInt(key + "X", pos.getX());
        tag.putInt(key + "Y", pos.getY());
        tag.putInt(key + "Z", pos.getZ());
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putString("Difficulty", this.difficulty.id());
        tag.putLong("HardStart", this.hardStartTime);
        tag.putString("ChristmasMode", this.christmasMode.id());
        tag.putString("WorldMode", this.worldMode.id());
        tag.putInt("DataVersion", 3);

        tag.putBoolean("StoryActive", this.storyActive);
        tag.putInt("StoryStage", this.storyStage);
        tag.putInt("StoryCutscene", this.storyCutscene);
        tag.putInt("StorySkin", this.storySkin);
        tag.putInt("LoreMask", this.loreMask);
        tag.putInt("RadioStage", this.radioStage);
        tag.putInt("RadioLine", this.radioLine);
        if (this.storyOwner != null) {
            tag.putUUID("StoryOwner", this.storyOwner);
        }
        tag.putLong("StoryStart", this.storyStartTime);
        tag.putBoolean("StoryBuilt", this.storyBuilt);
        tag.putBoolean("GladosSaved", this.gladosSaved);
        writePos(tag, "StoryOrigin", this.storyOrigin);
        writePos(tag, "StoryAperture", this.storyAperture);
        writePos(tag, "StoryLab", this.storyLab);
        writePos(tag, "StoryGlados", this.storyGlados);
        writePos(tag, "StoryWheat", this.storyWheat);

        tag.putBoolean("StudyBuilt", this.studyBuilt);
        tag.putBoolean("StudyComplete", this.studyComplete);
        tag.putInt("StudyProgress", this.studyProgress);
        writePos(tag, "StudyOrigin", this.studyOrigin);
        writePos(tag, "StudyWheat", this.studyWheat);
        writePos(tag, "StudyGlados", this.studyGlados);

        tag.putDouble("FreezeX", this.freezeX);
        tag.putDouble("FreezeY", this.freezeY);
        tag.putDouble("FreezeZ", this.freezeZ);
        tag.putFloat("FreezeYaw", this.freezeYaw);
        tag.putFloat("FreezePitch", this.freezePitch);
        tag.putString("FreezeDim", this.freezeDimension);
        return tag;
    }
}
