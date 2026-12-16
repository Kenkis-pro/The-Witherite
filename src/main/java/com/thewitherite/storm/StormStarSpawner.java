package com.thewitherite.storm;

import com.thewitherite.registry.ModEntities;
import com.thewitherite.world.WitheriteDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps the "storm debris" Storm Star Symbionts rare.
 *
 * <p>They used to be spawned by the world-generation feature, which produced
 * thousands of them because the feature runs many times per chunk. Now they are
 * spawned by a slow, bounded tick instead: at most one per player every few
 * minutes, only in the Witherite Dimension, and never more than {@link #MAX_PER_PLAYER}
 * within {@link #LIMIT_RADIUS} blocks of that player.</p>
 */
public final class StormStarSpawner {
    /** One attempt per player every 5 minutes. */
    private static final long INTERVAL_TICKS = 20L * 60L * 5L;
    /** Hard cap on nearby debris per player. */
    private static final int MAX_PER_PLAYER = 2;
    /** Radius (blocks) used for the cap check. */
    private static final double LIMIT_RADIUS = 128.0D;
    /** Distance in front of the player where debris may appear. */
    private static final int SPAWN_MIN = 24;
    private static final int SPAWN_MAX = 48;

    private static final Map<UUID, Long> NEXT_ATTEMPT = new ConcurrentHashMap<>();

    public StormStarSpawner() {
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        if (!level.dimension().equals(WitheriteDimension.KEY)) {
            return;
        }
        long now = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            Long next = NEXT_ATTEMPT.get(player.getUUID());
            if (next == null) {
                // First visit: schedule the first attempt rather than spawning at once.
                NEXT_ATTEMPT.put(player.getUUID(), now + INTERVAL_TICKS);
                continue;
            }
            if (now < next) {
                continue;
            }
            NEXT_ATTEMPT.put(player.getUUID(), now + INTERVAL_TICKS);
            if (countNearby(level, player) >= MAX_PER_PLAYER) {
                continue;
            }
            trySpawn(level, player);
        }
    }

    private static int countNearby(ServerLevel level, ServerPlayer player) {
        AABB box = player.getBoundingBox().inflate(LIMIT_RADIUS);
        return level.getEntitiesOfClass(
                com.thewitherite.entity.StormStarSymbiontEntity.class, box,
                entity -> entity.isAlive()).size();
    }

    private static void trySpawn(ServerLevel level, ServerPlayer player) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        int distance = SPAWN_MIN + level.random.nextInt(SPAWN_MAX - SPAWN_MIN + 1);
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
        BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new BlockPos(x, 0, z));
        if (!level.isLoaded(surface)) {
            return;
        }
        var type = ModEntities.STORM_STAR.get();
        var entity = type.create(level, null, null, surface, MobSpawnType.EVENT, false, false);
        if (entity == null) {
            return;
        }
        if (!level.noCollision(entity)) {
            entity.discard();
            return;
        }
        entity.moveTo(surface.getX() + 0.5D, surface.getY(), surface.getZ() + 0.5D,
                level.random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(entity);
    }
}
