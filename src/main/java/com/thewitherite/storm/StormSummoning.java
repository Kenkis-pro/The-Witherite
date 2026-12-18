package com.thewitherite.storm;

import com.thewitherite.registry.ModBlocks;
import com.thewitherite.registry.ModEntities;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.AdditionalHead;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;

/**
 * Handles the witherite variant of the Wither Storm summoning structure.
 *
 * <p>The regular CWSM checker only reacts to soul sand/soul soil being placed and
 * only recognises its own block tags. This listener runs at {@link EventPriority#HIGHEST},
 * so it sees the completed structure before CWSM does, checks the whole pattern,
 * requires at least one witherite block in the base ring, consumes the structure
 * and spawns an enhanced storm instead.</p>
 */
public final class StormSummoning {
    private static BlockPattern pattern;

    public StormSummoning() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockState placed = event.getPlacedBlock();
        if (!isPatternPart(placed)) {
            return;
        }
        BlockPatternMatch match = getPattern().find(level, event.getPos());
        if (match == null) {
            return;
        }

        BlockPos spawnPos = match.getBlock(1, 2, 0).getPos();
        if (level.getDifficulty() == Difficulty.PEACEFUL || spawnPos.getY() < level.getMinBuildHeight()) {
            return;
        }

        // A Reverse Command Block in the centre makes an enhanced storm AND marks
        // it as the Reverse Wither Storm. Its presence alone is enough - it does
        // not need witherite blocks in the ring.
        BlockPos centerPos = match.getBlock(1, 1, 0).getPos();
        BlockState centerState = level.getBlockState(centerPos);
        boolean reverse = centerState.is(ModBlocks.REVERSE_COMMAND_BLOCK.get());
        if (!reverse && !containsWitherite(level, match)) {
            return;
        }

        consumePattern(level, match);

        WitherStormEntity storm = ModEntities.WITHERITE_WITHER_STORM.get().create(level);
        if (storm == null) {
            return;
        }

        Vec3 spawn = new Vec3(spawnPos.getX() + 0.5D, spawnPos.getY() + 0.55D, spawnPos.getZ() + 0.5D);
        float rotation = match.getForwards().toYRot();
        storm.moveTo(spawn.x, spawn.y, spawn.z, rotation, 0.0F);
        storm.setYBodyRot(rotation);
        storm.setYHeadRot(rotation);
        for (AdditionalHead head : storm.getHeadManager().getOtherHeads()) {
            head.setHeadYRot(rotation);
        }

        storm.makeInvulnerable();
        level.playSound(null, spawnPos, WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(),
                SoundSource.BLOCKS, 4.0F, 1.0F);

        AABB advancementBox = storm.getBoundingBox().inflate(50.0D);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, advancementBox)) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, storm);
        }

        level.addFreshEntity(storm);
        EnhancedStorms.enhanceExisting(level, storm, reverse);
    }

    private static boolean isPatternPart(BlockState state) {
        if (state.is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL)
                || state.is(Blocks.WITHER_SKELETON_SKULL) || state.is(Blocks.WITHER_SKELETON_WALL_SKULL)
                || state.is(ModBlocks.WITHERITE_BLOCK.get())
                || state.is(ModBlocks.REVERSE_COMMAND_BLOCK.get())) {
            return true;
        }
        return state.is(WitherStormModBlockTags.WITHER_STORM_SUMMON_BASE_BLOCKS)
                || state.is(WitherStormModBlockTags.WITHER_STORM_SUMMON_COMMAND_BLOCKS);
    }

    private static boolean containsWitherite(ServerLevel level, BlockPatternMatch match) {
        // The pattern is "^" rows of skulls above "#$#" above "~#~". Only the
        // middle row is summon base material; the bottom row is "#~#", i.e. the
        // block under the command block has to be air.
        int[][] baseSlots = {{0, 1}, {2, 1}};
        for (int[] slot : baseSlots) {
            BlockPos pos = match.getBlock(slot[0], slot[1], 0).getPos();
            if (level.getBlockState(pos).is(ModBlocks.WITHERITE_BLOCK.get())) {
                return true;
            }
        }
        return false;
    }

    private static void consumePattern(ServerLevel level, BlockPatternMatch match) {
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                BlockPos pos = match.getBlock(x, y, 0).getPos();
                BlockState old = level.getBlockState(pos);
                if (old.isAir()) {
                    continue;
                }
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.levelEvent(2001, pos, Block.getId(old));
            }
        }
    }

    private static BlockPattern getPattern() {
        if (pattern == null) {
            pattern = BlockPatternBuilder.start()
                    .aisle("^^^", "#$#", "~#~")
                    .where('^', block -> block.getState().is(Blocks.WITHER_SKELETON_SKULL)
                            || block.getState().is(Blocks.WITHER_SKELETON_WALL_SKULL))
                    .where('#', block -> block.getState().is(WitherStormModBlockTags.WITHER_STORM_SUMMON_BASE_BLOCKS)
                            || block.getState().is(ModBlocks.WITHERITE_BLOCK.get()))
                    .where('$', block -> block.getState().is(WitherStormModBlockTags.WITHER_STORM_SUMMON_COMMAND_BLOCKS)
                            || block.getState().is(ModBlocks.REVERSE_COMMAND_BLOCK.get()))
                    .where('~', block -> block.getState().isAir())
                    .build();
        }
        return pattern;
    }
}
