package com.thewitherite.storm;

import com.thewitherite.registry.ModBlocks;
import com.thewitherite.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.common.block.SuperBeaconBlock;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

import java.util.List;

/**
 * The witherite resurrection ritual.
 *
 * <p>The player builds a beacon altar: a 3x3 base of netherite blocks, a Wither
 * super-beacon on top of it and four platforms of witherite that each carry a
 * support beacon. Three witherite ingots, three stormite and three wither
 * skeleton skulls are then inserted into the super-beacon (the support beacons
 * may be inactive). The next block placed near the altar consumes everything
 * and brings the enhanced storm back.</p>
 */
public final class WitheriteRitual {
    private static final int PLATFORM_RADIUS = 2;
    private static final int PLATFORM_DISTANCE = 5;
    private static final int SEARCH_RADIUS = 14;

    public WitheriteRitual() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        BlockPos beaconPos = findAltar(level, event.getPos());
        if (beaconPos != null && tryRitual(level, beaconPos)) {
            event.setCanceled(true);
        }
    }

    private static BlockPos findAltar(ServerLevel level, BlockPos changed) {
        for (BlockPos pos : BlockPos.betweenClosed(
                changed.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                changed.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            if (!isSuperBeacon(level, pos)) {
                continue;
            }
            BlockPos base = pos.below();
            if (isNetheriteBase(level, base) && countPlatforms(level, base) >= 4) {
                return pos.immutable();
            }
        }
        return null;
    }

    private static boolean isNetheriteBase(ServerLevel level, BlockPos center) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (!level.getBlockState(center.offset(x, 0, z)).is(Blocks.NETHERITE_BLOCK)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int countPlatforms(ServerLevel level, BlockPos base) {
        int found = 0;
        for (Direction side : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            if (hasPlatform(level, base.relative(side, PLATFORM_DISTANCE))) {
                found++;
            }
        }
        return found;
    }

    private static boolean hasPlatform(ServerLevel level, BlockPos center) {
        for (int x = -PLATFORM_RADIUS; x <= PLATFORM_RADIUS; x++) {
            for (int z = -PLATFORM_RADIUS; z <= PLATFORM_RADIUS; z++) {
                BlockState state = level.getBlockState(center.offset(x, 0, z));
                if (!state.is(ModBlocks.WITHERITE_BLOCK.get()) && !isBeacon(state)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isBeacon(BlockState state) {
        return state.is(Blocks.BEACON) || state.getBlock() instanceof SuperBeaconBlock;
    }

    private static boolean isSuperBeacon(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof SuperBeaconBlock;
    }

    private static boolean tryRitual(ServerLevel level, BlockPos beaconPos) {
        if (!(level.getBlockEntity(beaconPos) instanceof Container container)) {
            return false;
        }
        int witherite = 0;
        int stormite = 0;
        int skulls = 0;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.WITHERITE.get())) {
                witherite += stack.getCount();
            } else if (stack.is(ModItems.STORMITE.get())) {
                stormite += stack.getCount();
            } else if (stack.is(Items.WITHER_SKELETON_SKULL)) {
                skulls += stack.getCount();
            }
        }
        if (witherite < 3 || stormite < 3 || skulls < 3) {
            return false;
        }
        container.clearContent();
        level.playSound(null, beaconPos, WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(),
                SoundSource.BLOCKS, 6.0F, 0.6F);

        WitherStormEntity storm = WitherStormModEntityTypes.WITHER_STORM.get().create(level);
        if (storm == null) {
            return false;
        }
        Vec3 spawn = Vec3.atCenterOf(beaconPos.above(6));
        storm.moveTo(spawn.x, spawn.y, spawn.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        storm.makeInvulnerable();
        level.addFreshEntity(storm);
        EnhancedStorms.markEnhanced(storm);

        AABB box = storm.getBoundingBox().inflate(48.0D);
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, box);
        for (ServerPlayer player : players) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, storm);
            player.displayClientMessage(Component.translatable("message.witherite.ritual_complete")
                    .withStyle(ChatFormatting.DARK_PURPLE), false);
        }
        level.explode(null, spawn.x, spawn.y, spawn.z, 3.0F, Level.ExplosionInteraction.NONE);
        return true;
    }
}
