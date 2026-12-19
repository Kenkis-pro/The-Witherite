package com.thewitherite.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client-to-server story action: "start" or "cutscene_done" (with cutscene id). */
public record StoryActionMessage(String action, int value) {
    public static void encode(StoryActionMessage message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.action, 32);
        buffer.writeVarInt(message.value);
    }

    public static StoryActionMessage decode(FriendlyByteBuf buffer) {
        return new StoryActionMessage(buffer.readUtf(32), buffer.readVarInt());
    }

    public static void handle(StoryActionMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            net.minecraft.server.level.ServerPlayer player = context.get().getSender();
            if (player != null) {
                com.thewitherite.story.StoryManager.handleAction(player, message.action, message.value);
            }
        });
        context.get().setPacketHandled(true);
    }
}
