package com.thewitherite.event;

import com.thewitherite.storm.EnhancedStorms;
import com.thewitherite.world.WitheriteDifficulty;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.List;

/**
 * Hard / Impossible mode: the world itself turns against the player while an
 * enhanced Wither Storm is alive.
 *
 * <ul>
 *     <li>the sky never darkens into night,</li>
 *     <li>the ground around players turns into withered phlegm,</li>
 *     <li>wither skeletons crawl out of the ground about once every two minutes,</li>
 *     <li>the storm keeps growing extra bodies across a wider area,</li>
 *     <li>villages empty out: villagers are armed and fight each other,</li>
 *     <li>natural mob spawning is suppressed,</li>
 *     <li>the storm drags a sickened horde along with it (200-600 on Impossible).</li>
 * </ul>
 */
public final class HardMode {
    private static final int SKELETON_INTERVAL = 20 * 120;
    private static final int PHLEGM_INTERVAL = 20 * 10;
    private static final int PHLEGM_RADIUS = 6;
    private static final int HORDE_MAX_DISTANCE = 96;

    public HardMode() {
    }

    public static void tick(ServerLevel level) {
        WitheriteDifficulty difficulty = WitheriteWorldData.difficulty(level);
        if (!difficulty.atLeast(WitheriteDifficulty.HARD)) {
            return;
        }
        if (!EnhancedStorms.anyEnhancedStorm(level)) {
            return;
        }
        long time = level.getGameTime();
        long hardStart = WitheriteWorldData.hardStartTime(level);
        if (hardStart <= 0L) {
            WitheriteWorldData.setHardStartTime(level, time);
            hardStart = time;
        }
        if (time % 100L == 0L) {
            // Lock the world to a bright day.
            if (level.dimensionType().natural() && level.isDay() && level.getSkyDarken() == 0) {
                level.setDayTime(1000L);
            }
        }
        if (time % PHLEGM_INTERVAL == 0L) {
            spreadPhlegm(level);
        }
        if (time % SKELETON_INTERVAL == 0L) {
            spawnWitherSkeletons(level);
        }
        if (time % 40L == 0L) {
            keepHorde(level, difficulty);
        }
        if (time % 200L == 0L) {
            armVillagers(level);
        }
    }

    /** True when natural spawning has to be blocked because of the difficulty. */
    public static boolean blocksNaturalSpawn(ServerLevel level) {
        return WitheriteWorldData.difficulty(level).atLeast(WitheriteDifficulty.HARD)
                && EnhancedStorms.anyEnhancedStorm(level);
    }

    // ------------------------------------------------------------------
    // World corruption
    // ------------------------------------------------------------------

    private static void spreadPhlegm(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            BlockPos center = player.blockPosition();
            for (int i = 0; i < 12; i++) {
                int dx = level.random.nextInt(PHLEGM_RADIUS * 2 + 1) - PHLEGM_RADIUS;
                int dz = level.random.nextInt(PHLEGM_RADIUS * 2 + 1) - PHLEGM_RADIUS;
                BlockPos surface = surfaceAt(level, center.offset(dx, 0, dz));
                if (surface == null) {
                    continue;
                }
                BlockState state = level.getBlockState(surface);
                if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.PODZOL)
                        || state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.STONE)
                        || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)) {
                    level.setBlockAndUpdate(surface, Blocks.SOUL_SOIL.defaultBlockState());
                }
            }
        }
    }

    private static BlockPos surfaceAt(ServerLevel level, BlockPos column) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(column.getX(), level.getMaxBuildHeight() - 1, column.getZ());
        while (level.isEmptyBlock(pos) && pos.getY() > level.getMinBuildHeight()) {
            pos.move(0, -1, 0);
        }
        if (pos.getY() <= level.getMinBuildHeight()) {
            return null;
        }
        return pos.immutable();
    }

    // ------------------------------------------------------------------
    // Mobs
    // ------------------------------------------------------------------

    private static void spawnWitherSkeletons(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            BlockPos base = player.blockPosition();
            int spawned = 0;
            for (int attempt = 0; attempt < 8 && spawned < 2; attempt++) {
                int dx = level.random.nextInt(33) - 16;
                int dz = level.random.nextInt(33) - 16;
                if (Math.abs(dx) < 6 && Math.abs(dz) < 6) {
                    continue;
                }
                BlockPos surface = surfaceAt(level, base.offset(dx, 0, dz));
                if (surface == null) {
                    continue;
                }
                BlockPos spawnPos = surface.above();
                if (!level.isEmptyBlock(spawnPos) || !level.isEmptyBlock(spawnPos.above())) {
                    continue;
                }
                WitherSkeleton skeleton = EntityType.WITHER_SKELETON.create(level);
                if (skeleton == null) {
                    continue;
                }
                skeleton.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                        level.random.nextFloat() * 360.0F, 0.0F);
                skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null, null);
                level.addFreshEntity(skeleton);
                spawned++;
            }
        }
    }

    private static void armVillagers(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            AABB area = player.getBoundingBox().inflate(64.0D);
            List<Villager> villagers = level.getEntitiesOfClass(Villager.class, area);
            for (Villager villager : villagers) {
                if (villager.getMainHandItem().isEmpty()) {
                    villager.setItemSlot(EquipmentSlot.MAINHAND,
                            new ItemStack(level.random.nextBoolean() ? Items.IRON_SWORD : Items.IRON_AXE));
                    villager.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
                }
                if (villager.getVillagerData().getProfession() == VillagerProfession.NONE
                        || villager.getVillagerData().getProfession() == VillagerProfession.NITWIT) {
                    villager.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 30, 0, false, false, false));
                }
            }
            if (!villagers.isEmpty() && level.random.nextInt(4) == 0) {
                // Hungry villagers turn on each other over the last of the food.
                Villager attacker = villagers.get(level.random.nextInt(villagers.size()));
                if (attacker.getTarget() == null) {
                    for (Villager other : villagers) {
                        if (other != attacker && attacker.distanceToSqr(other) < 36.0D) {
                            attacker.setTarget(other);
                            break;
                        }
                    }
                }
            }
        }
    }

    /**
     * Keeps the sickened horde attached to the storm. The horde is capped by the
     * difficulty: 200-600 infected mobs on Impossible, a smaller swarm on Hard.
     */
    private static void keepHorde(ServerLevel level, WitheriteDifficulty difficulty) {
        int target = difficulty == WitheriteDifficulty.IMPOSSIBLE ? 200 : 60;
        net.minecraft.world.phys.Vec3 stormPos = EnhancedStorms.nearestStormPosition(level);
        if (stormPos == null) {
            return;
        }
        AABB area = AABB.ofSize(stormPos, HORDE_MAX_DISTANCE * 2.0D, 96.0D, HORDE_MAX_DISTANCE * 2.0D);
        List<Mob> horde = level.getEntitiesOfClass(Mob.class, area,
                mob -> com.thewitherite.storm.SickenedMobs.isSickened(mob.getType()));
        if (horde.size() >= target) {
            return;
        }
        int toSpawn = Math.min(4, target - horde.size());
        for (int i = 0; i < toSpawn; i++) {
            EntityType<? extends Mob> type = level.random.nextBoolean()
                    ? com.thewitherite.storm.SickenedMobs.zombie()
                    : com.thewitherite.storm.SickenedMobs.skeleton();
            if (type == null) {
                return;
            }
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = 24.0D + level.random.nextDouble() * 24.0D;
            double x = stormPos.x + Math.cos(angle) * radius;
            double z = stormPos.z + Math.sin(angle) * radius;
            double y = stormPos.y - 20.0D;
            Mob mob = type.create(level);
            if (mob == null) {
                continue;
            }
            mob.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(x, y, z)),
                    MobSpawnType.EVENT, null, null);
            level.addFreshEntity(mob);
        }
    }

    // ------------------------------------------------------------------
    // Spawn blocking
    // ------------------------------------------------------------------

    /** Cancel vanilla spawns while a hard-mode storm is up. */
    @SubscribeEvent
    public static void onCheckSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (event.getSpawnType() == MobSpawnType.NATURAL
                && blocksNaturalSpawn(level)
                && !(event.getEntity() instanceof WitherSkeleton)) {
            event.setSpawnCancelled(true);
        }
    }
}
