package com.thewitherite.network;

import com.thewitherite.world.WitheriteDifficulty;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server-to-client sync of the /witherite difficulty setting. The client uses it
 * for tooltips and the ambient effects that are purely visual.
 */
public record DifficultyMessage(WitheriteDifficulty difficulty) {
    public static void encode(DifficultyMessage message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.difficulty.id(), 32);
    }

    public static DifficultyMessage decode(FriendlyByteBuf buffer) {
        return new DifficultyMessage(WitheriteDifficulty.byId(buffer.readUtf(32)));
    }

    public static void handle(DifficultyMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> com.thewitherite.client.ClientDifficulty.set(message.difficulty()));
        context.get().setPacketHandled(true);
    }
}
