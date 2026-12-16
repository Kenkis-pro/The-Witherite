package com.thewitherite.worldgen;

import com.mojang.serialization.Codec;
import com.thewitherite.WitheriteMod;
import com.thewitherite.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * "Завалы" / the Rubble Dungeon.
 *
 * A bedrock vault buried below the surface. Its only entrance is locked behind
 * a debris key, and at the very bottom a fragment of the Wither Storm's command
 * block keeps producing witherite and stormite forever.
 */
public class RubbleDungeonFeature extends Feature<NoneFeatureConfiguration> {
    private static final int DEPTH = 26;

    public RubbleDungeonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        int x0 = origin.getX();
        int z0 = origin.getZ();
        int gy = origin.getY();
        int baseY = gy - DEPTH;
        if (baseY <= level.getMinBuildHeight() + 10) {
            return false;
        }

        DungeonPalette palette = DungeonPalette.forLevel(level, origin);
        buildEntrance(level, random, palette, x0, gy, z0);
        buildMainRoom(level, random, palette, x0, baseY, z0);
        buildShaft(level, palette, x0, gy, z0, baseY);
        buildVault(level, random, palette, x0, baseY, z0);
        return true;
    }

    private void buildEntrance(WorldGenLevel level, RandomSource random, DungeonPalette palette,
                               int x0, int gy, int z0) {
        // Remove grass, trees and snow above the ruin, then build a 7x7 shell.
        DungeonBuilder.fill(level, x0 - 3, gy, z0 - 3, x0 + 3, gy + 3, z0 + 3,
                Blocks.AIR.defaultBlockState());
        DungeonBuilder.fill(level, x0 - 3, gy, z0 - 3, x0 + 3, gy + 3, z0 + 3, palette.brick());
        DungeonBuilder.carve(level, x0 - 2, gy, z0 - 2, x0 + 2, gy + 2, z0 + 2);
        DungeonBuilder.fill(level, x0 - 2, gy - 1, z0 - 2, x0 + 2, gy - 1, z0 + 2, palette.floor());

        // Doorway on the southern side, right in the wall.
        DungeonBuilder.carve(level, x0, gy, z0 + 3, x0, gy + 1, z0 + 3);
        DungeonBuilder.door(level, x0, gy, z0 + 3, Direction.SOUTH);

        // Broken roof.
        for (int x = x0 - 3; x <= x0 + 3; x++) {
            for (int z = z0 - 3; z <= z0 + 3; z++) {
                if (random.nextFloat() < 0.42F) {
                    DungeonBuilder.set(level, x, gy + 3, z, Blocks.AIR.defaultBlockState());
                }
            }
        }

        // Corner pillars, a witherite hint and two lanterns.
        BlockState accent = palette.accent();
        for (int dx = -3; dx <= 3; dx += 6) {
            for (int dz = -3; dz <= 3; dz += 6) {
                for (int y = gy; y <= gy + 2; y++) {
                    DungeonBuilder.set(level, x0 + dx, y, z0 + dz, accent);
                }
            }
        }
        DungeonBuilder.set(level, x0 - 3, gy + 1, z0,
                ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        DungeonBuilder.set(level, x0 + 2, gy, z0 - 2, Blocks.SOUL_LANTERN.defaultBlockState());
        DungeonBuilder.set(level, x0 - 2, gy, z0 - 2, Blocks.SOUL_LANTERN.defaultBlockState());

        DungeonBuilder.weather(level, random, x0 - 3, gy, z0 - 3, x0 + 3, gy + 3, z0 + 3,
                palette.brick(), palette.cracked(), 0.18F);
    }

    private void buildShaft(WorldGenLevel level, DungeonPalette palette,
                            int x0, int gy, int z0, int baseY) {
        // Carve the 3x3 ladder shaft all the way down into the room.
        DungeonBuilder.carve(level, x0 - 1, baseY + 6, z0 - 1, x0 + 1, gy - 1, z0 + 1);

        // Line it with bricks so it does not cave in visually.
        for (int y = baseY + 8; y <= gy - 1; y++) {
            for (int x = x0 - 2; x <= x0 + 2; x++) {
                for (int z = z0 - 2; z <= z0 + 2; z++) {
                    boolean inner = Math.abs(x - x0) <= 1 && Math.abs(z - z0) <= 1;
                    if (!inner) {
                        DungeonBuilder.set(level, x, y, z, palette.brick());
                    }
                }
            }
        }

        // A brick spine inside the room carries the ladder all the way down.
        for (int y = baseY - 1; y <= baseY + 5; y++) {
            DungeonBuilder.set(level, x0 + 2, y, z0, palette.pillar());
        }
        DungeonBuilder.ladder(level, x0 + 1, baseY, z0, gy - 1, Direction.EAST);
    }

    private void buildMainRoom(WorldGenLevel level, RandomSource random, DungeonPalette palette,
                               int x0, int baseY, int z0) {
        // Bedrock shell, then carve a 13x6x13 room out of it.
        DungeonBuilder.shell(level, x0 - 8, baseY - 2, z0 - 8, x0 + 8, baseY + 7, z0 + 8,
                Blocks.BEDROCK.defaultBlockState());
        DungeonBuilder.carve(level, x0 - 6, baseY, z0 - 6, x0 + 6, baseY + 5, z0 + 6);

        // Decorative inner layer.
        DungeonBuilder.fill(level, x0 - 7, baseY - 1, z0 - 7, x0 + 7, baseY - 1, z0 + 7, palette.floor());
        DungeonBuilder.fill(level, x0 - 7, baseY + 6, z0 - 7, x0 + 7, baseY + 6, z0 + 7, palette.brick());
        for (int y = baseY; y <= baseY + 5; y++) {
            for (int i = -7; i <= 7; i++) {
                DungeonBuilder.set(level, x0 - 7, y, z0 + i, palette.brick());
                DungeonBuilder.set(level, x0 + 7, y, z0 + i, palette.brick());
                DungeonBuilder.set(level, x0 + i, y, z0 - 7, palette.brick());
                DungeonBuilder.set(level, x0 + i, y, z0 + 7, palette.brick());
            }
        }

        // Corner pillars.
        for (int dx = -6; dx <= 6; dx += 12) {
            for (int dz = -6; dz <= 6; dz += 12) {
                for (int y = baseY; y <= baseY + 4; y++) {
                    DungeonBuilder.set(level, x0 + dx, y, z0 + dz, palette.pillar());
                }
            }
        }

        // Embedded lights in the ceiling.
        int[][] lightSpots = {{0, 0}, {-4, 0}, {4, 0}, {0, -4}, {0, 4}};
        for (int[] spot : lightSpots) {
            DungeonBuilder.set(level, x0 + spot[0], baseY + 6, z0 + spot[1], palette.light());
        }
        DungeonBuilder.set(level, x0 - 3, baseY + 6, z0 - 3, palette.light());
        DungeonBuilder.set(level, x0 + 3, baseY + 6, z0 + 3, palette.light());

        // Rubble in the outer corners: gravel, cracked bricks, cobwebs, bones.
        for (int i = 0; i < 14; i++) {
            int x = x0 + random.nextInt(13) - 6;
            int z = z0 + random.nextInt(13) - 6;
            if (Math.abs(x - x0) > 4 || Math.abs(z - z0) > 4) {
                BlockState loose = switch (random.nextInt(4)) {
                    case 0 -> Blocks.GRAVEL.defaultBlockState();
                    case 1 -> palette.cracked();
                    case 2 -> Blocks.COBWEB.defaultBlockState();
                    default -> Blocks.BONE_BLOCK.defaultBlockState();
                };
                DungeonBuilder.set(level, x, baseY, z, loose);
            }
        }

        DungeonBuilder.weather(level, random, x0 - 7, baseY, z0 - 7, x0 + 7, baseY + 6, z0 + 7,
                palette.brick(), palette.cracked(), 0.22F);
    }

    private void buildVault(WorldGenLevel level, RandomSource random, DungeonPalette palette,
                            int x0, int baseY, int z0) {
        int zVault = z0 - 12;
        // Outer bedrock shell of the treasure vault.
        DungeonBuilder.shell(level, x0 - 6, baseY - 2, zVault - 5, x0 + 6, baseY + 7, zVault + 5,
                Blocks.BEDROCK.defaultBlockState());
        DungeonBuilder.carve(level, x0 - 4, baseY, zVault - 3, x0 + 4, baseY + 4, zVault + 3);

        // Inner decoration.
        DungeonBuilder.fill(level, x0 - 5, baseY - 1, zVault - 4, x0 + 5, baseY - 1, zVault + 4, palette.floor());
        DungeonBuilder.fill(level, x0 - 5, baseY + 5, zVault - 4, x0 + 5, baseY + 5, zVault + 4, palette.brick());
        for (int y = baseY; y <= baseY + 4; y++) {
            for (int i = -5; i <= 5; i++) {
                DungeonBuilder.set(level, x0 - 5, y, zVault + i, palette.brick());
                DungeonBuilder.set(level, x0 + 5, y, zVault + i, palette.brick());
                DungeonBuilder.set(level, x0 + i, y, zVault - 4, palette.brick());
                DungeonBuilder.set(level, x0 + i, y, zVault + 4, palette.brick());
            }
        }

        // The doorway between the main room and the vault.
        DungeonBuilder.carve(level, x0, baseY, z0 - 8, x0, baseY + 1, z0 - 7);
        DungeonBuilder.door(level, x0, baseY, z0 - 7, Direction.SOUTH);
        DungeonBuilder.set(level, x0 - 1, baseY, z0 - 7, ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        DungeonBuilder.set(level, x0 + 1, baseY, z0 - 7, ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        DungeonBuilder.set(level, x0 - 1, baseY + 1, z0 - 7, palette.accent());
        DungeonBuilder.set(level, x0 + 1, baseY + 1, z0 - 7, palette.accent());
        DungeonBuilder.set(level, x0 - 1, baseY + 2, z0 - 7, palette.accent());
        DungeonBuilder.set(level, x0 + 1, baseY + 2, z0 - 7, palette.accent());
        DungeonBuilder.set(level, x0, baseY + 2, z0 - 7, palette.accent());

        // The storm forge: an endless command block fragment on a witherite pedestal.
        DungeonBuilder.set(level, x0, baseY, zVault, ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        DungeonBuilder.set(level, x0, baseY + 1, zVault, ModBlocks.STORM_FORGE.get().defaultBlockState());
        for (int dx = -1; dx <= 1; dx += 2) {
            DungeonBuilder.set(level, x0 + dx, baseY, zVault, palette.pillar());
            DungeonBuilder.set(level, x0 + dx, baseY + 1, zVault, Blocks.SOUL_LANTERN.defaultBlockState());
            DungeonBuilder.set(level, x0 + dx, baseY, zVault - 2, ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        }

        // Witherite trim and chests.
        DungeonBuilder.set(level, x0 - 5, baseY + 1, zVault - 1,
                ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        DungeonBuilder.set(level, x0 + 5, baseY + 1, zVault - 1,
                ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        DungeonBuilder.chest(level, random, x0 - 2, baseY, zVault - 2,
                WitheriteMod.id("chests/rubble_dungeon"));
        DungeonBuilder.chest(level, random, x0 + 2, baseY, zVault - 2,
                WitheriteMod.id("chests/rubble_dungeon"));

        DungeonBuilder.weather(level, random, x0 - 5, baseY, zVault - 4, x0 + 5, baseY + 5, zVault + 4,
                palette.brick(), palette.cracked(), 0.16F);
    }
}
