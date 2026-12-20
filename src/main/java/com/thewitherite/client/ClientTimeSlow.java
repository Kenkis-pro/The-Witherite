package com.thewitherite.client;

import com.thewitherite.WitheriteMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-side visual state for the Burewitherite chrono slow field. */
@Mod.EventBusSubscriber(modid = WitheriteMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientTimeSlow {
    private static int ticks;
    private static int maxTicks;
    private static int radius;

    private ClientTimeSlow() {
    }

    public static void activate(int durationTicks, int fieldRadius) {
        maxTicks = Math.max(1, durationTicks);
        ticks = maxTicks;
        radius = fieldRadius;
    }

    public static boolean active() {
        return ticks > 0;
    }

    public static float progress() {
        return maxTicks <= 0 ? 0.0F : Math.min(1.0F, ticks / (float) maxTicks);
    }

    public static int radius() {
        return radius;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (ticks > 0) {
            ticks--;
        }
    }

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || ticks <= 0) {
            return;
        }
        float pulse = 0.5F + 0.5F * (float) Math.sin((ticks + partialTick) * 0.25F);
        int alpha = (int) (18.0F + 22.0F * pulse + 26.0F * progress());
        int color = (Math.min(alpha, 70) << 24) | 0x7A3CD8;
        int edge = (Math.min(alpha + 20, 90) << 24) | 0x9A6CFF;
        // Soft violet vignette bands.
        graphics.fillGradient(0, 0, width, Math.max(24, height / 8), edge, 0x00000000);
        graphics.fillGradient(0, height - Math.max(24, height / 8), width, height, 0x00000000, edge);
        graphics.fillGradient(0, 0, Math.max(24, width / 10), height, edge, 0x00000000);
        graphics.fillGradient(width - Math.max(24, width / 10), 0, width, height, 0x00000000, edge);
        graphics.fill(0, 0, width, height, color & 0x00FFFFFF | ((Math.min(alpha, 55)) << 24));
    }
}
