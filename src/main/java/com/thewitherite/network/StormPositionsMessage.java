package com.thewitherite.network;

import com.thewitherite.WitheriteMod;
import com.thewitherite.event.StormTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Server-to-client snapshot of all Wither Storm positions in one dimension.
 *
 * <p>CWSM entities are only tracked within 512 blocks, but stormite must react
 * to storms up to 1000 blocks away. The server therefore sends the positions
 * directly, independent of entity tracking.</p>
 */
public record StormPositionsMessage(ResourceKey<Level> dimension, List<Vec3> positions) {
    public static void encode(StormPositionsMessage message, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(message.dimension.location());
        buffer.writeVarInt(message.positions.size());
        for (Vec3 pos : message.positions) {
            buffer.writeDouble(pos.x);
            buffer.writeDouble(pos.y);
            buffer.writeDouble(pos.z);
        }
    }

    public static StormPositionsMessage decode(FriendlyByteBuf buffer) {
        ResourceLocation dimension = buffer.readResourceLocation();
        int size = buffer.readVarInt();
        if (size < 0 || size > 4096) {
            throw new IllegalArgumentException("Invalid storm position count: " + size);
        }
        List<Vec3> positions = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            positions.add(new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
        }
        return new StormPositionsMessage(ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dimension),
                List.copyOf(positions));
    }

    public static void handle(StormPositionsMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> StormTracker.setClientPositions(message.dimension(), message.positions()));
        context.get().setPacketHandled(true);
    }
}
