package com.thewitherite.block;

import com.thewitherite.world.WitheriteDimension;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.PushReaction;

/**
 * A turquoise portal that connects the Overworld with the Witherite Dimension.
 *
 * <p>The frame is built out of any witherite-family block (witherite block or
 * stormite block) instead of obsidian, and is lit with flint and steel. The
 * frame search lives in {@code WitheritePortalIgnite}. Outside the dimension
 * the portal sends you to the Witherite wastes; a portal inside the dimension
 * brings you back to the Overworld (the Story Mode chamber when a story is
 * running, otherwise the surface above the same coordinates).</p>
 */
public class WitheritePortalBlock extends Block {
    /** Dimension that this portal leads to from the Overworld. */
    public static final ResourceKey<Level> TARGET = WitheriteDimension.KEY;

    public WitheritePortalBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.NETHER_PORTAL)
                .lightLevel(state -> 11)
                .pushReaction(PushReaction.BLOCK)
                .noLootTable());
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || entity.isPassenger() || entity.isVehicle()
                || entity.isSpectator()) {
            return;
        }
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        if (player.getCooldowns().isOnCooldown(Items.FLINT_AND_STEEL)) {
            return;
        }

        if (server.dimension().equals(WitheriteDimension.KEY)) {
            ServerLevel overworld = server.getServer().overworld();
            if (overworld == null) {
                return;
            }
            double x;
            double y;
            double z;
            WitheriteWorldData story = WitheriteWorldData.story(server.getServer());
            BlockPos aperture = story.getStoryAperture();
            if (story.isStoryActive() && !aperture.equals(BlockPos.ZERO)) {
                // Step out of the emergency gate inside the ruined Aperture chamber.
                x = aperture.getX() - 5 + 0.5D;
                y = aperture.getY();
                z = aperture.getZ() + 0.5D;
            } else {
                int bx = Mth.floor(player.getX());
                int bz = Mth.floor(player.getZ());
                BlockPos top = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        new BlockPos(bx, 0, bz));
                x = bx + 0.5D;
                y = top.getY();
                z = bz + 0.5D;
            }
            player.getCooldowns().addCooldown(Items.FLINT_AND_STEEL, 100);
            player.teleportTo(overworld, x, y, z, player.getYRot(), player.getXRot());
            return;
        }

        ServerLevel target = server.getServer().getLevel(TARGET);
        if (target == null) {
            return;
        }
        player.getCooldowns().addCooldown(Items.FLINT_AND_STEEL, 100);
        int x = Mth.floor(player.getX());
        int z = Mth.floor(player.getZ());
        WitheriteDimension.ensureLanding(target, new BlockPos(x, WitheriteDimension.SURFACE_Y, z));
        player.teleportTo(target, x + 0.5D, WitheriteDimension.SURFACE_Y + 1.0D, z + 0.5D,
                player.getYRot(), player.getXRot());
    }
}
