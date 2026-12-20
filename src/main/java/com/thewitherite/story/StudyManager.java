package com.thewitherite.story;

import com.thewitherite.config.WitheriteConfig;
import com.thewitherite.network.ModNetwork;
import com.thewitherite.world.WitheriteWorldData;
import com.thewitherite.world.WorldMode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/**
 * Server-side controller for Study Mode: builds the 1947-2011 Aperture history
 * complex once, teleports the player to its start and advances the checkpoint
 * subtitles as the player walks through the eras to the wheat field.
 */
public final class StudyManager {
    public StudyManager() {
    }

    public static void ensureBuilt(MinecraftServer server, ServerPlayer player) {
        WitheriteWorldData data = WitheriteWorldData.get(server);
        if (!WitheriteConfig.enableStudyMode()) {
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.witherite.study.disabled")
                        .withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        ServerLevel overworld = server.overworld();
        if (!data.isStudyBuilt() || data.getStudyOrigin().equals(BlockPos.ZERO)) {
            if (!WitheriteConfig.studyBuildOnStart() && player == null) {
                return;
            }
            BlockPos playerPos = player != null && player.level().dimension().equals(Level.OVERWORLD)
                    ? player.blockPosition() : new BlockPos(0, 0, 0);
            int surfaceY = overworld.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    playerPos.getX(), playerPos.getZ());
            BlockPos origin = new BlockPos(playerPos.getX(), Math.max(overworld.getMinBuildHeight() + 20, surfaceY + 1),
                    playerPos.getZ());
            // Build the complex one block above the surface so it is never buried.
            ServerLevel level = overworld;
            int surface = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    origin.getX(), origin.getZ());
            BlockPos buildOrigin = new BlockPos(origin.getX(), Math.max(origin.getY(), surface + 1), origin.getZ());
            StudyBuilder.Layout layout = StudyBuilder.build(level, buildOrigin);
            data.setStudyOrigin(buildOrigin);
            data.setStudyGlados(layout.glados());
            data.setStudyWheat(layout.wheat());
            data.setStudyProgress(0);
            data.setStudyComplete(false);
            data.setStudyBuilt(true);
            if (player != null) {
                StoryManager.unlockLore(server, data, player, LoreEntry.OLD_APERTURE);
            }
            ModNetwork.broadcastStory(server);
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.witherite.study.built")
                        .withStyle(ChatFormatting.GOLD), false);
            }
        }
        WitheriteWorldData study = WitheriteWorldData.get(server);
        study.setWorldMode(WorldMode.STUDY);
        if (player != null) {
            teleportToStart(server, player, study);
            ModNetwork.sendStory(player);
        }
    }

    public static void teleportToStart(MinecraftServer server, ServerPlayer player, WitheriteWorldData data) {
        if (!data.isStudyBuilt()) {
            return;
        }
        ServerLevel overworld = server.overworld();
        BlockPos start = StudyBuilder.startPos(data.getStudyOrigin());
        double x = start.getX() + 0.5D;
        double y = start.getY();
        double z = start.getZ() + 0.5D;
        player.teleportTo(overworld, x, y, z, -90.0F, 0.0F);
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        player.fallDistance = 0.0F;
        player.setRespawnPosition(Level.OVERWORLD, start, -90.0F, true, false);
        overworld.playSound(null, start, SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 0.8F, 0.85F);
        overworld.sendParticles(ParticleTypes.END_ROD, x, y + 1.0D, z, 40, 1.0D, 1.0D, 1.0D, 0.04D);
        ModNetwork.sendSubtitle(player, "subtitle.witherite.study.intro", 140, 1);
    }

    public static void onPlayerJoin(MinecraftServer server, ServerPlayer player) {
        WitheriteWorldData data = WitheriteWorldData.get(server);
        if (data.getWorldMode() != WorldMode.STUDY || !WitheriteConfig.enableStudyMode()) {
            return;
        }
        if (!data.isStudyBuilt()) {
            ensureBuilt(server, player);
        } else if (data.getStudyProgress() == 0) {
            teleportToStart(server, player, data);
        } else if (data.isStudyComplete()) {
            player.displayClientMessage(Component.translatable("message.witherite.study.already_complete")
                    .withStyle(ChatFormatting.GOLD), false);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getServer() != null) {
            WitheriteWorldData data = WitheriteWorldData.get(player.getServer());
            if (data.getWorldMode() == WorldMode.STUDY && !data.isStudyBuilt()
                    && WitheriteConfig.studyBuildOnStart()) {
                ensureBuilt(player.getServer(), player);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        WitheriteWorldData data = WitheriteWorldData.get(server);
        if (data.getWorldMode() != WorldMode.STUDY || !data.isStudyBuilt() || data.isStudyComplete()) {
            return;
        }
        long time = server.overworld().getGameTime();
        if (time % Math.max(4, WitheriteConfig.studySubtitleInterval()) != 0L) {
            return;
        }
        if (!player.level().dimension().equals(Level.OVERWORLD)) {
            return;
        }
        int progress = data.getStudyProgress();
        List<BlockPos> checkpoints = StudyBuilder.checkpoints(data.getStudyOrigin());
        if (progress >= checkpoints.size()) {
            complete(server, data, player);
            return;
        }
        BlockPos target = checkpoints.get(progress);
        if (player.distanceToSqr(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D) <= 49.0D) {
            ModNetwork.broadcastSubtitle(server, "subtitle.witherite.study." + progress, 170, 1);
            server.overworld().playSound(null, target, SoundEvents.UI_TOAST_IN, SoundSource.MASTER, 0.7F, 1.1F);
            server.overworld().sendParticles(ParticleTypes.NOTE, target.getX() + 0.5D, target.getY() + 1.5D,
                    target.getZ() + 0.5D, 12, 0.5D, 0.4D, 0.5D, 0.1D);
            int next = progress + 1;
            data.setStudyProgress(next);
            if (progress == 4) {
                StoryManager.unlockLore(server, data, player, LoreEntry.CAVE_JOHNSON);
            } else if (progress == 8) {
                StoryManager.unlockLore(server, data, player, LoreEntry.ENRICHMENT_CENTER);
            } else if (progress == 9) {
                StoryManager.unlockLore(server, data, player, LoreEntry.CAROLINE);
                StoryManager.unlockLore(server, data, player, LoreEntry.GLADOS);
            } else if (progress == 11) {
                StoryManager.unlockLore(server, data, player, LoreEntry.PORTAL_PHYSICS);
            }
            ModNetwork.broadcastStory(server);
            if (next >= checkpoints.size()) {
                complete(server, data, player);
            }
        }
    }

    private static void complete(MinecraftServer server, WitheriteWorldData data, ServerPlayer player) {
        if (data.isStudyComplete()) {
            return;
        }
        data.setStudyComplete(true);
        data.setStudyProgress(StudyBuilder.ZONE_COUNT);
        ModNetwork.broadcastSubtitle(server, "subtitle.witherite.study.13", 200, 1);
        server.getPlayerList().broadcastSystemMessage(Component.translatable("message.witherite.study.complete")
                .withStyle(ChatFormatting.GOLD), false);
        StoryManager.unlockLore(server, data, player, LoreEntry.WHEAT_FIELD);
        ModNetwork.broadcastStory(server);
    }
}
