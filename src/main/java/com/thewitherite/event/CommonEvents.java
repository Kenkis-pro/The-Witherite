package com.thewitherite.event;

import com.thewitherite.registry.ModBlocks;
import com.thewitherite.world.WitheriteDimension;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class CommonEvents {
    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        BlockState state = event.getState();
        if (state.is(ModBlocks.STORMITE_BLOCK.get())
                && !StormTracker.isStormNear(event.getLevel(), event.getPos())
                && !event.getPlayer().isCreative()
                && !isWitheriteDimension(event.getLevel())) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(Component.translatable("message.witherite.stormite_inactive"), true);
        }
    }

    /** Fire cannot be placed or spread in the Witherite Dimension. */
    @SubscribeEvent
    public void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!isWitheriteDimension(event.getLevel())) {
            return;
        }
        if (event.getPlacedBlock().getBlock() instanceof BaseFireBlock) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        event.getAffectedBlocks().removeIf(pos -> {
            BlockState state = event.getLevel().getBlockState(pos);
            return state.is(ModBlocks.RUBBLE_DOOR.get())
                    || (state.is(ModBlocks.STORMITE_BLOCK.get())
                        && !StormTracker.isStormNear(event.getLevel(), pos)
                        && !isWitheriteDimension(event.getLevel()));
        });
    }

    private static boolean isWitheriteDimension(net.minecraft.world.level.LevelAccessor level) {
        return level instanceof net.minecraft.world.level.Level real
                && real.dimension().equals(WitheriteDimension.KEY);
    }
}
