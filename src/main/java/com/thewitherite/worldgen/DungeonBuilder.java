package com.thewitherite.worldgen;

import com.thewitherite.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Small helpers shared by the dungeon features. Everything is written with
 * explicit coordinates so that generation stays deterministic and cheap.
 */
final class DungeonBuilder {
    private DungeonBuilder() {
    }

    static void fill(WorldGenLevel level, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        int minX = Math.min(x1, x2);
        int minY = Math.min(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxX = Math.max(x1, x2);
        int maxY = Math.max(y1, y2);
        int maxZ = Math.max(z1, z2);
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    static void carve(WorldGenLevel level, int x1, int y1, int z1, int x2, int y2, int z2) {
        fill(level, x1, y1, z1, x2, y2, z2, Blocks.AIR.defaultBlockState());
    }

    /** Solid box of the given material with a one block thick shell. */
    static void shell(WorldGenLevel level, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        int minX = Math.min(x1, x2);
        int minY = Math.min(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxX = Math.max(x1, x2);
        int maxY = Math.max(y1, y2);
        int maxZ = Math.max(z1, z2);
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    boolean edge = x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ;
                    if (edge) {
                        level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    static void set(WorldGenLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
    }

    static void door(WorldGenLevel level, int x, int y, int z, Direction facing) {
        BlockState lower = ModBlocks.RUBBLE_DOOR.get().defaultBlockState()
                .setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, false)
                .setValue(DoorBlock.POWERED, false)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState upper = lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
        set(level, x, y, z, lower);
        set(level, x, y + 1, z, upper);
    }

    /**
     * @param supportSide the direction in which the ladder's supporting wall lies
     */
    static void ladder(WorldGenLevel level, int x, int y1, int z, int y2, Direction supportSide) {
        BlockState state = Blocks.LADDER.defaultBlockState()
                .setValue(LadderBlock.FACING, supportSide.getOpposite());
        int min = Math.min(y1, y2);
        int max = Math.max(y1, y2);
        for (int y = min; y <= max; y++) {
            set(level, x, y, z, state);
        }
    }

    static void chest(WorldGenLevel level, RandomSource random, int x, int y, int z, ResourceLocation lootTable) {
        BlockPos pos = new BlockPos(x, y, z);
        level.setBlock(pos, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH)
                .setValue(ChestBlock.TYPE, net.minecraft.world.level.block.state.properties.ChestType.SINGLE)
                .setValue(ChestBlock.WATERLOGGED, false), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(lootTable, random.nextLong());
        }
    }

    /** Randomly swaps some of the just-placed bricks for cracked variants. */
    static void weather(WorldGenLevel level, RandomSource random,
                        int x1, int y1, int z1, int x2, int y2, int z2,
                        BlockState match, BlockState cracked, float chance) {
        for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (level.getBlockState(pos) == match && random.nextFloat() < chance) {
                        level.setBlock(pos, cracked, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }
}
