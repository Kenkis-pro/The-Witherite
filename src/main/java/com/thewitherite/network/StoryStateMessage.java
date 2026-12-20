package com.thewitherite.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server-to-client story state: story, skin, world mode, lore and Study Mode progress. */
public record StoryStateMessage(boolean active, int stage, int cutscene, int skin,
                                int worldMode, int loreMask, int studyProgress, boolean studyComplete) {
    public static void encode(StoryStateMessage message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.active);
        buffer.writeVarInt(message.stage);
        buffer.writeVarInt(message.cutscene);
        buffer.writeVarInt(message.skin);
        buffer.writeVarInt(message.worldMode);
        buffer.writeVarInt(message.loreMask);
        buffer.writeVarInt(message.studyProgress);
        buffer.writeBoolean(message.studyComplete);
    }

    public static StoryStateMessage decode(FriendlyByteBuf buffer) {
        return new StoryStateMessage(buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt(),
                buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                buffer.readBoolean());
    }

    public static void handle(StoryStateMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> com.thewitherite.client.ClientStory.set(
                message.active, message.stage, message.cutscene, message.skin,
                message.worldMode, message.loreMask, message.studyProgress, message.studyComplete));
        context.get().setPacketHandled(true);
    }
}
