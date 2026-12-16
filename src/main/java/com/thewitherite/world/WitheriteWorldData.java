package com.thewitherite.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Keeps the /witherite difficulty setting. The value lives in the overworld's
 * saved data so that it is shared by all dimensions and survives a server
 * restart; {@code /witherite difficulty} writes it through here.
 */
public final class WitheriteWorldData extends SavedData {
    private static final String DATA_NAME = "witherite_world_data";

    private WitheriteDifficulty difficulty = WitheriteDifficulty.NORMAL;
    private long hardStartTime;

    /** Last value seen by {@link #difficulty(Level)}, used on the client thread. */
    private static volatile WitheriteDifficulty clientDifficulty = WitheriteDifficulty.NORMAL;

    private static WitheriteWorldData get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return null;
        }
        return serverLevel.getServer().overworld().getDataStorage().computeIfAbsent(
                WitheriteWorldData::load, WitheriteWorldData::new, DATA_NAME);
    }

    public static void syncFromServer(WitheriteDifficulty value) {
        clientDifficulty = value;
    }

    public static WitheriteDifficulty difficulty(Level level) {
        WitheriteWorldData data = get(level);
        if (data == null) {
            if (level instanceof ServerLevel) {
                return clientDifficulty;
            }
            return level.isClientSide() ? clientDifficulty : WitheriteDifficulty.NORMAL;
        }
        return data.difficulty;
    }

    public static void setDifficulty(Level level, WitheriteDifficulty value) {
        clientDifficulty = value;
        WitheriteWorldData data = get(level);
        if (data != null) {
            data.difficulty = value;
            data.setDirty();
        }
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

    private static WitheriteWorldData load(CompoundTag tag) {
        WitheriteWorldData data = new WitheriteWorldData();
        data.difficulty = WitheriteDifficulty.byId(tag.getString("Difficulty"));
        data.hardStartTime = tag.getLong("HardStart");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putString("Difficulty", this.difficulty.id());
        tag.putLong("HardStart", this.hardStartTime);
        return tag;
    }
}
