package com.thewitherite.worldgen;

import com.mojang.serialization.Codec;
import com.thewitherite.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Human constructions found in the Witherite Dimension: a wrecked "power plant",
 * an abandoned shop and a small ruined city house, plus broken witherite portal
 * frames. Each placement picks one at random from a deterministic seed.
 */
public class HumanRuinsFeature extends Feature<NoneFeatureConfiguration> {
    public HumanRuinsFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, origin);
        int kind = random.nextInt(4);
        switch (kind) {
            case 0 -> powerPlant(level, random, ground);
            case 1 -> shop(level, random, ground);
            case 2 -> cityHouse(level, random, ground);
            default -> portalRuin(level, random, ground);
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Structures
    // ------------------------------------------------------------------

    private void powerPlant(WorldGenLevel level, RandomSource random, BlockPos base) {
        // A wide concrete hall with a broken reactor core.
        BlockState concrete = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState cracked = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        BlockState metal = Blocks.IRON_BLOCK.defaultBlockState();
        DungeonBuilder.carve(level, base.getX() - 9, base.getY(), base.getZ() - 7,
                base.getX() + 9, base.getY() + 6, base.getZ() + 7);
        DungeonBuilder.shell(level, base.getX() - 9, base.getY() - 1, base.getZ() - 7,
                base.getX() + 9, base.getY() + 6, base.getZ() + 7, concrete);
        DungeonBuilder.fill(level, base.getX() - 8, base.getY() - 1, base.getZ() - 6,
                base.getX() + 8, base.getY() - 1, base.getZ() + 6, metal);
        // Reactor tower with a glowing core.
        DungeonBuilder.shell(level, base.getX() - 3, base.getY(), base.getZ() - 3,
                base.getX() + 3, base.getY() + 4, base.getZ() + 3, cracked);
        DungeonBuilder.fill(level, base.getX(), base.getY(), base.getZ(),
                base.getX(), base.getY() + 3, base.getZ(), Blocks.LAVA.defaultBlockState());
        // Broken roof.
        for (int x = -9; x <= 9; x++) {
            for (int z = -7; z <= 7; z++) {
                if (random.nextFloat() < 0.35F) {
                    DungeonBuilder.set(level, base.getX() + x, base.getY() + 6, base.getZ() + z,
                            Blocks.AIR.defaultBlockState());
                }
            }
        }
        DungeonBuilder.chest(level, random, base.getX() + 6, base.getY(), base.getZ() + 4,
                new net.minecraft.resources.ResourceLocation("witherite", "chests/storm_bunker"));
    }

    private void shop(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockState wall = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState floor = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState glass = Blocks.GLASS.defaultBlockState();
        DungeonBuilder.carve(level, base.getX() - 5, base.getY(), base.getZ() - 5,
                base.getX() + 5, base.getY() + 4, base.getZ() + 5);
        DungeonBuilder.fill(level, base.getX() - 5, base.getY() - 1, base.getZ() - 5,
                base.getX() + 5, base.getY() - 1, base.getZ() + 5, floor);
        DungeonBuilder.shell(level, base.getX() - 5, base.getY(), base.getZ() - 5,
                base.getX() + 5, base.getY() + 4, base.getZ() + 5, wall);
        // Display windows on the front.
        for (int x = -4; x <= 4; x++) {
            for (int y = 1; y <= 2; y++) {
                DungeonBuilder.set(level, base.getX() + x, base.getY() + y, base.getZ() + 5, glass);
            }
        }
        DungeonBuilder.carve(level, base.getX() - 1, base.getY(), base.getZ() + 5,
                base.getX() + 1, base.getY() + 2, base.getZ() + 5);
        DungeonBuilder.chest(level, random, base.getX() - 3, base.getY(), base.getZ() - 3,
                new net.minecraft.resources.ResourceLocation("witherite", "chests/rubble_dungeon"));
        DungeonBuilder.chest(level, random, base.getX() + 3, base.getY(), base.getZ() - 3,
                new net.minecraft.resources.ResourceLocation("witherite", "chests/rubble_dungeon"));
    }

    private void cityHouse(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockState brick = Blocks.BRICKS.defaultBlockState();
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        DungeonBuilder.carve(level, base.getX() - 4, base.getY(), base.getZ() - 4,
                base.getX() + 4, base.getY() + 5, base.getZ() + 4);
        DungeonBuilder.fill(level, base.getX() - 4, base.getY() - 1, base.getZ() - 4,
                base.getX() + 4, base.getY() - 1, base.getZ() + 4, planks);
        DungeonBuilder.shell(level, base.getX() - 4, base.getY(), base.getZ() - 4,
                base.getX() + 4, base.getY() + 5, base.getZ() + 4, brick);
        DungeonBuilder.carve(level, base.getX(), base.getY(), base.getZ() + 4,
                base.getX() + 1, base.getY() + 1, base.getZ() + 4);
        // Collapse one corner.
        for (int y = 0; y < 4; y++) {
            DungeonBuilder.set(level, base.getX() - 4, base.getY() + y, base.getZ() - 4,
                    Blocks.AIR.defaultBlockState());
        }
        DungeonBuilder.chest(level, random, base.getX() + 2, base.getY(), base.getZ() - 2,
                new net.minecraft.resources.ResourceLocation("witherite", "chests/rubble_dungeon"));
    }

    private void portalRuin(WorldGenLevel level, RandomSource random, BlockPos base) {
        // A broken witherite portal frame (turquoise gateway long dead).
        BlockState frame = ModBlocks.WITHERITE_BLOCK.get().defaultBlockState();
        int height = 4 + random.nextInt(3);
        for (int y = 0; y < height; y++) {
            DungeonBuilder.set(level, base.getX() - 1, base.getY() + y, base.getZ(), frame);
            DungeonBuilder.set(level, base.getX() + 2, base.getY() + y, base.getZ(), frame);
        }
        DungeonBuilder.set(level, base.getX(), base.getY() - 1, base.getZ(), frame);
        DungeonBuilder.set(level, base.getX() + 1, base.getY() - 1, base.getZ(), frame);
        if (random.nextBoolean()) {
            DungeonBuilder.set(level, base.getX(), base.getY() + height, base.getZ(), frame);
        }
        if (random.nextBoolean()) {
            DungeonBuilder.set(level, base.getX() + 1, base.getY() + height, base.getZ(), frame);
        }
        // A dormant turquoise portal fragment, two blocks high.
        if (random.nextFloat() < 0.5F) {
            DungeonBuilder.set(level, base.getX(), base.getY(), base.getZ(),
                    ModBlocks.WITHERITE_PORTAL.get().defaultBlockState());
        }
    }
}
