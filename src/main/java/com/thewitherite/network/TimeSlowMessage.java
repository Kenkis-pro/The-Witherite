package com.thewitherite.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server-to-client notice that a Burewitherite chrono field is active. */
public record TimeSlowMessage(int durationTicks, int radius) {
    public static void encode(TimeSlowMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.durationTicks);
        buffer.writeVarInt(message.radius);
    }

    public static TimeSlowMessage decode(FriendlyByteBuf buffer) {
        return new TimeSlowMessage(buffer.readVarInt(), buffer.readVarInt());
    }

    public static void handle(TimeSlowMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> com.thewitherite.client.ClientTimeSlow.activate(
                message.durationTicks, message.radius));
        context.get().setPacketHandled(true);
    }
}
