package com.thewitherite.event;

import com.thewitherite.item.SoulItem;
import com.thewitherite.network.ModNetwork;
import com.thewitherite.storm.EnhancedStorms;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class StormEvents {
    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        EnhancedStorms.onEntityJoin(event);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EnhancedStorms.onLivingHurt(event);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        EnhancedStorms.onLivingDeath(event);
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        SoulItem.onPickup(event);
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        Level level = event.level;
        if (event.phase == TickEvent.Phase.START) {
            return;
        }

        if (level instanceof ServerLevel serverLevel) {
            // Runs after the entity tick so the final orbit positions win over the
            // segment AI and are what gets sent to the clients.
            EnhancedStorms.tickExtraSegments(serverLevel);
        }

        StormTracker.tick(level);
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        EnhancedStorms.serverTick(serverLevel);
        if (serverLevel.getGameTime() % 2L == 0L) {
            SoulItem.tickDroppedSouls(serverLevel);
        }
        HardMode.tick(serverLevel);

        if (serverLevel.getGameTime() % 10L == 0L) {
            ModNetwork.sendStormPositions(serverLevel, StormTracker.positions(serverLevel));
        }

        if (serverLevel.getGameTime() % 100L == 0L) {
            // Small ambient hint that an enhanced storm is close by.
            if (StormTracker.isStormNearAnyPlayer(serverLevel)) {
                for (var player : serverLevel.players()) {
                    if (StormTracker.isStormNear(serverLevel, player.position())) {
                        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                                player.getX() + (serverLevel.random.nextDouble() - 0.5D) * 8.0D,
                                player.getY() + serverLevel.random.nextDouble() * 2.0D,
                                player.getZ() + (serverLevel.random.nextDouble() - 0.5D) * 8.0D,
                                1, 0.0D, 0.02D, 0.0D, 0.0D);
                    }
                }
            }
        }
    }
}
