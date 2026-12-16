package com.thewitherite.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Decides which family of blocks a dungeon is built from. The same dungeon
 * therefore looks different depending on where in the world it generated:
 * plains, desert, snow, the Nether or the End.
 */
public record DungeonPalette(BlockState brick,
                             BlockState brickAlt,
                             BlockState cracked,
                             BlockState pillar,
                             BlockState floor,
                             BlockState accent,
                             BlockState light) {

    public static final DungeonPalette PLAINS = new DungeonPalette(
            Blocks.DEEPSLATE_BRICKS.defaultBlockState(),
            Blocks.DEEPSLATE_TILES.defaultBlockState(),
            Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),
            Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
            Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(),
            Blocks.SOUL_LANTERN.defaultBlockState());

    public static final DungeonPalette DESERT = new DungeonPalette(
            Blocks.CUT_SANDSTONE.defaultBlockState(),
            Blocks.SMOOTH_SANDSTONE.defaultBlockState(),
            Blocks.CHISELED_SANDSTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.SMOOTH_SANDSTONE.defaultBlockState(),
            Blocks.TERRACOTTA.defaultBlockState(),
            Blocks.LANTERN.defaultBlockState());

    public static final DungeonPalette SNOWY = new DungeonPalette(
            Blocks.STONE_BRICKS.defaultBlockState(),
            Blocks.POLISHED_ANDESITE.defaultBlockState(),
            Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
            Blocks.PACKED_ICE.defaultBlockState(),
            Blocks.SNOW_BLOCK.defaultBlockState(),
            Blocks.BLUE_ICE.defaultBlockState(),
            Blocks.SEA_LANTERN.defaultBlockState());

    public static final DungeonPalette NETHER = new DungeonPalette(
            Blocks.NETHER_BRICKS.defaultBlockState(),
            Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
            Blocks.CRACKED_NETHER_BRICKS.defaultBlockState(),
            Blocks.CHISELED_NETHER_BRICKS.defaultBlockState(),
            Blocks.BLACKSTONE.defaultBlockState(),
            Blocks.GILDED_BLACKSTONE.defaultBlockState(),
            Blocks.SHROOMLIGHT.defaultBlockState());

    public static final DungeonPalette END = new DungeonPalette(
            Blocks.END_STONE_BRICKS.defaultBlockState(),
            Blocks.PURPUR_BLOCK.defaultBlockState(),
            Blocks.END_STONE.defaultBlockState(),
            Blocks.PURPUR_PILLAR.defaultBlockState(),
            Blocks.END_STONE_BRICKS.defaultBlockState(),
            Blocks.CRYING_OBSIDIAN.defaultBlockState(),
            Blocks.SEA_LANTERN.defaultBlockState());

    public static DungeonPalette forLevel(WorldGenLevel level, BlockPos pos) {
        Level realLevel = level.getLevel();
        if (realLevel.dimension() == Level.NETHER) {
            return NETHER;
        }
        if (realLevel.dimension() == Level.END) {
            return END;
        }
        Holder<net.minecraft.world.level.biome.Biome> biome = level.getBiome(pos);
        if (biome.is(BiomeTags.IS_BADLANDS) || biome.is(BiomeTags.HAS_DESERT_PYRAMID)) {
            return DESERT;
        }
        if (biome.is(BiomeTags.IS_TAIGA) || biome.value().getBaseTemperature() < 0.15F) {
            return SNOWY;
        }
        return PLAINS;
    }
}
