package com.thewitherite.story;

import com.thewitherite.registry.ModBlocks;
import com.thewitherite.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Builds the three Story Mode setpieces around the player:
 *
 * <ul>
 *     <li>the ruined Aperture Science chamber where Chell wakes up;</li>
 *     <li>the broken Vought laboratory with the dormant GLaDOS core;</li>
 *     <li>the shattered wheat field where the story ends.</li>
 * </ul>
 *
 * <p>The setpieces are deliberately made from cheap, common blocks so that the
 * story can be started in any world without a structure datapack. Every build
 * is deterministic and only touches the area around the story origin.</p>
 */
public final class StoryBuilder {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public record Layout(BlockPos aperture, BlockPos lab, BlockPos glados, BlockPos wheat) {
    }

    private StoryBuilder() {
    }

    public static Layout build(ServerLevel level, BlockPos playerPos) {
        BlockPos aperture = new BlockPos(playerPos.getX(), playerPos.getY(), playerPos.getZ());
        // The main test route and facility now span over two kilometres. Keep
        // the wheat field opposite the waking chamber so the finale feels far
        // removed from the laboratory instead of being another nearby room.
        BlockPos lab = aperture.offset(1280, 0, 0);
        BlockPos glados = lab.offset(5, 0, 0);
        BlockPos wheat = aperture.offset(-1280, 0, 0);

        clear(level, aperture.offset(-9, -2, -8), aperture.offset(9, 9, 8));
        buildAperture(level, aperture);

        clear(level, lab.offset(-9, -2, -8), lab.offset(9, 9, 8));
        buildLab(level, lab, glados);

        clear(level, wheat.offset(-10, -2, -9), wheat.offset(10, 9, 9));
        buildWheatField(level, wheat);

        buildCorridor(level, aperture.offset(8, 0, 0), lab.offset(-8, 0, 0));
        buildFacilityBranches(level, aperture, lab);
        // Keep the final field close enough for an actual playable epilogue;
        // the immense research wings extend sideways and downward instead.
        wheat = aperture.offset(-36, 0, 0);
        clear(level, wheat.offset(-10, -2, -9), wheat.offset(10, 9, 9));
        buildWheatField(level, wheat);
        buildSurfacePath(level, aperture, wheat);
        return new Layout(aperture, lab, glados, wheat);
    }

    // ------------------------------------------------------------------
    // Aperture Science chamber
    // ------------------------------------------------------------------
    private static void buildAperture(ServerLevel level, BlockPos center) {
        int x = center.getX();
        int y = center.getY();
        int z = center.getZ();

        // Floor and a second layer so the chamber is safe above caves.
        fill(level, x - 7, y - 2, z - 6, x + 7, y - 1, z + 6,
                Blocks.POLISHED_ANDESITE.defaultBlockState());
        fill(level, x - 6, y, z - 5, x + 6, y + 6, z + 5, AIR);

        // Clean white panel walls with dark iron ribs.
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean edge = Math.abs(dx) == 7 || Math.abs(dz) == 6;
                if (edge) {
                    for (int dy = 0; dy <= 5; dy++) {
                        BlockState state = Blocks.SMOOTH_QUARTZ.defaultBlockState();
                        if ((dx == -7 || dx == 7) && (dz == -6 || dz == 6)) {
                            state = Blocks.POLISHED_ANDESITE.defaultBlockState();
                        }
                        if ((dx + dz + dy) % 9 == 0) {
                            state = Blocks.IRON_BLOCK.defaultBlockState();
                        }
                        set(level, x + dx, y + dy, z + dz, state);
                    }
                }
                set(level, x + dx, y + 6, z + dz, Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
        // Windows and lamps.
        for (int dz = -4; dz <= 4; dz += 4) {
            for (int dy = 2; dy <= 3; dy++) {
                set(level, x - 7, y + dy, z + dz, Blocks.GLASS.defaultBlockState());
                set(level, x + 7, y + dy, z + dz, Blocks.GLASS.defaultBlockState());
            }
        }
        for (int dx = -4; dx <= 4; dx += 4) {
            set(level, x + dx, y + 6, z, Blocks.SEA_LANTERN.defaultBlockState());
            set(level, x + dx, y + 6, z - 3, Blocks.SEA_LANTERN.defaultBlockState());
            set(level, x + dx, y + 6, z + 3, Blocks.SEA_LANTERN.defaultBlockState());
        }

        // East doorway into the test corridor.
        fill(level, x + 7, y, z - 1, x + 7, y + 3, z + 1, AIR);
        // A strip of orange safety paint.
        for (int dz = -5; dz <= 5; dz += 2) {
            set(level, x - 3, y - 1, z + dz, Blocks.ORANGE_CONCRETE.defaultBlockState());
        }

        // Witherite portal on the west side: the survivors' emergency exit.
        buildPortal(level, new BlockPos(x - 6, y, z));
        placeSign(level, new BlockPos(x - 5, y, z + 5), Direction.SOUTH,
                "APERTURE SCIENCE", "Emergency Witherite Gate", "Stand in the portal", "to reach the wastes");

        // Supply cache for Chell's arsenal.
        supplyChest(level, new BlockPos(x + 4, y, z + 4));
        set(level, x + 5, y, z + 4, Blocks.CRAFTING_TABLE.defaultBlockState());
        set(level, x + 4, y, z + 3, Blocks.FURNACE.defaultBlockState());
        placeSign(level, new BlockPos(x + 3, y, z + 5), Direction.SOUTH,
                "CHELL'S CACHE", "Everything you need", "to rebuild the arsenal.", "");

        placeSign(level, new BlockPos(x - 4, y, z - 5), Direction.SOUTH,
                "TEST CHAMBER 01", "The world ended.", "You are still here.", "Build. Survive. Return.");
    }

    // ------------------------------------------------------------------
    // Ruined Vought laboratory
    // ------------------------------------------------------------------
    private static void buildLab(ServerLevel level, BlockPos center, BlockPos glados) {
        int x = center.getX();
        int y = center.getY();
        int z = center.getZ();

        fill(level, x - 7, y - 2, z - 6, x + 7, y - 1, z + 6,
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
        fill(level, x - 6, y, z - 5, x + 6, y + 6, z + 5, AIR);

        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean edge = Math.abs(dx) == 7 || Math.abs(dz) == 6;
                if (!edge) {
                    continue;
                }
                for (int dy = 0; dy <= 5; dy++) {
                    // The roof and the eastern wall are broken open.
                    if (dx == 7 && dz >= -2 && dz <= 2 && dy <= 3) {
                        continue;
                    }
                    // The western wall has a doorway aligned with the test corridor.
                    if (dx == -7 && dz >= -2 && dz <= 2 && dy <= 3) {
                        continue;
                    }
                    if (dy == 5 && (dx + dz) % 5 == 0) {
                        continue;
                    }
                    BlockState state = ((dx + dz + dy) % 4 == 0)
                            ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                            : Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
                    if ((dx + dz + dy) % 11 == 0) {
                        state = Blocks.COPPER_BLOCK.defaultBlockState();
                    }
                    set(level, x + dx, y + dy, z + dz, state);
                }
                if ((dx + dz) % 4 != 0) {
                    set(level, x + dx, y + 6, z + dz, Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
                }
            }
        }
        // Broken pipes, lamps and a collapsed ceiling.
        for (int dx = -4; dx <= 4; dx += 3) {
            set(level, x + dx, y + 5, z - 3, Blocks.CHAIN.defaultBlockState());
            set(level, x + dx, y + 4, z - 3, Blocks.REDSTONE_LAMP.defaultBlockState());
        }
        for (int i = 0; i < 8; i++) {
            BlockPos debris = new BlockPos(x - 5 + (i * 3) % 10, y, z - 4 + (i * 5) % 8);
            if (level.getBlockState(debris).isAir()) {
                set(level, debris, Blocks.COBBLESTONE.defaultBlockState());
            }
        }

        // Gel test route through the ruined hall.
        placeGelRun(level, new BlockPos(x - 5, y, z + 3), Direction.EAST, 4,
                ModBlocks.SPEED_GEL.get(), ModBlocks.WITHERITE_SPEED_GEL.get());
        placeGelRun(level, new BlockPos(x - 1, y, z - 3), Direction.EAST, 3,
                ModBlocks.REPULSION_GEL.get(), ModBlocks.WITHERITE_REPULSION_GEL.get());

        // The GLaDOS core sits on a raised dais at the far end.
        set(level, glados.getX(), y - 1, glados.getZ(), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        set(level, glados.getX() - 1, y - 1, glados.getZ(), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        set(level, glados.getX() + 1, y - 1, glados.getZ(), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        set(level, glados, ModBlocks.GLADOS_CORE.get().defaultBlockState()
                .setValue(com.thewitherite.block.GladosCoreBlock.FACING, Direction.WEST));
        // Suspension hardware and observation consoles give the core chamber
        // a recognisable multi-part silhouette rather than a lone block.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean rim = Math.abs(dx) == 4 || Math.abs(dz) == 3;
                if (rim && (dx + dz) % 2 == 0) {
                    set(level, x + dx, y + 5, z + dz, ModBlocks.GLADOS_RING.get().defaultBlockState());
                }
            }
        }
        for (int dz : new int[]{-4, 4}) {
            for (int dy = 1; dy <= 4; dy++) {
                set(level, x + 4, y + dy, z + dz, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
                set(level, x - 4, y + dy, z + dz, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
            }
            set(level, x + 4, y + 2, z + dz, ModBlocks.GLADOS_MONITOR.get().defaultBlockState());
            set(level, x - 4, y + 2, z + dz, ModBlocks.GLADOS_MONITOR.get().defaultBlockState());
        }
        for (int dx = -6; dx <= 6; dx++) {
            if (Math.abs(dx) > 4) {
                set(level, x + dx, y - 1, z - 5, ModBlocks.APERTURE_DARK_PANEL.get().defaultBlockState());
                set(level, x + dx, y - 1, z + 5, ModBlocks.APERTURE_DARK_PANEL.get().defaultBlockState());
            }
        }
        set(level, glados.offset(0, 1, 0), Blocks.REDSTONE_LAMP.defaultBlockState());
        set(level, glados.offset(0, 2, 0), Blocks.CHAIN.defaultBlockState());

        placeSign(level, new BlockPos(x - 4, y, z + 4), Direction.SOUTH,
                "VOUGHT LABORATORY", "PROJECT: REVERSE STORM", "Emergency power: OFFLINE", "Core: DORMANT");
        placeSign(level, new BlockPos(x + 2, y, z - 4), Direction.SOUTH,
                "GLaDOS CORE", "Cracked core.", "Stabilize with", "all four gels.");
    }

    // ------------------------------------------------------------------
    // Broken wheat field
    // ------------------------------------------------------------------
    private static void buildWheatField(ServerLevel level, BlockPos center) {
        int x = center.getX();
        int y = center.getY();
        int z = center.getZ();

        fill(level, x - 9, y - 2, z - 8, x + 9, y - 1, z + 8,
                Blocks.COARSE_DIRT.defaultBlockState());
        fill(level, x - 8, y, z - 7, x + 8, y + 7, z + 7, AIR);
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    set(level, x + dx, y - 1, z + dz, Blocks.DIRT_PATH.defaultBlockState());
                    continue;
                }
                // The farmhouse footprint keeps its coarse dirt floor.
                if (dx >= -4 && dx <= 4 && dz >= 4) {
                    continue;
                }
                // Small irrigation puddles keep the surviving farmland hydrated.
                if (Math.abs(dx) == 4 && Math.abs(dz) == 3) {
                    set(level, x + dx, y - 1, z + dz, Blocks.WATER.defaultBlockState());
                    continue;
                }
                if (level.random.nextFloat() < 0.18F) {
                    continue; // broken, dead patches
                }
                if (level.random.nextFloat() < 0.25F) {
                    set(level, x + dx, y, z + dz, Blocks.GRASS.defaultBlockState());
                    continue;
                }
                BlockState farmland = Blocks.FARMLAND.defaultBlockState()
                        .setValue(FarmBlock.MOISTURE, 7);
                set(level, x + dx, y - 1, z + dz, farmland);
                BlockState wheat = Blocks.WHEAT.defaultBlockState()
                        .setValue(CropBlock.AGE, level.random.nextFloat() < 0.55F ? 7 : 3);
                set(level, x + dx, y, z + dz, wheat);
            }
        }
        // A collapsed farmhouse on the north edge.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = 4; dz <= 7; dz++) {
                boolean wall = dx == -4 || dx == 4 || dz == 7;
                if (wall) {
                    for (int dy = 0; dy <= 3; dy++) {
                        if ((dx + dz + dy) % 7 == 0) {
                            continue;
                        }
                        set(level, x + dx, y + dy, z + dz, Blocks.OAK_PLANKS.defaultBlockState());
                    }
                }
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            if (dx != 0) {
                set(level, x + dx, y + 3, z + 4, Blocks.OAK_PLANKS.defaultBlockState());
            }
        }
        // Broken fence around the field.
        for (int dz = -7; dz <= 7; dz += 2) {
            set(level, x - 8, y, z + dz, Blocks.OAK_FENCE.defaultBlockState());
            set(level, x + 8, y, z + dz, Blocks.OAK_FENCE.defaultBlockState());
        }
        for (int dx = -6; dx <= 6; dx += 3) {
            set(level, x + dx, y, z - 7, Blocks.OAK_FENCE.defaultBlockState());
        }
        placeSign(level, new BlockPos(x, y, z - 2), Direction.SOUTH,
                "THE LAST FIELD", "The storm passed.", "The wheat is broken.", "You are free.");
    }

    // ------------------------------------------------------------------
    // Corridors, paths and gels
    // ------------------------------------------------------------------
    private static void buildCorridor(ServerLevel level, BlockPos from, BlockPos to) {
        int y = from.getY();
        int z = from.getZ();
        int minX = Math.min(from.getX(), to.getX());
        int maxX = Math.max(from.getX(), to.getX());
        for (int x = minX; x <= maxX; x++) {
            for (int dz = -2; dz <= 2; dz++) {
                set(level, x, y - 1, z + dz, Blocks.SMOOTH_STONE.defaultBlockState());
                for (int dy = 0; dy <= 3; dy++) {
                    set(level, x, y + dy, z + dz, AIR);
                }
                set(level, x, y + 4, z + dz, Blocks.SMOOTH_STONE.defaultBlockState());
            }
            for (int dy = 0; dy <= 3; dy++) {
                set(level, x, y + dy, z - 3, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                set(level, x, y + dy, z + 3, Blocks.SMOOTH_QUARTZ.defaultBlockState());
            }
        }
        // Gel obstacle course.
        placeGelRun(level, new BlockPos(minX + 3, y, z), Direction.EAST, 3,
                ModBlocks.SPEED_GEL.get(), ModBlocks.WITHERITE_SPEED_GEL.get());
        placeGelRun(level, new BlockPos(minX + 8, y, z), Direction.EAST, 3,
                ModBlocks.REPULSION_GEL.get(), ModBlocks.WITHERITE_REPULSION_GEL.get());
        placeGelRun(level, new BlockPos(minX + 13, y, z), Direction.EAST, 3,
                ModBlocks.SPEED_GEL.get(), ModBlocks.WITHERITE_SPEED_GEL.get());
        buildAbyssParkour(level, minX + 430, y, z);
        for (int x = minX; x <= maxX; x += 6) {
            set(level, x, y + 3, z, Blocks.SEA_LANTERN.defaultBlockState());
        }
        placeSign(level, new BlockPos(minX + 1, y, z + 2), Direction.SOUTH,
                "TEST SHAFT", "Gels are still active.", "Do not stop.", "");
    }

    /** A 64-block exposed gel jump over a deep shaft before the far lab. */
    private static void buildAbyssParkour(ServerLevel level, int startX, int y, int z) {
        int endX = startX + 64;
        // Open a wide vertical chasm in the otherwise enclosed corridor.
        clear(level, new BlockPos(startX, y - 12, z - 4), new BlockPos(endX, y + 5, z + 4));
        for (int x = startX; x <= endX; x++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(level, x, y + 4, z + dz, Blocks.AIR.defaultBlockState());
            }
        }
        // Alternating narrow pads create a deliberate bounce-and-sprint line.
        for (int i = 0; i < 8; i++) {
            int px = startX + 4 + i * 8;
            int pz = z + (i % 2 == 0 ? -2 : 2);
            int py = y + (i % 3 == 0 ? 1 : 0);
            Block pad = i % 2 == 0 ? ModBlocks.REPULSION_GEL.get() : ModBlocks.WITHERITE_SPEED_GEL.get();
            fill(level, px - 1, py - 1, pz - 1, px + 1, py - 1, pz + 1, pad.defaultBlockState());
            set(level, px, py, pz, Blocks.SEA_LANTERN.defaultBlockState());
            if (i % 2 == 0) {
                set(level, px, py + 3, pz, ModBlocks.APERTURE_PANEL.get().defaultBlockState());
            }
        }
        placeSign(level, new BlockPos(startX + 2, y, z - 3), Direction.SOUTH,
                "GEL TRANSFER", "The floor ends here.", "Bounce, then sprint.", "Do not stop above the shaft.");
        // A catch platform ensures a missed jump is recoverable rather than a
        // lethal void; return stairs route the player to the test gallery.
        fill(level, startX + 2, y - 10, z - 2, endX - 2, y - 10, z + 2,
                Blocks.WATER.defaultBlockState());
        for (int i = 0; i < 8; i++) {
            int sx = endX - 2 + i;
            fill(level, sx, y - 9 + i, z - 1, sx + 1, y - 9 + i, z + 1,
                    Blocks.POLISHED_ANDESITE.defaultBlockState());
        }
    }

    /**
     * Adds large side galleries and descending maintenance shafts along the
     * long test route. Each branch is deliberately separated by open terrain
     * so the complex reads as a chain of distant, connected Aperture sectors.
     */
    private static void buildFacilityBranches(ServerLevel level, BlockPos start, BlockPos end) {
        int y = start.getY();
        int z = start.getZ();
        for (int sector = 1; sector <= 4; sector++) {
            int x = start.getX() + sector * 250;
            int floorY = y - sector * 5;
            int halfX = 22;
            int halfZ = 15;
            clear(level, new BlockPos(x - halfX, floorY, z - halfZ),
                    new BlockPos(x + halfX, floorY + 8, z + halfZ));
            fill(level, x - halfX, floorY - 2, z - halfZ, x + halfX, floorY - 1, z + halfZ,
                    (sector % 2 == 0 ? ModBlocks.APERTURE_PANEL.get() : Blocks.SMOOTH_QUARTZ).defaultBlockState());
            for (int dx = -halfX; dx <= halfX; dx++) {
                for (int dz = -halfZ; dz <= halfZ; dz++) {
                    if (Math.abs(dx) == halfX || Math.abs(dz) == halfZ) {
                        for (int dy = 0; dy <= 6; dy++) {
                            BlockState wall = dy == 2 && (dx + dz) % 4 == 0
                                    ? ModBlocks.APERTURE_GLASS.get().defaultBlockState()
                                    : (sector % 2 == 0 ? ModBlocks.APERTURE_DARK_PANEL.get()
                                    : ModBlocks.APERTURE_PANEL.get()).defaultBlockState();
                            set(level, x + dx, floorY + dy, z + dz, wall);
                        }
                    }
                }
            }
            for (int dx = -18; dx <= 18; dx += 6) {
                set(level, x + dx, floorY + 6, z, Blocks.SEA_LANTERN.defaultBlockState());
            }
            // Side annexes and paired vertical supports make the galleries
            // visibly branch away from the central kilometre-long corridor.
            for (int side : new int[]{-1, 1}) {
                int annexZ = z + side * (halfZ + 8);
                fill(level, x - 12, floorY - 2, annexZ - 6, x + 12, floorY - 1, annexZ + 6,
                        Blocks.POLISHED_ANDESITE.defaultBlockState());
                for (int dx : new int[]{-12, 12}) {
                    for (int dz = -6; dz <= 6; dz++) {
                        for (int dy = 0; dy <= 4; dy++) {
                            set(level, x + dx, floorY + dy, annexZ + dz,
                                    (dy == 2 && dz % 3 == 0) ? ModBlocks.APERTURE_GLASS.get().defaultBlockState()
                                            : Blocks.IRON_BLOCK.defaultBlockState());
                        }
                    }
                }
                for (int dy = 0; dy <= y - floorY; dy++) {
                    if (dy % 4 == 0) {
                        set(level, x + side * 20, y - dy, z + side * 10,
                                ModBlocks.GLADOS_CABLE.get().defaultBlockState());
                    }
                }
            }
            placeSign(level, new BlockPos(x - 8, floorY, z - halfZ + 1), Direction.SOUTH,
                    "APERTURE SECTOR " + sector, "Maintenance gallery", "Lower levels continue", "Keep moving.");
        }
    }

    private static void buildSurfacePath(ServerLevel level, BlockPos from, BlockPos to) {
        int y = from.getY();
        int z = from.getZ();
        int minX = Math.min(from.getX(), to.getX());
        int maxX = Math.max(from.getX(), to.getX());
        // The path stops at the doorway in the Aperture chamber's west wall so
        // the portal embedded in that wall and the chamber floor stay intact.
        int westWallX = maxX - 7;
        for (int x = minX; x <= westWallX; x++) {
            if (x == westWallX) {
                // Two-wide, three-high doorway matching the 2x3 portal interior.
                set(level, x, y - 1, z - 1, Blocks.DIRT_PATH.defaultBlockState());
                set(level, x, y - 1, z, Blocks.DIRT_PATH.defaultBlockState());
                for (int dy = 0; dy <= 2; dy++) {
                    set(level, x, y + dy, z - 1, AIR);
                    set(level, x, y + dy, z, AIR);
                }
                continue;
            }
            for (int dz = -1; dz <= 1; dz++) {
                set(level, x, y - 1, z + dz, Blocks.DIRT_PATH.defaultBlockState());
                // Cut the path through any terrain above it.
                set(level, x, y, z + dz, AIR);
                set(level, x, y + 1, z + dz, AIR);
            }
            if (x % 8 == 0) {
                set(level, x, y, z + 2, Blocks.TORCH.defaultBlockState());
            }
        }
    }

    private static void placeGelRun(ServerLevel level, BlockPos start, Direction direction, int length,
                                    Block primary, Block secondary) {
        BlockPos pos = start;
        for (int i = 0; i < length; i++) {
            Block block = (i % 2 == 0) ? primary : secondary;
            set(level, pos, block.defaultBlockState());
            pos = pos.relative(direction);
        }
    }

    private static void buildPortal(ServerLevel level, BlockPos base) {
        // A 4x5 frame in the YZ plane. Interior: 2x3.
        for (int dz = -2; dz <= 1; dz++) {
            for (int dy = -1; dy <= 3; dy++) {
                boolean frame = dz == -2 || dz == 1 || dy == -1 || dy == 3;
                BlockPos pos = base.offset(0, dy, dz);
                if (frame) {
                    set(level, pos, ModBlocks.WITHERITE_BLOCK.get().defaultBlockState());
                } else {
                    set(level, pos, ModBlocks.WITHERITE_PORTAL.get().defaultBlockState());
                }
            }
        }
        // A safe landing pad in front of the gate.
        for (int dz = -2; dz <= 1; dz++) {
            set(level, base.offset(1, -1, dz), Blocks.POLISHED_ANDESITE.defaultBlockState());
        }
    }

    // ------------------------------------------------------------------
    // Supply cache and journal
    // ------------------------------------------------------------------
    private static void supplyChest(ServerLevel level, BlockPos pos) {
        set(level, pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) {
            return;
        }
        int slot = 0;
        chest.setItem(slot++, new ItemStack(ModItems.WITHERITE.get(), 64));
        chest.setItem(slot++, new ItemStack(Items.NETHERITE_SCRAP, 32));
        chest.setItem(slot++, new ItemStack(Items.STICK, 64));
        chest.setItem(slot++, new ItemStack(Items.NETHER_STAR));
        chest.setItem(slot++, new ItemStack(Items.COMMAND_BLOCK));
        chest.setItem(slot++, new ItemStack(ModItems.STORM_FORGE_ITEM.get()));
        chest.setItem(slot++, new ItemStack(ModItems.WITHERITE_BLOCK_ITEM.get(), 16));
        chest.setItem(slot++, new ItemStack(Items.FLINT_AND_STEEL));
        chest.setItem(slot++, new ItemStack(ModItems.SPEED_GEL_ITEM.get(), 8));
        chest.setItem(slot++, new ItemStack(ModItems.REPULSION_GEL_ITEM.get(), 8));
        chest.setItem(slot++, new ItemStack(ModItems.WITHERITE_SPEED_GEL_ITEM.get(), 8));
        chest.setItem(slot++, new ItemStack(ModItems.WITHERITE_REPULSION_GEL_ITEM.get(), 8));
        chest.setItem(slot++, new ItemStack(ModItems.WITHERITE_APPLE.get(), 2));
        chest.setItem(slot++, new ItemStack(Items.GOLDEN_CARROT, 16));
        chest.setItem(slot++, journal());
    }

    private static ItemStack journal() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.getOrCreateTag().putString("title", "Chell's Journal");
        book.getOrCreateTag().putString("author", "Chell");
        ListTag pages = new ListTag();
        pages.add(page("The world ended while I was asleep. Aperture's serum became a virus, and the Wither Storm burned everything else."));
        pages.add(page("The survivors fled through a Witherite gate. The cascade resonance followed them and twisted the dimension into a graveyard."));
        pages.add(page("The old Vought lab still has its gel test route. Speed, repulsion, witherite speed and sticky witherite repulsion gel can hold GLaDOS's cracked core together. Press all four gels onto her core to save her."));
        pages.add(page("Forge the full arsenal: Witherite armour, five tools and the Stormbreaker. Find the Star in the Witherite Dimension, bring it home, build the Reverse Storm, then switch GLaDOS on. Maybe then the wheat will grow again."));
        book.getOrCreateTag().put("pages", pages);
        return book;
    }

    private static StringTag page(String text) {
        return StringTag.valueOf(Component.Serializer.toJson(Component.literal(text)));
    }

    // ------------------------------------------------------------------
    // Low-level helpers
    // ------------------------------------------------------------------
    private static void placeSign(ServerLevel level, BlockPos pos, Direction facing, String... lines) {
        BlockState state = Blocks.OAK_SIGN.defaultBlockState()
                .setValue(StandingSignBlock.ROTATION, facing.get2DDataValue() * 4);
        set(level, pos, state);
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            SignText text = sign.getFrontText();
            for (int i = 0; i < 4; i++) {
                text = text.setMessage(i, Component.literal(i < lines.length ? lines[i] : ""));
            }
            sign.setText(text, true);
            sign.setChanged();
        }
    }

    private static void fill(ServerLevel level, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    set(level, new BlockPos(x, y, z), state);
                }
            }
        }
    }

    private static void clear(ServerLevel level, BlockPos from, BlockPos to) {
        fill(level, from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ(), AIR);
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_ALL);
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        set(level, new BlockPos(x, y, z), state);
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        set(level, pos, block.defaultBlockState());
    }
}
