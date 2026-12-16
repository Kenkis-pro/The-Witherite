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
 * "Буревой бункер" / the Storm Bunker.
 *
 * A reinforced shelter built to survive a Wither Storm. Its walls are full of
 * witherite ore, and a few stormite crystals sleep in the dark waiting for a
 * storm to come close enough to wake them up.
 */
public class StormBunkerFeature extends Feature<NoneFeatureConfiguration> {
    private static final int DEPTH = 22;

    public StormBunkerFeature(Codec<NoneFeatureConfiguration> codec) {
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
        buildHall(level, random, palette, x0, gy, z0, baseY);
        return true;
    }

    private void buildEntrance(WorldGenLevel level, RandomSource random, DungeonPalette palette,
                               int x0, int gy, int z0) {
        DungeonBuilder.fill(level, x0 - 2, gy, z0 - 2, x0 + 2, gy + 1, z0 + 2,
                Blocks.AIR.defaultBlockState());
        DungeonBuilder.fill(level, x0 - 2, gy - 1, z0 - 2, x0 + 2, gy - 1, z0 + 2, palette.floor());
        DungeonBuilder.fill(level, x0 - 2, gy - 1, z0 - 2, x0 - 1, gy - 1, z0 + 2, palette.brick());
        DungeonBuilder.fill(level, x0 + 2, gy - 1, z0 - 2, x0 + 2, gy - 1, z0 + 2, palette.brick());
        DungeonBuilder.fill(level, x0 - 1, gy - 1, z0 - 2, x0 + 1, gy - 1, z0 - 2, palette.brick());
        DungeonBuilder.fill(level, x0 - 1, gy - 1, z0 + 2, x0 + 1, gy - 1, z0 + 2, palette.brick());
        DungeonBuilder.carve(level, x0, gy - 1, z0, x0 + 1, gy - 1, z0 + 1);

        // A simple iron railing around the hatch.
        DungeonBuilder.set(level, x0 - 1, gy, z0 - 1, Blocks.IRON_BARS.defaultBlockState());
        DungeonBuilder.set(level, x0 + 2, gy, z0 - 1, Blocks.IRON_BARS.defaultBlockState());
        DungeonBuilder.set(level, x0 - 1, gy, z0 + 2, Blocks.IRON_BARS.defaultBlockState());
        DungeonBuilder.set(level, x0 + 2, gy, z0 + 2, Blocks.IRON_BARS.defaultBlockState());
        DungeonBuilder.set(level, x0 - 2, gy, z0 - 2, palette.light());
    }

    private void buildHall(WorldGenLevel level, RandomSource random, DungeonPalette palette,
                           int x0, int gy, int z0, int baseY) {
        // Bedrock shell and a 15x5x11 hall.
        DungeonBuilder.shell(level, x0 - 9, baseY - 2, z0 - 7, x0 + 9, baseY + 7, z0 + 7,
                Blocks.BEDROCK.defaultBlockState());
        DungeonBuilder.carve(level, x0 - 7, baseY, z0 - 5, x0 + 7, baseY + 4, z0 + 5);

        // Decorative inner layer.
        DungeonBuilder.fill(level, x0 - 8, baseY - 1, z0 - 6, x0 + 8, baseY - 1, z0 + 6, palette.floor());
        DungeonBuilder.fill(level, x0 - 8, baseY + 5, z0 - 6, x0 + 8, baseY + 5, z0 + 6, palette.brick());
        for (int y = baseY; y <= baseY + 5; y++) {
            for (int i = -8; i <= 8; i++) {
                DungeonBuilder.set(level, x0 - 8, y, z0 + Math.max(-6, Math.min(6, i)), palette.brick());
                DungeonBuilder.set(level, x0 + 8, y, z0 + Math.max(-6, Math.min(6, i)), palette.brick());
                DungeonBuilder.set(level, x0 + i, y, z0 - 6, palette.brick());
                DungeonBuilder.set(level, x0 + i, y, z0 + 6, palette.brick());
            }
        }

        // Support pillars and ceiling lights.
        for (int dx = -4; dx <= 4; dx += 8) {
            for (int dz = -2; dz <= 2; dz += 4) {
                for (int y = baseY; y <= baseY + 4; y++) {
                    DungeonBuilder.set(level, x0 + dx, y, z0 + dz, palette.pillar());
                }
                DungeonBuilder.set(level, x0 + dx, baseY + 5, z0 + dz, palette.light());
            }
        }
        for (int x = -6; x <= 6; x += 6) {
            for (int z = -4; z <= 4; z += 4) {
                DungeonBuilder.set(level, x0 + x, baseY + 5, z0 + z, palette.light());
            }
        }

        // The shaft and the ladder spine that carries it down into the hall.
        DungeonBuilder.carve(level, x0, baseY + 5, z0, x0 + 1, gy - 1, z0 + 1);
        for (int y = baseY + 6; y <= gy - 1; y++) {
            for (int x = x0 - 1; x <= x0 + 2; x++) {
                for (int z = z0 - 1; z <= z0 + 2; z++) {
                    boolean inner = x >= x0 && x <= x0 + 1 && z >= z0 && z <= z0 + 1;
                    if (!inner) {
                        DungeonBuilder.set(level, x, y, z, palette.brick());
                    }
                }
            }
        }
        for (int y = baseY - 1; y <= baseY + 4; y++) {
            DungeonBuilder.set(level, x0 - 1, y, z0, palette.pillar());
        }
        DungeonBuilder.ladder(level, x0, baseY, z0, gy - 1, Direction.WEST);

        // Witherite ore seams in the walls, floor and ceiling.
        BlockState ore = ModBlocks.WITHERITE_ORE.get().defaultBlockState();
        for (int i = 0; i < 9; i++) {
            int y = baseY + random.nextInt(4);
            DungeonBuilder.set(level, x0 - 8, y, z0 + random.nextInt(11) - 5, ore);
            DungeonBuilder.set(level, x0 + 8, y, z0 + random.nextInt(11) - 5, ore);
        }
        for (int i = 0; i < 6; i++) {
            int x = x0 + random.nextInt(15) - 7;
            DungeonBuilder.set(level, x, baseY + random.nextInt(4), z0 - 6, ore);
            DungeonBuilder.set(level, x, baseY + random.nextInt(4), z0 + 6, ore);
        }
        for (int i = 0; i < 5; i++) {
            DungeonBuilder.set(level, x0 + random.nextInt(15) - 7, baseY - 1,
                    z0 + random.nextInt(11) - 5, ore);
        }

        // A rich pocket behind the eastern wall.
        DungeonBuilder.carve(level, x0 + 8, baseY + 1, z0 - 1, x0 + 8, baseY + 2, z0 + 1);
        DungeonBuilder.set(level, x0 + 8, baseY, z0, ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
        DungeonBuilder.set(level, x0 + 8, baseY + 1, z0 - 1, ore);
        DungeonBuilder.set(level, x0 + 8, baseY + 1, z0 + 1, ore);
        DungeonBuilder.set(level, x0 + 8, baseY + 2, z0, ore);

        // Sleeping stormite crystals on pedestals.
        for (int dx = -5; dx <= 5; dx += 10) {
            DungeonBuilder.set(level, x0 + dx, baseY, z0 - 3, palette.pillar());
            DungeonBuilder.set(level, x0 + dx, baseY + 1, z0 - 3,
                    ModBlocks.STORMITE_BLOCK.get().defaultBlockState());
            DungeonBuilder.set(level, x0 + dx, baseY, z0 + 3, palette.pillar());
            DungeonBuilder.set(level, x0 + dx, baseY + 1, z0 + 3,
                    ModBlocks.STORMITE_BLOCK.get().defaultBlockState());
        }

        // Supplies.
        DungeonBuilder.chest(level, random, x0 - 6, baseY, z0 + 4,
                WitheriteMod.id("chests/storm_bunker"));
        DungeonBuilder.chest(level, random, x0 + 6, baseY, z0 + 4,
                WitheriteMod.id("chests/storm_bunker"));
        DungeonBuilder.set(level, x0 - 6, baseY, z0 - 4, Blocks.SOUL_LANTERN.defaultBlockState());
        DungeonBuilder.set(level, x0 + 6, baseY, z0 - 4, Blocks.SOUL_LANTERN.defaultBlockState());

        DungeonBuilder.weather(level, random, x0 - 8, baseY, z0 - 6, x0 + 8, baseY + 5, z0 + 6,
                palette.brick(), palette.cracked(), 0.12F);
    }
}
