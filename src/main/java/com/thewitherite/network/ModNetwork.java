package com.thewitherite.network;

import com.thewitherite.WitheriteMod;
import com.thewitherite.world.ChristmasMode;
import com.thewitherite.world.WitheriteDifficulty;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            WitheriteMod.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(StormPositionsMessage.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StormPositionsMessage::encode)
                .decoder(StormPositionsMessage::decode)
                .consumerMainThread(StormPositionsMessage::handle)
                .add();
        CHANNEL.messageBuilder(DifficultyMessage.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(DifficultyMessage::encode)
                .decoder(DifficultyMessage::decode)
                .consumerMainThread(DifficultyMessage::handle)
                .add();
        CHANNEL.messageBuilder(StoryStateMessage.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StoryStateMessage::encode)
                .decoder(StoryStateMessage::decode)
                .consumerMainThread(StoryStateMessage::handle)
                .add();
        CHANNEL.messageBuilder(ChristmasMessage.class, 3, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ChristmasMessage::encode)
                .decoder(ChristmasMessage::decode)
                .consumerMainThread(ChristmasMessage::handle)
                .add();
        CHANNEL.messageBuilder(StoryActionMessage.class, 4, NetworkDirection.PLAY_TO_SERVER)
                .encoder(StoryActionMessage::encode)
                .decoder(StoryActionMessage::decode)
                .consumerMainThread(StoryActionMessage::handle)
                .add();
        CHANNEL.messageBuilder(SubtitleMessage.class, 5, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SubtitleMessage::encode)
                .decoder(SubtitleMessage::decode)
                .consumerMainThread(SubtitleMessage::handle)
                .add();
        CHANNEL.messageBuilder(TimeSlowMessage.class, 6, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TimeSlowMessage::encode)
                .decoder(TimeSlowMessage::decode)
                .consumerMainThread(TimeSlowMessage::handle)
                .add();
    }

    /** Sends the current storm positions to every player in the dimension. */
    public static void sendStormPositions(ServerLevel level, List<Vec3> positions) {
        StormPositionsMessage message = new StormPositionsMessage(level.dimension(), positions);
        for (ServerPlayer player : level.players()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    /** Sends the current difficulty to a single player. */
    public static void sendDifficulty(ServerPlayer player, WitheriteDifficulty difficulty) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new DifficultyMessage(difficulty));
    }

    /** Sends the current difficulty to every player on the server. */
    public static void broadcastDifficulty(MinecraftServer server, WitheriteDifficulty difficulty) {
        DifficultyMessage message = new DifficultyMessage(difficulty);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    // ------------------------------------------------------------------
    // Story and Christmas sync
    // ------------------------------------------------------------------

    public static StoryStateMessage storyMessage(MinecraftServer server) {
        WitheriteWorldData data = WitheriteWorldData.story(server);
        return new StoryStateMessage(data.isStoryActive(), data.getStoryStage(), data.getStoryCutscene(),
                data.getStorySkin(), data.getWorldMode().ordinal(), data.getLoreMask(),
                data.getStudyProgress(), data.isStudyComplete());
    }

    public static ChristmasMessage christmasMessage(MinecraftServer server) {
        ChristmasMode mode = WitheriteWorldData.christmasMode(server);
        return new ChristmasMessage(mode.id(), mode.isActive());
    }

    public static void sendStory(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), storyMessage(server));
        }
    }

    public static void broadcastStory(MinecraftServer server) {
        StoryStateMessage message = storyMessage(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    public static void sendChristmas(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), christmasMessage(server));
        }
    }

    public static void broadcastChristmas(MinecraftServer server) {
        ChristmasMessage message = christmasMessage(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    // ------------------------------------------------------------------
    // Subtitles and chrono visuals
    // ------------------------------------------------------------------

    public static void sendSubtitle(ServerPlayer player, String key, int durationTicks, int kind) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SubtitleMessage(key, durationTicks, kind));
    }

    public static void broadcastSubtitle(MinecraftServer server, String key, int durationTicks, int kind) {
        SubtitleMessage message = new SubtitleMessage(key, durationTicks, kind);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    public static void sendTimeSlow(ServerPlayer player, int durationTicks, int radius) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TimeSlowMessage(durationTicks, radius));
    }

    public static void broadcastTimeSlow(MinecraftServer server, int durationTicks, int radius) {
        TimeSlowMessage message = new TimeSlowMessage(durationTicks, radius);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    public static void syncAll(ServerPlayer player) {
        sendStory(player);
        sendChristmas(player);
        sendDifficulty(player, WitheriteWorldData.difficulty(player.level()));
    }
}
