package com.thewitherite.network;

import com.thewitherite.WitheriteMod;
import com.thewitherite.world.WitheriteDifficulty;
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
    private static final String PROTOCOL_VERSION = "1";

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
}
