package com.thewitherite.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server-to-client story state: active flag, stage ordinal and active cutscene id. */
public record StoryStateMessage(boolean active, int stage, int cutscene) {
    public static void encode(StoryStateMessage message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.active);
        buffer.writeVarInt(message.stage);
        buffer.writeVarInt(message.cutscene);
    }

    public static StoryStateMessage decode(FriendlyByteBuf buffer) {
        return new StoryStateMessage(buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt());
    }

    public static void handle(StoryStateMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> com.thewitherite.client.ClientStory.set(
                message.active, message.stage, message.cutscene));
        context.get().setPacketHandled(true);
    }
}
