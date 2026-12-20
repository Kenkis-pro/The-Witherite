package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only Christmas ambience: gentle snowfall around the player and
 * occasional distant bells while Christmas mode is active.
 */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HolidayAmbience {
    private static int ticks;
    private static int bellTimer = 240;

    private HolidayAmbience() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (!ClientHoliday.isActive()) {
            ticks = 0;
            bellTimer = 240;
            return;
        }
        ticks++;
        RandomSource random = minecraft.level.random;
        if ((ticks & 1) == 0 && com.thewitherite.config.WitheriteConfig.christmasSnow()) {
            for (int i = 0; i < 2; i++) {
                double x = minecraft.player.getX() + (random.nextDouble() - 0.5D) * 26.0D;
                double y = minecraft.player.getY() + 4.0D + random.nextDouble() * 9.0D;
                double z = minecraft.player.getZ() + (random.nextDouble() - 0.5D) * 26.0D;
                double vx = (random.nextDouble() - 0.5D) * 0.03D;
                double vy = -0.06D - random.nextDouble() * 0.06D;
                double vz = (random.nextDouble() - 0.5D) * 0.03D;
                minecraft.level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, vx, vy, vz);
            }
        }
        if (--bellTimer <= 0 && com.thewitherite.config.WitheriteConfig.christmasBells()) {
            bellTimer = 380 + random.nextInt(420);
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 14.0D + random.nextDouble() * 14.0D;
            double x = minecraft.player.getX() + Math.cos(angle) * distance;
            double z = minecraft.player.getZ() + Math.sin(angle) * distance;
            float pitch = 0.75F + random.nextFloat() * 0.4F;
            minecraft.level.playLocalSound(x, minecraft.player.getY() + 4.0D, z,
                    SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, 0.35F, pitch, false);
        }
    }
}
