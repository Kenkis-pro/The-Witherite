package com.thewitherite.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server-to-client Christmas mode sync: the mode id and whether it is active right now. */
public record ChristmasMessage(String mode, boolean active) {
    public static void encode(ChristmasMessage message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.mode, 16);
        buffer.writeBoolean(message.active);
    }

    public static ChristmasMessage decode(FriendlyByteBuf buffer) {
        return new ChristmasMessage(buffer.readUtf(16), buffer.readBoolean());
    }

    public static void handle(ChristmasMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            com.thewitherite.client.ClientHoliday.set(message.mode, message.active);
            com.thewitherite.world.WitheriteWorldData.syncChristmasClient(message.mode, message.active);
        });
        context.get().setPacketHandled(true);
    }
}
