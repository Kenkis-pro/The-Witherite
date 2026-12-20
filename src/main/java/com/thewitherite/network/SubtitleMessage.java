package com.thewitherite.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server-to-client subtitle line (radio dialogue, Study Mode trigger or a
 * system announcement). {@code kind}: 0 = radio, 1 = study, 2 = system.
 */
public record SubtitleMessage(String key, int durationTicks, int kind) {
    public static void encode(SubtitleMessage message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.key, 160);
        buffer.writeVarInt(message.durationTicks);
        buffer.writeVarInt(message.kind);
    }

    public static SubtitleMessage decode(FriendlyByteBuf buffer) {
        return new SubtitleMessage(buffer.readUtf(160), buffer.readVarInt(), buffer.readVarInt());
    }

    public static void handle(SubtitleMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> com.thewitherite.client.ClientSubtitles.show(
                message.key, message.durationTicks, message.kind));
        context.get().setPacketHandled(true);
    }
}
