package com.thewitherite.block;

import com.thewitherite.world.WitheriteDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

/**
 * A turquoise portal that teleports the player into the Witherite Dimension.
 *
 * <p>The frame is built out of any witherite-family block (witherite block or
 * stormite block) instead of obsidian, and is lit with flint and steel. The
 * frame search lives in {@code WitheritePortalIgnite}.</p>
 */
public class WitheritePortalBlock extends Block {
    /** Dimension that this portal leads to. */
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
        ServerLevel target = server.getServer().getLevel(TARGET);
        if (target == null) {
            return;
        }
        player.getCooldowns().addCooldown(Items.FLINT_AND_STEEL, 100);
        int x = (int) Math.floor(player.getX());
        int z = (int) Math.floor(player.getZ());
        WitheriteDimension.ensureLanding(target, new BlockPos(x, WitheriteDimension.SURFACE_Y, z));
        player.teleportTo(target, x + 0.5D, WitheriteDimension.SURFACE_Y + 1.0D, z + 0.5D,
                player.getYRot(), player.getXRot());
    }
}
