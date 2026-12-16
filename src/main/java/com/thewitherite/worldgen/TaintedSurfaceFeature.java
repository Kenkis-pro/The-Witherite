package com.thewitherite.worldgen;

import com.mojang.serialization.Codec;
import com.thewitherite.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Paints the witherite dimension: turns the surface into tainted flesh and
 * scatters witherite/stormite ore veins through the stone underneath.
 */
public class TaintedSurfaceFeature extends Feature<NoneFeatureConfiguration> {
    private static final int RADIUS = 5;
    private static final int DEPTH = 4;

    public TaintedSurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        Block taintedFlesh = block("witherstormmod:tainted_flesh_block");
        Block taintedDirt = block("witherstormmod:tainted_dirt");
        Block infectedFlesh = block("witherstormmod:infected_flesh_block");
        BlockState flesh = (taintedFlesh != null ? taintedFlesh : Blocks.NETHERRACK).defaultBlockState();
        BlockState dirt = (taintedDirt != null ? taintedDirt : Blocks.NETHERRACK).defaultBlockState();
        BlockState infected = (infectedFlesh != null ? infectedFlesh : Blocks.NETHERRACK).defaultBlockState();

        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                BlockPos surface = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG,
                        origin.offset(dx, 0, dz));
                int topY = surface.getY() - 1;
                for (int dy = 0; dy < DEPTH; dy++) {
                    BlockPos pos = new BlockPos(surface.getX(), topY - dy, surface.getZ());
                    if (!level.getBlockState(pos).isSolid()) {
                        continue;
                    }
                    BlockState replacement = dy == 0 ? flesh : (dy <= 2 ? dirt : infected);
                    level.setBlock(pos, replacement, Block.UPDATE_CLIENTS);
                    // Ore veins inside the tainted shell.
                    if (dy > 0 && dy < DEPTH - 1 && random.nextFloat() < 0.08F) {
                        level.setBlock(pos, ModBlocks.WITHERITE_ORE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    } else if (dy > 0 && random.nextFloat() < 0.05F) {
                        level.setBlock(pos, ModBlocks.STORMITE_BLOCK.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        return true;
    }

    private static Block block(String id) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
    }
}
