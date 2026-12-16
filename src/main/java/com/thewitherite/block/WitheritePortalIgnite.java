package com.thewitherite.block;

import com.thewitherite.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Lights the witherite portal when the player right-clicks a witherite-family
 * frame block with flint and steel.
 *
 * <p>Vanilla only lights obsidian frames. This handler finds the smallest
 * vertical rectangle of witherite/stormite frame around the clicked block, then
 * fills the interior with {@link WitheritePortalBlock}.</p>
 */
public final class WitheritePortalIgnite {
    private static final int MAX_WIDTH = 21;
    private static final int MAX_HEIGHT = 21;
    private static final int MIN_WIDTH = 2;
    private static final int MIN_HEIGHT = 3;

    @SubscribeEvent
    public void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!event.getItemStack().is(Items.FLINT_AND_STEEL)) {
            return;
        }
        BlockPos pos = event.getPos();
        if (!isFrame(level.getBlockState(pos))) {
            return;
        }
        Direction.Axis axis = event.getFace() == null ? Direction.Axis.X : event.getFace().getAxis();
        if (axis == Direction.Axis.Y) {
            axis = Direction.Axis.X;
        }
        if (tryLight(level, pos, axis)) {
            event.setCanceled(true);
            net.minecraft.world.entity.player.Player player = event.getEntity();
            event.getItemStack().hurtAndBreak(1, player,
                    p -> p.broadcastBreakEvent(event.getHand()));
        }
    }

    private static boolean tryLight(ServerLevel level, BlockPos frame, Direction.Axis axis) {
        Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        // The clicked block may be any of the four sides of the ring. Try it as
        // the bottom-left corner after scanning a small neighbourhood for corners.
        for (int dy = -MAX_HEIGHT; dy <= 0; dy++) {
            for (int dx = -MAX_WIDTH; dx <= 0; dx++) {
                BlockPos corner = frame.offset(right.getStepX() * dx, dy, right.getStepZ() * dx);
                if (!isFrame(level.getBlockState(corner))) {
                    continue;
                }
                // corner is the bottom-left frame block; interior starts +1 right, +1 up.
                BlockPos inside = corner.offset(right.getStepX(), 1, right.getStepZ());
                if (!isOpening(level.getBlockState(inside))) {
                    continue;
                }
                int width = measureWidth(level, inside, right);
                if (width < MIN_WIDTH) {
                    continue;
                }
                int height = measureHeight(level, inside);
                if (height < MIN_HEIGHT) {
                    continue;
                }
                if (ringIsValid(level, corner, right, width, height)) {
                    fillPortal(level, inside, right, width, height);
                    return true;
                }
            }
        }
        return false;
    }

    private static int measureWidth(ServerLevel level, BlockPos inside, Direction right) {
        int width = 0;
        BlockPos cursor = inside;
        while (width < MAX_WIDTH && isOpening(level.getBlockState(cursor))) {
            width++;
            cursor = cursor.offset(right.getStepX(), 0, right.getStepZ());
        }
        return width;
    }

    private static int measureHeight(ServerLevel level, BlockPos inside) {
        int height = 0;
        BlockPos cursor = inside;
        while (height < MAX_HEIGHT && isOpening(level.getBlockState(cursor))) {
            height++;
            cursor = cursor.above();
        }
        return height;
    }

    private static boolean ringIsValid(ServerLevel level, BlockPos corner, Direction right, int width, int height) {
        BlockPos inside = corner.offset(right.getStepX(), 1, right.getStepZ());
        // Interior must be fully air.
        for (int dy = 0; dy < height; dy++) {
            for (int dx = 0; dx < width; dx++) {
                if (!isOpening(level.getBlockState(inside.offset(right.getStepX() * dx, dy, right.getStepZ() * dx)))) {
                    return false;
                }
            }
        }
        // Bottom row (y = corner.y).
        for (int dx = 0; dx <= width + 1; dx++) {
            if (!isFrame(level.getBlockState(corner.offset(right.getStepX() * dx, 0, right.getStepZ() * dx)))) {
                return false;
            }
        }
        // Top row (y = corner.y + height + 1).
        int topY = 1 + height;
        for (int dx = 0; dx <= width + 1; dx++) {
            if (!isFrame(level.getBlockState(corner.offset(right.getStepX() * dx, topY, right.getStepZ() * dx)))) {
                return false;
            }
        }
        // Left column (x = corner.x), rows 1..height.
        for (int dy = 1; dy <= height; dy++) {
            if (!isFrame(level.getBlockState(corner.offset(0, dy, 0)))) {
                return false;
            }
        }
        // Right column (x = corner.x + width + 1), rows 1..height.
        int rightX = width + 1;
        for (int dy = 1; dy <= height; dy++) {
            if (!isFrame(level.getBlockState(corner.offset(right.getStepX() * rightX, dy, right.getStepZ() * rightX)))) {
                return false;
            }
        }
        return true;
    }

    private static void fillPortal(ServerLevel level, BlockPos inside, Direction right, int width, int height) {
        BlockState portal = ModBlocks.WITHERITE_PORTAL.get().defaultBlockState();
        for (int dy = 0; dy < height; dy++) {
            for (int dx = 0; dx < width; dx++) {
                BlockPos pos = inside.offset(right.getStepX() * dx, dy, right.getStepZ() * dx);
                level.setBlock(pos, portal, 3);
            }
        }
    }

    private static boolean isOpening(BlockState state) {
        return state.isAir() || state.is(ModBlocks.WITHERITE_PORTAL.get());
    }

    private static boolean isFrame(BlockState state) {
        return state.is(ModBlocks.WITHERITE_BLOCK.get()) || state.is(ModBlocks.STORMITE_BLOCK.get());
    }
}
