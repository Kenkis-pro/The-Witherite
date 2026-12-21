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

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the Study Mode complex: a walk through Aperture Science history from
 * the 1947 garage and the 1960s labs of Cave Johnson, down through the GLaDOS
 * project and the Enrichment Center, out to the wheat field. Every zone has a
 * checkpoint that shows a famous subtitle when reached.
 */
public final class StudyBuilder {
    /** Eighty-block galleries make the full 13-era route a little over 1 km. */
    public static final int ZONE_LENGTH = 80;
    public static final int ZONE_COUNT = 14;

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public record Layout(BlockPos start, BlockPos wheat, BlockPos glados) {
    }

    private StudyBuilder() {
    }

    public static BlockPos checkpoint(BlockPos origin, int index) {
        return new BlockPos(origin.getX() + index * ZONE_LENGTH + ZONE_LENGTH / 2, origin.getY(), origin.getZ());
    }

    public static List<BlockPos> checkpoints(BlockPos origin) {
        List<BlockPos> list = new ArrayList<>();
        for (int i = 0; i < ZONE_COUNT; i++) {
            list.add(checkpoint(origin, i));
        }
        return list;
    }

    public static BlockPos startPos(BlockPos origin) {
        return new BlockPos(origin.getX() + 2, origin.getY(), origin.getZ());
    }

    public static Layout build(ServerLevel level, BlockPos origin) {
        int y = origin.getY();
        int z = origin.getZ();

        // Flat, safe corridor from the 1947 garage to the last lab zone.
        for (int i = 0; i < ZONE_COUNT - 1; i++) {
            int x0 = origin.getX() + i * ZONE_LENGTH;
            int x1 = x0 + ZONE_LENGTH - 1;
            clear(level, new BlockPos(x0 - 1, y, z - 7), new BlockPos(x1 + 1, y + 9, z + 7));
            fill(level, x0 - 1, y - 2, z - 7, x1 + 1, y - 1, z + 7,
                    (i < 4 ? Blocks.STONE : Blocks.DEEPSLATE).defaultBlockState());
        }

        BlockState[] floors = {
                Blocks.STONE_BRICKS.defaultBlockState(), Blocks.SMOOTH_STONE.defaultBlockState(),
                Blocks.POLISHED_ANDESITE.defaultBlockState(), Blocks.SMOOTH_STONE.defaultBlockState(),
                Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                Blocks.POLISHED_ANDESITE.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(),
                Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                ModBlocks.APERTURE_PANEL.get().defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
        };
        BlockState[] walls = {
                Blocks.OAK_PLANKS.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState(),
                Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.OAK_PLANKS.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                Blocks.COPPER_BLOCK.defaultBlockState(), Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
        };
        BlockState[] accents = {
                Blocks.COBBLESTONE.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(),
                Blocks.ORANGE_CONCRETE.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(),
                Blocks.BOOKSHELF.defaultBlockState(), Blocks.GLASS.defaultBlockState(),
                Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(),
                Blocks.GLASS.defaultBlockState(), ModBlocks.GLADOS_RING.get().defaultBlockState(),
                ModBlocks.APERTURE_GLASS.get().defaultBlockState(), ModBlocks.APERTURE_DARK_PANEL.get().defaultBlockState(),
                Blocks.MOSS_BLOCK.defaultBlockState()
        };
        String[][] plaques = {
                {"APERTURE SCIENCE", "1947 - The garage", "We do what we must", "because we can."},
                {"1950s", "Shower curtain tests", "Counterfeit test subjects", "welcome."},
                {"1952 - GEL RESEARCH", "Repulsion: blue", "Speed: orange", "Do not drink."},
                {"1954 - EXPANSION", "Testing gets bigger.", "Subjects get fewer.", ""},
                {"1961 - CAVE JOHNSON", "CEO's office", "Science is not about", "why. It is about why not."},
                {"1968 - BRING YOUR", "DAUGHTER TO WORK DAY", "What could possibly", "go wrong?"},
                {"1968 - INNOVATORS", "Aperture Science", "Innovators of the", "1950s and 60s."},
                {"1971 - GLaDOS", "Genetic Lifeform and", "Disk Operating System", "Project begins."},
                {"1975 - TEST CHAMBERS", "The Enrichment Center", "promises a safe", "testing environment."},
                {"GLaDOS CORE", "She is awake.", "She is watching.", "Say hello."},
                {"ENRICHMENT CENTER", "Test Chamber 01", "Aperture Panel", "White surfaces only."},
                {"TEST CHAMBER 02", "Gels are optional.", "Survival is not.", "Good luck."},
                {"ABANDONED WING", "Aperture Science", "We are done here.", "Thank you."}
        };

        for (int i = 0; i < 13; i++) {
            int x0 = origin.getX() + i * ZONE_LENGTH;
            buildZone(level, x0, y, z, i, floors[i], walls[i], accents[i], plaques[i]);
        }

        BlockPos glados = new BlockPos(origin.getX() + 9 * ZONE_LENGTH + ZONE_LENGTH / 2, y, z - 2);
        BlockPos wheat = checkpoint(origin, 13);
        buildWheatField(level, wheat);
        return new Layout(startPos(origin), wheat, glados);
    }

    private static void buildZone(ServerLevel level, int x0, int y, int z, int index,
                                  BlockState floor, BlockState wall, BlockState accent, String[] plaque) {
        int x1 = x0 + ZONE_LENGTH - 1;
        // Floor, central accent path and gel strips.
        for (int x = x0; x <= x1; x++) {
            for (int dz = -4; dz <= 4; dz++) {
                BlockState under = Math.abs(dz) <= 1 && (x - x0) % 6 < 2 ? accent : floor;
                set(level, x, y - 1, z + dz, under);
            }
            // Side walls with windows.
            for (int dy = 0; dy <= 4; dy++) {
                BlockState side = wall;
                if ((x - x0) % 6 == 2 && (dy == 2 || dy == 3)) {
                    side = Blocks.GLASS.defaultBlockState();
                } else if ((x - x0) % 8 == 0 && dy == 2) {
                    side = accent;
                }
                set(level, x, y + dy, z - 5, side);
                set(level, x, y + dy, z + 5, side);
            }
            // Arched roof beams and lamps.
            if ((x - x0) % 6 == 0) {
                for (int dz = -5; dz <= 5; dz++) {
                    set(level, x, y + 5, z + dz, wall);
                }
            }
            if ((x - x0) % 8 == 4) {
                set(level, x, y + 4, z, Blocks.SEA_LANTERN.defaultBlockState());
                set(level, x, y + 5, z, Blocks.SEA_LANTERN.defaultBlockState());
            }
        }
        // End caps only between different eras, leaving door gaps.
        for (int dz = -5; dz <= 5; dz++) {
            for (int dy = 0; dy <= 4; dy++) {
                if (Math.abs(dz) <= 1 && dy <= 3) {
                    continue;
                }
                set(level, x0, y + dy, z + dz, wall);
            }
        }

        // Checkpoint marker in the middle of the zone.
        int cx = x0 + ZONE_LENGTH / 2;
        set(level, cx, y - 1, z, Blocks.SEA_LANTERN.defaultBlockState());
        set(level, cx, y - 1, z - 1, accent);
        set(level, cx, y - 1, z + 1, accent);
        set(level, cx, y, z - 4, Blocks.GOLD_BLOCK.defaultBlockState());

        // Era-specific decorations.
        switch (index) {
            case 0 -> {
                set(level, x0 + 3, y, z + 3, Blocks.CRAFTING_TABLE.defaultBlockState());
                set(level, x0 + 4, y, z + 3, Blocks.FURNACE.defaultBlockState());
                set(level, x0 + 5, y, z + 3, Blocks.BARREL.defaultBlockState());
                placeGel(level, x0 + 10, y - 1, z, ModBlocks.SPEED_GEL.get());
            }
            case 1 -> {
                for (int k = 0; k < 3; k++) {
                    int bx = x0 + 4 + k * 5;
                    set(level, bx, y, z - 4, Blocks.IRON_BARS.defaultBlockState());
                    set(level, bx, y + 1, z - 4, Blocks.WHITE_CARPET.defaultBlockState());
                    set(level, bx, y + 2, z - 4, Blocks.IRON_BARS.defaultBlockState());
                }
            }
            case 2 -> {
                for (int k = 0; k < 5; k++) {
                    set(level, x0 + 3 + k, y - 1, z + 2, (k % 2 == 0 ? ModBlocks.REPULSION_GEL : ModBlocks.SPEED_GEL)
                            .get().defaultBlockState());
                    set(level, x0 + 3 + k, y - 1, z - 2, (k % 2 == 0 ? ModBlocks.SPEED_GEL : ModBlocks.REPULSION_GEL)
                            .get().defaultBlockState());
                }
            }
            case 4 -> {
                for (int k = 0; k < 3; k++) {
                    set(level, x0 + 4 + k, y, z - 4, Blocks.BOOKSHELF.defaultBlockState());
                }
                set(level, x0 + 8, y, z - 3, Blocks.DARK_OAK_FENCE.defaultBlockState());
                set(level, x0 + 8, y, z - 2, Blocks.OAK_SLAB.defaultBlockState());
            }
            case 5 -> {
                set(level, x0 + 5, y, z + 3, Blocks.CAKE.defaultBlockState());
                set(level, x0 + 6, y, z + 3, Blocks.CHEST.defaultBlockState());
                for (int k = 0; k < 4; k++) {
                    set(level, x0 + 10 + k, y, z - 4, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                    set(level, x0 + 10 + k, y + 1, z - 4, Blocks.GLASS.defaultBlockState());
                }
            }
            case 7 -> {
                for (int k = 0; k < 4; k++) {
                    set(level, x0 + 4 + k * 4, y + 3, z - 4, ModBlocks.GLADOS_MONITOR.get().defaultBlockState());
                    set(level, x0 + 4 + k * 4, y + 4, z - 4, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
                    set(level, x0 + 4 + k * 4, y + 4, z - 3, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
                }
            }
            case 8 -> {
                for (int k = 0; k < 3; k++) {
                    int px = x0 + 5 + k * 6;
                    set(level, px, y, z - 3, Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
                    set(level, px, y + 1, z - 3, Blocks.SEA_LANTERN.defaultBlockState());
                    set(level, px, y - 1, z, ModBlocks.WITHERITE_REPULSION_GEL.get().defaultBlockState());
                }
            }
            case 9 -> buildGladosShrine(level, cx, y, z);
            case 10 -> {
                for (int k = 0; k < 6; k++) {
                    set(level, x0 + 3 + k, y, z + 4, ModBlocks.APERTURE_PANEL.get().defaultBlockState());
                }
                set(level, x0 + 6, y + 2, z + 4, ModBlocks.APERTURE_DARK_PANEL.get().defaultBlockState());
                set(level, x0 + 6, y + 3, z + 4, ModBlocks.APERTURE_DARK_PANEL.get().defaultBlockState());
                set(level, x0 + 6, y + 4, z + 4, ModBlocks.APERTURE_DARK_PANEL.get().defaultBlockState());
                placeGel(level, x0 + 12, y - 1, z + 3, ModBlocks.WITHERITE_SPEED_GEL.get());
                placeGel(level, x0 + 13, y - 1, z + 3, ModBlocks.WITHERITE_SPEED_GEL.get());
                placeGel(level, x0 + 14, y - 1, z + 3, ModBlocks.REPULSION_GEL.get());
            }
            case 11 -> {
                BlockPos chestPos = new BlockPos(x0 + 5, y, z + 3);
                set(level, chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
                if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                    chest.setItem(0, new ItemStack(ModItems.WITHERITE.get(), 8));
                    chest.setItem(1, new ItemStack(ModItems.WITHERITE_SPEED_GEL_ITEM.get(), 8));
                    chest.setItem(2, new ItemStack(ModItems.WITHERITE_REPULSION_GEL_ITEM.get(), 8));
                }
            }
            case 12 -> {
                for (int k = 0; k < 5; k++) {
                    set(level, x0 + 4 + k * 3, y, z + 4, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
                    if (k % 2 == 0) {
                        set(level, x0 + 4 + k * 3, y + 1, z + 4, Blocks.AZALEA_LEAVES.defaultBlockState());
                        set(level, x0 + 4 + k * 3, y + 4, z - 3, Blocks.HANGING_ROOTS.defaultBlockState());
                    }
                }
            }
            default -> {
            }
        }

        // A readable plaque inside the zone.
        placeSign(level, new BlockPos(x0 + 3, y, z - 4), Direction.SOUTH, plaque);
    }

    private static void buildGladosShrine(ServerLevel level, int cx, int y, int z) {
        // A ring portal frame in the wall behind the core.
        for (int dy = -1; dy <= 4; dy++) {
            for (int dz = -3; dz <= 1; dz++) {
                boolean edge = dy == -1 || dy == 4 || dz == -3 || dz == 1;
                boolean innerCorner = (dy == -1 || dy == 4) && (dz == -3 || dz == 1);
                if (innerCorner) {
                    continue;
                }
                BlockPos pos = new BlockPos(cx, y + dy, z - 4 + dz);
                if (edge) {
                    set(level, pos, ModBlocks.GLADOS_RING.get().defaultBlockState());
                } else {
                    set(level, pos, AIR);
                }
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            set(level, cx + dx, y - 1, z - 2, ModBlocks.GLADOS_RING.get().defaultBlockState());
            set(level, cx + dx, y, z - 2, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        }
        set(level, cx, y, z - 2, ModBlocks.GLADOS_CORE.get().defaultBlockState());
        set(level, cx - 2, y + 2, z - 4, ModBlocks.GLADOS_MONITOR.get().defaultBlockState());
        set(level, cx + 2, y + 2, z - 4, ModBlocks.GLADOS_MONITOR.get().defaultBlockState());
        set(level, cx - 2, y + 3, z - 4, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
        set(level, cx + 2, y + 3, z - 4, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
        for (int dz = -3; dz <= 1; dz += 2) {
            set(level, cx - 3, y + 4, z - 2 + dz, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
            set(level, cx + 3, y + 4, z - 2 + dz, ModBlocks.GLADOS_CABLE.get().defaultBlockState());
        }
    }

    private static void buildWheatField(ServerLevel level, BlockPos center) {
        int x = center.getX();
        int y = center.getY();
        int z = center.getZ();
        clear(level, new BlockPos(x - 12, y, z - 8), new BlockPos(x + 12, y + 9, z + 8));
        fill(level, x - 12, y - 2, z - 8, x + 12, y - 1, z + 8, Blocks.COARSE_DIRT.defaultBlockState());
        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    set(level, x + dx, y - 1, z + dz, Blocks.DIRT_PATH.defaultBlockState());
                    continue;
                }
                if (Math.abs(dx) == 11 && Math.abs(dz) == 7) {
                    set(level, x + dx, y, z + dz, Blocks.OAK_FENCE.defaultBlockState());
                }
                if (Math.abs(dx) <= 2 && dz >= 3) {
                    continue;
                }
                if (level.random.nextFloat() < 0.15F) {
                    continue;
                }
                set(level, x + dx, y - 1, z + dz, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
                set(level, x + dx, y, z + dz, Blocks.WHEAT.defaultBlockState()
                        .setValue(CropBlock.AGE, level.random.nextFloat() < 0.7F ? 7 : 4));
            }
        }
        // A small farmhouse silhouette on the north edge.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = 3; dz <= 6; dz++) {
                boolean wall = dx == -2 || dx == 2 || dz == 6 || (dz == 3 && Math.abs(dx) == 2);
                if (wall) {
                    for (int dy = 0; dy <= 3; dy++) {
                        set(level, x + dx, y + dy, z + dz, Blocks.OAK_PLANKS.defaultBlockState());
                    }
                }
            }
        }
        set(level, x, y + 3, z + 3, Blocks.AIR.defaultBlockState());
        set(level, x, y + 2, z + 3, Blocks.AIR.defaultBlockState());
        set(level, x, y, z + 3, Blocks.AIR.defaultBlockState());
        set(level, x, y + 1, z + 3, Blocks.AIR.defaultBlockState());
        placeSign(level, new BlockPos(x, y, z - 2), Direction.SOUTH,
                "THE WHEAT FIELD", "The labs are behind you.", "The wheat is growing.", "You are free.");
    }

    private static void placeGel(ServerLevel level, int x, int y, int z, Block gel) {
        set(level, x, y, z, gel.defaultBlockState());
    }

    private static StringTag page(String text) {
        return StringTag.valueOf(Component.Serializer.toJson(Component.literal(text)));
    }

    private static void placeSign(ServerLevel level, BlockPos pos, Direction facing, String... lines) {
        set(level, pos, Blocks.AIR.defaultBlockState());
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
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2);
        int maxZ = Math.max(z1, z2);
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    set(level, x, y, z, state);
                }
            }
        }
    }

    private static void clear(ServerLevel level, BlockPos from, BlockPos to) {
        fill(level, from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ(), AIR);
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_ALL);
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_ALL);
    }
}
