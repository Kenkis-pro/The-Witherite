package com.thewitherite.world;

import com.thewitherite.WitheriteMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Witherite Dimension - a grey, storm-haunted wasteland.
 *
 * <p>The dimension itself is defined entirely by datapack JSON
 * ({@code data/witherite/dimension/witherite.json},
 * {@code data/witherite/dimension_type/witherite.json},
 * {@code data/witherite/worldgen/biome/witherite_wastes.json}), which avoids
 * needing any fragile Java API for chunk generation. This class only exposes
 * the key and the travel helpers used by {@code /witherite dimension}.</p>
 */
public final class WitheriteDimension {
    public static final ResourceKey<Level> KEY =
            ResourceKey.create(Registries.DIMENSION, WitheriteMod.id("witherite"));

    public static final int SURFACE_Y = 70;

    private WitheriteDimension() {
    }

    public static ServerLevel level(MinecraftServer server) {
        return server.getLevel(KEY);
    }

    /** Teleports the player into the dimension, building a small starting platform if needed. */
    public static boolean enter(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        ServerLevel target = level(server);
        if (target == null) {
            return false;
        }
        int x = player.getBlockX();
        int z = player.getBlockZ();
        ensurePlatform(target, new BlockPos(x, SURFACE_Y, z));
        player.teleportTo(target, x + 0.5, SURFACE_Y + 1, z + 0.5,
                player.getYRot(), player.getXRot());
        return true;
    }

    /** Builds a 5x5 safe landing platform if the area is empty. Shared by the portal and the command. */
    public static void ensureLanding(ServerLevel level, BlockPos base) {
        ensurePlatform(level, base);
    }

    /** Builds a 5x5 safe platform at the given base if the area is empty. */
    private static void ensurePlatform(ServerLevel level, BlockPos base) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos floor = base.offset(dx, -1, dz);
                BlockPos air = base.offset(dx, 0, dz);
                BlockPos air2 = base.offset(dx, 1, dz);
                if (level.getBlockState(floor).isAir()) {
                    level.setBlockAndUpdate(floor, Blocks.SOUL_SAND.defaultBlockState());
                }
                if (!level.getBlockState(air).isAir()) {
                    level.setBlockAndUpdate(air, Blocks.AIR.defaultBlockState());
                }
                if (!level.getBlockState(air2).isAir()) {
                    level.setBlockAndUpdate(air2, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }
}
