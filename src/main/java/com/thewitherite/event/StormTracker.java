package com.thewitherite.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps track of where Wither Storms currently are. Stormite checks are done very
 * frequently (item model, block breaking, tooltips), so positions are cached.
 *
 * <p>The server refreshes the list a few times per second around all players and
 * broadcasts it to clients. Clients cannot rely on entity scanning alone because
 * CWSM's storm entities are only tracked within 512 blocks, while stormite has to
 * react to storms up to 1000 blocks away.</p>
 */
public final class StormTracker {
    public static final double ACTIVE_RADIUS = 1000.0D;

    private static final Map<ResourceKey<Level>, List<Vec3>> SERVER_POSITIONS = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, List<Vec3>> CLIENT_POSITIONS = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Long> LAST_REFRESH = new ConcurrentHashMap<>();

    private StormTracker() {
    }

    /** Called every level tick; only the logical server needs to refresh. */
    public static void tick(Level level) {
        if (level.isClientSide()) {
            return;
        }
        long now = level.getGameTime();
        Long last = LAST_REFRESH.get(level.dimension());
        if (last == null || now - last >= 10L || now < last) {
            refresh((ServerLevel) level);
        }
    }

    private static void refresh(ServerLevel level) {
        Map<UUID, Vec3> found = new LinkedHashMap<>();
        for (Player player : level.players()) {
            for (WitherStormEntity storm : level.getEntitiesOfClass(
                    WitherStormEntity.class,
                    player.getBoundingBox().inflate(ACTIVE_RADIUS + 200.0D, 512.0D, ACTIVE_RADIUS + 200.0D),
                    WitherStormEntity::isAlive)) {
                found.putIfAbsent(storm.getUUID(), storm.position());
            }
        }
        SERVER_POSITIONS.put(level.dimension(), List.copyOf(found.values()));
        LAST_REFRESH.put(level.dimension(), level.getGameTime());
    }

    /** Snapshot of all known storms in the dimension, used for the network sync. */
    public static List<Vec3> positions(Level level) {
        if (level.isClientSide()) {
            return CLIENT_POSITIONS.getOrDefault(level.dimension(), List.of());
        }
        tick(level);
        return SERVER_POSITIONS.getOrDefault(level.dimension(), List.of());
    }

    public static void setClientPositions(ResourceKey<Level> dimension, List<Vec3> positions) {
        CLIENT_POSITIONS.put(dimension, positions);
    }

    public static boolean isStormNear(Level level, Vec3 pos) {
        for (Vec3 stormPos : positions(level)) {
            if (Math.abs(stormPos.x - pos.x) <= ACTIVE_RADIUS && Math.abs(stormPos.z - pos.z) <= ACTIVE_RADIUS) {
                return true;
            }
        }
        return false;
    }

    public static boolean isStormNear(BlockGetter level, BlockPos pos) {
        if (level instanceof Level realLevel) {
            return isStormNear(realLevel, Vec3.atCenterOf(pos));
        }
        return false;
    }

    public static boolean isStormNearAnyPlayer(Level level) {
        List<Vec3> positions = positions(level);
        if (positions.isEmpty()) {
            return false;
        }
        for (Player player : level.players()) {
            for (Vec3 stormPos : positions) {
                if (Math.abs(stormPos.x - player.getX()) <= ACTIVE_RADIUS
                        && Math.abs(stormPos.z - player.getZ()) <= ACTIVE_RADIUS) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True if the given segment is one of the two official CWSM split parts. */
    public static boolean isOfficialSegment(WitherStormEntity storm) {
        return storm instanceof WitherStormSegmentEntity segment && segment.getParentUUID() != null;
    }
}
