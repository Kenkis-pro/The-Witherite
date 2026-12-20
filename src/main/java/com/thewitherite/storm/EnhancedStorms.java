package com.thewitherite.storm;

import com.thewitherite.entity.StormStarSymbiontEntity;
import com.thewitherite.item.SoulItem;
import com.thewitherite.mixin.WitherStormSegmentEntityAccessor;
import com.thewitherite.registry.ModBlocks;
import com.thewitherite.story.StoryManager;
import com.thewitherite.world.WitheriteDifficulty;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.WitherStormHead;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.UUID;

/**
 * Everything that makes a Wither Storm "witherite-enhanced".
 *
 * <p>Phases of the fight:</p>
 * <ol>
 *     <li>The storm starts with its normal three heads.</li>
 *     <li>It is three times as durable. For the first four phases it consumes
 *         thirty times as many entities per phase.</li>
 *     <li>Normal damage does nothing until three formidi-bombs have detonated
 *         inside it. The first two are absorbed, the third drops the shield and
 *         the storm splits apart.</li>
 *     <li>As soon as the storm enters phase 6 (after the split) the two orbiting
 *         extra bodies are spawned, giving five bodies with nine heads.</li>
 * </ol>
 *
 * <p>Damage and health are scaled on every tick, so the phase health modifier
 * that CWSM reinstalls on each phase change cannot "outgrow" our multiplier.</p>
 */
public final class EnhancedStorms {
    public static final String NBT_ENHANCED = "WitheriteEnhanced";
    public static final String NBT_REVERSE = "WitheriteReverse";
    public static final String NBT_BOMBS = "WitheriteBombs";
    public static final String NBT_OWNER = "WitheriteOwner";
    public static final String NBT_EXTRA_SEGMENT = "WitheriteExtraSegment";
    public static final String NBT_EXTRA_SPAWNED = "WitheriteExtraSpawned";
    public static final String NBT_ORBIT = "WitheriteOrbit";
    public static final String NBT_WEAKENED = "WitheriteWeakened";
    public static final String NBT_SOUL_ACTIVE = "WitheriteSoulActive";
    public static final String NBT_SOUL_OWNER = "WitheriteSoulOwner";
    public static final String NBT_SOUL_OWNER_NAME = "WitheriteSoulOwnerName";
    public static final String NBT_SOUL_PHASE = "WitheriteSoulPhase";
    public static final String NBT_SOUL_KILLS = "WitheriteSoulKills";
    public static final String NBT_SOUL_READY = "WitheriteSoulReadyTick";
    public static final String NBT_SOUL_TARGET = "WitheriteSoulTarget";
    public static final String NBT_STAR_BOSS = "WitheriteStarBoss";
    public static final String REVERSE_TAG = "witherite_reverse";
    public static final int SOUL_READY_DELAY = 40;
    public static final double REVERSE_COMMAND_RANGE = 100.0D;
    /**
     * Vanilla selectors accept only one positive {@code type=} argument, so both
     * storm types are grouped in {@code #witherite:reverse_storm_targets}
     * ({@code data/witherite/tags/entity_types/reverse_storm_targets.json}).
     */
    public static final String REVERSE_KILL_COMMAND =
            "kill @e[type=#witherite:reverse_storm_targets,tag=!witherite_reverse,"
                    + "limit=1,sort=nearest,distance=..100]";
    public static final Component STORM_NAME = Component.translatable("name.witherite.storm");
    public static final Component REVERSE_STORM_NAME = Component.translatable("name.witherite.reverse_storm");

    /** Number of formidi-bombs the enhanced storm can absorb before it can die. */
    public static final int REQUIRED_BOMBS = 3;

    /** Reverse storm is 7x stronger than a regular enhanced storm (×21 vs normal storm). */
    public static final int REVERSE_STORM_MULTIPLIER = 7;

    /** Phase at which the storm splits and grows its extra heads. */
    private static final int HEAD_GROWTH_PHASE = 6;

    /** The storm is directly damageable during these first phases, before the shield forms. */
    public static final int EARLY_DAMAGE_PHASE = 2;

    private static final UUID HEALTH_MODIFIER = UUID.fromString("6f0b4f7a-2f0d-4c98-9a0e-6d0a8a5f2c31");
    private static final UUID SPEED_MODIFIER = UUID.fromString("a2d7c4b1-9e3f-4f6a-8b1c-5d2e7f0a3b44");
    private static final UUID ATTACK_MODIFIER = UUID.fromString("c5e1a8d2-4b6f-4c3a-9d7e-1f8b2a6c4e55");
    private static final UUID SOUL_HEALTH_MODIFIER = UUID.fromString("d4a9b2c1-7e6f-4a5b-8c3d-9e0f1a2b3c4d");
    private static final UUID SOUL_ATTACK_MODIFIER = UUID.fromString("f1e2d3c4-b5a6-4978-8a9b-0c1d2e3f4a5b");

    /** Extra segments that orbit their parent storm. Keyed by dimension, then segment UUID -> owner UUID. */
    private static final Map<ResourceKey<Level>, Map<UUID, UUID>> EXTRA_SEGMENTS = new HashMap<>();

    /** Game time of the last registered explosion per enhanced storm, used to count one bomb once. */
    private static final Map<UUID, Long> LAST_BOMB_TICK = new HashMap<>();

    /** Storms whose extra body parts still have to be spawned on the next server tick. */
    private static final List<PendingExtras> PENDING = new ArrayList<>();

    private EnhancedStorms() {
    }

    private record PendingExtras(ResourceKey<Level> dimension, UUID storm, int age) {
    }

    public static boolean isEnhanced(Entity entity) {
        return entity.getPersistentData().getBoolean(NBT_ENHANCED);
    }

    /** Client-side check. Persistent data is not synced, but the custom name is. */
    public static boolean isEnhancedClient(WitherStormEntity storm) {
        if (!storm.hasCustomName()) {
            return false;
        }
        String name = storm.getCustomName().getString();
        return STORM_NAME.getString().equals(name)
                || REVERSE_STORM_NAME.getString().equals(name)
                || name.startsWith(REVERSE_STORM_NAME.getString());
    }

    public static int getBombs(WitherStormEntity storm) {
        WitherStormEntity root = rootOf(storm);
        if (root == null) {
            root = storm;
        }
        return root.getPersistentData().getInt(NBT_BOMBS);
    }

    /** Marks a storm as enhanced and applies its name and health. */
    public static void markEnhanced(WitherStormEntity storm) {
        markEnhanced(storm, false);
    }

    /** Marks a storm as enhanced. If {@code reverse}, it becomes a Reverse Storm (×7 power). */
    public static void markEnhanced(WitherStormEntity storm, boolean reverse) {
        CompoundTag data = storm.getPersistentData();
        boolean firstTime = !data.getBoolean(NBT_ENHANCED);
        data.putBoolean(NBT_ENHANCED, true);
        if (reverse) {
            data.putBoolean(NBT_REVERSE, true);
            storm.addTag(REVERSE_TAG);
            if (!data.contains(NBT_SOUL_ACTIVE)) {
                data.putBoolean(NBT_SOUL_ACTIVE, true);
            }
            if (!data.contains(NBT_SOUL_PHASE)) {
                data.putInt(NBT_SOUL_PHASE, 1);
            }
            if (!data.contains(NBT_SOUL_KILLS)) {
                data.putInt(NBT_SOUL_KILLS, 0);
            }
            bindNearestOwnerIfNeeded(storm);
        } else {
            storm.removeTag(REVERSE_TAG);
        }
        if (!data.contains(NBT_BOMBS)) {
            data.putInt(NBT_BOMBS, 0);
        }
        if (reverse) {
            updateReverseName(storm);
        } else {
            Component name = STORM_NAME;
            if (!storm.hasCustomName() || !name.getString().equals(storm.getCustomName().getString())) {
                storm.setCustomName(name);
            }
        }
        if (storm.isCustomNameVisible()) {
            storm.setCustomNameVisible(false);
        }
        applyScaling(storm, reverse);
        if (firstTime) {
            storm.setHealth(storm.getMaxHealth());
        }
        if (storm.areOtherHeadsDisabled()) {
            storm.setOtherHeadsDisabled(false);
        }
        if (reverse && storm.level() instanceof ServerLevel level) {
            StoryManager.onReverseStormReleased(level);
        }
    }

    /**
     * Called right after a witherite summoning structure spawned its storm.
     * The extra body parts only appear later, once the storm has split apart.
     */
    public static void enhanceExisting(ServerLevel level, WitherStormEntity storm, boolean reverse) {
        markEnhanced(storm, reverse);
    }

    // ------------------------------------------------------------------
    // Scaling
    // ------------------------------------------------------------------

    private static final UUID REVERSE_HEALTH_MODIFIER = UUID.fromString("e1f2a3b4-5c6d-7e8f-9a0b-1c2d3e4f5a6b");

    /**
     * Triple health and real attribute boosts. Health is recomputed on every
     * call because CWSM's phase transitions replace their own health modifier,
     * and the storm keeps healing back to the new maximum.
     * If {@code reverse}, the storm is an additional ×7 stronger (×21 total vs normal).
     */
    private static void applyScaling(WitherStormEntity storm, boolean reverse) {
        if (storm instanceof WitherStormSegmentEntity segment) {
            WitherStormEntity parent = parentOf(segment);
            if (parent != null && parent.getMaxHealth() > 0.0F && segment.getMaxHealth() < parent.getMaxHealth()) {
                AttributeInstance health = segment.getAttribute(Attributes.MAX_HEALTH);
                if (health != null && health.getModifier(HEALTH_MODIFIER) == null) {
                    health.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER,
                            "witherite_enhanced_health", 2.0D, AttributeModifier.Operation.MULTIPLY_BASE));
                }
                if (reverse && health != null && health.getModifier(REVERSE_HEALTH_MODIFIER) == null) {
                    health.addPermanentModifier(new AttributeModifier(REVERSE_HEALTH_MODIFIER,
                            "witherite_reverse_health", 6.0D, AttributeModifier.Operation.MULTIPLY_BASE));
                }
            }
            if (reverse) {
                applySoulPhaseScaling(segment, parent != null ? parent : segment);
            }
            return;
        }

        AttributeInstance health = storm.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getModifier(HEALTH_MODIFIER) == null) {
            health.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER,
                    "witherite_enhanced_health", 2.0D, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        if (reverse && health != null && health.getModifier(REVERSE_HEALTH_MODIFIER) == null) {
            health.addPermanentModifier(new AttributeModifier(REVERSE_HEALTH_MODIFIER,
                    "witherite_reverse_health", 6.0D, AttributeModifier.Operation.MULTIPLY_BASE));
        }

        // Slightly faster and far more dangerous than a regular storm.
        AttributeInstance flying = storm.getAttribute(Attributes.FLYING_SPEED);
        if (flying != null && flying.getModifier(SPEED_MODIFIER) == null) {
            flying.addPermanentModifier(new AttributeModifier(SPEED_MODIFIER,
                    "witherite_enhanced_speed", 0.5D, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        AttributeInstance attack = storm.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null && attack.getModifier(ATTACK_MODIFIER) == null) {
            attack.addPermanentModifier(new AttributeModifier(ATTACK_MODIFIER,
                    "witherite_enhanced_attack", 1.0D, AttributeModifier.Operation.MULTIPLY_BASE));
        }

        if (reverse) {
            applySoulPhaseScaling(storm, storm);
        }

        if (storm.getHealth() > storm.getMaxHealth()) {
            storm.setHealth(storm.getMaxHealth());
        } else if (storm.getHealth() < storm.getMaxHealth() && isEnhanced(storm)
                && storm.level().getGameTime() % 20L == 0L) {
            // Slowly heals back up after a phase transition raised the maximum.
            storm.setHealth(Math.min(storm.getMaxHealth(), storm.getHealth() + storm.getMaxHealth() * 0.01F));
        }
    }

    /** Soul phases make the Reverse Storm visibly and mechanically stronger. */
    private static void applySoulPhaseScaling(WitherStormEntity target, WitherStormEntity phaseSource) {
        int phase = getSoulPhase(phaseSource);
        double bonus = 0.5D * (phase - 1);
        AttributeInstance health = target.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.removeModifier(SOUL_HEALTH_MODIFIER);
            if (bonus > 0.0D) {
                health.addPermanentModifier(new AttributeModifier(SOUL_HEALTH_MODIFIER,
                        "witherite_soul_phase_health", bonus, AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }
        if (!(target instanceof WitherStormSegmentEntity)) {
            AttributeInstance attack = target.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.removeModifier(SOUL_ATTACK_MODIFIER);
                if (phase > 1) {
                    attack.addPermanentModifier(new AttributeModifier(SOUL_ATTACK_MODIFIER,
                            "witherite_soul_phase_attack", 0.25D * (phase - 1), AttributeModifier.Operation.MULTIPLY_BASE));
                }
            }
        }
    }

    public static int getSoulPhase(WitherStormEntity storm) {
        return Mth.clamp(storm.getPersistentData().getInt(NBT_SOUL_PHASE), 1, SoulItem.MAX_PHASE);
    }

    public static int getSoulKills(WitherStormEntity storm) {
        return Math.max(0, storm.getPersistentData().getInt(NBT_SOUL_KILLS));
    }

    public static boolean isSoulActive(WitherStormEntity storm) {
        return storm.getPersistentData().getBoolean(NBT_SOUL_ACTIVE);
    }

    private static void updateReverseName(WitherStormEntity storm) {
        storm.setCustomName(Component.translatable("name.witherite.reverse_storm.phase", getSoulPhase(storm)));
        if (storm.isCustomNameVisible()) {
            storm.setCustomNameVisible(false);
        }
    }

    /** If a Reverse Storm was summoned by a structure, bind it to the closest nearby player. */
    private static void bindNearestOwnerIfNeeded(WitherStormEntity storm) {
        CompoundTag data = storm.getPersistentData();
        if (data.hasUUID(NBT_SOUL_OWNER)) {
            return;
        }
        if (!(storm.level() instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer nearest = null;
        double best = 128.0D * 128.0D;
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            double distance = player.distanceToSqr(storm);
            if (distance < best) {
                best = distance;
                nearest = player;
            }
        }
        if (nearest != null) {
            data.putUUID(NBT_SOUL_OWNER, nearest.getUUID());
            data.putString(NBT_SOUL_OWNER_NAME, nearest.getGameProfile().getName());
        }
    }

    /** Called when a soul item places its Reverse Storm back into the world. */
    public static void initReverseSoulStorm(WitherStormEntity storm, UUID owner, String ownerName,
                                            int phase, int kills) {
        CompoundTag data = storm.getPersistentData();
        data.putBoolean(NBT_SOUL_ACTIVE, true);
        if (owner != null) {
            data.putUUID(NBT_SOUL_OWNER, owner);
            data.putString(NBT_SOUL_OWNER_NAME, ownerName == null ? "" : ownerName);
        }
        data.putInt(NBT_SOUL_PHASE, Mth.clamp(phase, 1, SoulItem.MAX_PHASE));
        data.putInt(NBT_SOUL_KILLS, Math.max(0, kills));
        data.remove(NBT_SOUL_READY);
        data.remove(NBT_SOUL_TARGET);
        markEnhanced(storm, true);
        updateReverseName(storm);
        applyScaling(storm, true);
    }

    /** True while the storm is still in its first four phases and evolves 30x slower. */
    public static boolean earlyPhases(WitherStormEntity storm) {
        return storm.getPhase() <= 4;
    }

    // ------------------------------------------------------------------
    // Summoning
    // ------------------------------------------------------------------

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof WitherStormEntity storm)) {
            return;
        }
        if (storm instanceof WitherStormSegmentEntity segment) {
            handleSegmentJoin(segment);
            return;
        }
        if (isEnhanced(storm)) {
            ensurePresentation(storm);
            if (isReverse(storm) && event.getLevel() instanceof ServerLevel level) {
                StoryManager.onReverseStormReleased(level);
            }
            return;
        }
        // Fallback for storms that were summoned through CWSM while witherite was
        // already part of the structure (for example a mixed soul sand pattern).
        if (hasWitheriteNear(storm)) {
            markEnhanced(storm);
        }
    }

    /**
     * The storm keeps only the main three heads at first. Once it has split apart
     * at phase 6 (by consumption or by the third formidi-bomb) its own two tails
     * are counted and any missing bodies are filled in by the witherite extras, so
     * the fight always ends with five bodies and nine heads.
     */
    private static void maybeGrowHeads(ServerLevel level, WitherStormEntity storm) {
        if (storm instanceof WitherStormSegmentEntity) {
            return;
        }
        if (storm.getPhase() < HEAD_GROWTH_PHASE) {
            return;
        }
        int wanted = missingExtras(level, storm);
        if (wanted > 0) {
            spawnExtras(level, storm, wanted);
        }
    }

    private static int seenExtras(ServerLevel level, WitherStormEntity storm) {
        int seen = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof WitherStormSegmentEntity segment
                    && segment.getPersistentData().getBoolean(NBT_EXTRA_SEGMENT)
                    && storm.getUUID().equals(segment.getPersistentData().getUUID(NBT_OWNER))) {
                seen++;
            }
        }
        return seen;
    }

    /** How many orbiting bodies the current difficulty still wants on top of the ones present. */
    private static int missingExtras(ServerLevel level, WitherStormEntity storm) {
        int present = Math.max(extrasAlive(level, storm), seenExtras(level, storm));
        return Math.max(0, extraBodyCount(level) - present);
    }

    private static int extrasAlive(ServerLevel level, WitherStormEntity storm) {
        Map<UUID, UUID> extras = EXTRA_SEGMENTS.get(level.dimension());
        if (extras == null) {
            return 0;
        }
        int alive = 0;
        for (Map.Entry<UUID, UUID> entry : extras.entrySet()) {
            if (storm.getUUID().equals(entry.getValue())
                    && level.getEntities().get(entry.getKey()) instanceof WitherStormSegmentEntity segment
                    && segment.isAlive()) {
                alive++;
            }
        }
        return alive;
    }

    private static void spawnExtras(ServerLevel level, WitherStormEntity storm, int count) {
        if (!storm.isAlive() || storm.isRemoved() || storm instanceof WitherStormSegmentEntity) {
            return;
        }
        int baseIndex = 0;
        Map<UUID, UUID> extras = EXTRA_SEGMENTS.get(level.dimension());
        if (extras != null) {
            for (UUID id : extras.values()) {
                if (storm.getUUID().equals(id)) {
                    baseIndex++;
                }
            }
        }
        int total = Math.max(1, baseIndex + count);
        for (int n = 0; n < count; n++) {
            int i = baseIndex + n;
            WitherStormSegmentEntity segment = new WitherStormSegmentEntity(
                    WitherStormModEntityTypes.WITHER_STORM_SEGMENT.get(), level);
            ((WitherStormSegmentEntityAccessor) segment).witherite$setParentField(storm);
            double angle = i * (Math.PI * 2.0D / total);
            double x = storm.getX() + Math.cos(angle) * 58.0D;
            double z = storm.getZ() + Math.sin(angle) * 58.0D;
            segment.moveTo(x, storm.getY() + 10.0D, z, storm.getYRot(), 0.0F);
            segment.setYBodyRot(storm.getYRot());
            segment.setYHeadRot(storm.getYHeadRot());
            segment.setPhase(storm.getPhase());
            segment.setMirrored(i % 2 == 1);
            segment.setOtherHeadsDisabled(false);

            CompoundTag segmentData = segment.getPersistentData();
            segmentData.putBoolean(NBT_ENHANCED, true);
            segmentData.putBoolean(NBT_EXTRA_SEGMENT, true);
            segmentData.putUUID(NBT_OWNER, storm.getUUID());
            segmentData.putInt(NBT_ORBIT, i);

            markEnhanced(segment);
            level.addFreshEntity(segment);
            registerExtra(segment, storm);
        }
    }

    private static void handleSegmentJoin(WitherStormSegmentEntity segment) {
        WitherStormEntity parent = parentOf(segment);
        boolean extra = segment.getPersistentData().getBoolean(NBT_EXTRA_SEGMENT);
        if (!extra && (parent == null || !isEnhanced(parent))) {
            return;
        }
        if (parent == null) {
            UUID owner = segment.getPersistentData().getUUID(NBT_OWNER);
            if (owner != null) {
                registerExtra(segment, owner);
            }
            return;
        }
        if (extra) {
            attachExtra(segment, parent);
        }
        markEnhanced(segment);
    }

    /**
     * Extras keep a live Java parent reference but no synced parent UUID. CWSM's
     * {@code SegmentsManager.findSegments()} only looks at the UUID, so it will
     * never mistake an extra for one of the two real split segments.
     */
    private static void attachExtra(WitherStormSegmentEntity segment, WitherStormEntity parent) {
        if (segment.getParentUUID() != null) {
            segment.setParent(null);
        }
        if (segment.getParent() != parent) {
            ((WitherStormSegmentEntityAccessor) segment).witherite$setParentField(parent);
        }
        if (segment.getPhase() != parent.getPhase()) {
            segment.setPhase(parent.getPhase());
        }
        registerExtra(segment, parent);
    }

    private static boolean hasWitheriteNear(WitherStormEntity storm) {
        BlockPos center = storm.blockPosition();
        BlockPos min = center.offset(-8, -8, -8);
        BlockPos max = center.offset(8, 8, 8);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = storm.level().getBlockState(pos);
            if (state.is(ModBlocks.WITHERITE_BLOCK.get())) {
                return true;
            }
        }
        return false;
    }

    private static void ensurePresentation(WitherStormEntity storm) {
        boolean reverse = isReverse(storm);
        if (reverse) {
            storm.addTag(REVERSE_TAG);
            updateReverseName(storm);
        } else {
            Component desired = STORM_NAME;
            if (!storm.hasCustomName() || !desired.getString().equals(storm.getCustomName().getString())) {
                storm.setCustomName(desired);
            }
        }
        if (storm.isCustomNameVisible()) {
            storm.setCustomNameVisible(false);
        }
        applyScaling(storm, reverse);
        if (storm.areOtherHeadsDisabled()) {
            storm.setOtherHeadsDisabled(false);
        }
    }

    public static boolean isReverse(WitherStormEntity storm) {
        return storm.getPersistentData().getBoolean(NBT_REVERSE);
    }

    // ------------------------------------------------------------------
    // Extra body parts and heads
    // ------------------------------------------------------------------

    /**
     * Total number of extra orbiting bodies the storm should carry on top of the
     * two bodies it gains when it splits apart. Nine heads come from five bodies:
     * the main storm plus its two split tails, all of which spawn with three heads.
     * Hard mode adds seven more bodies and Impossible adds fifteen.
     */
    public static int extraBodyCount(Level level) {
        WitheriteDifficulty difficulty = WitheriteWorldData.difficulty(level);
        if (difficulty == WitheriteDifficulty.IMPOSSIBLE) {
            return 15;
        }
        if (difficulty == WitheriteDifficulty.HARD) {
            return 7;
        }
        return 0;
    }

    private static void registerExtra(WitherStormSegmentEntity segment, WitherStormEntity owner) {
        registerExtra(segment, owner.getUUID());
    }

    private static void registerExtra(WitherStormSegmentEntity segment, UUID owner) {
        EXTRA_SEGMENTS
                .computeIfAbsent(segment.level().dimension(), key -> new HashMap<>())
                .put(segment.getUUID(), owner);
    }

    /**
     * Moves the two decorative extra segments around their parent. Called at the
     * start of every server level tick so that the movement packets sent later in
     * the tick already contain the new positions.
     */
    public static void tickExtraSegments(ServerLevel level) {
        Map<UUID, UUID> extras = EXTRA_SEGMENTS.get(level.dimension());
        if (extras == null || extras.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, UUID>> iterator = extras.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, UUID> entry = iterator.next();
            Entity entity = level.getEntities().get(entry.getKey());
            if (!(entity instanceof WitherStormSegmentEntity segment) || !segment.isAlive()) {
                iterator.remove();
                continue;
            }
            Entity ownerEntity = level.getEntities().get(entry.getValue());
            if (ownerEntity == null) {
                // The parent is in an unloaded chunk. Keep the segment where it is.
                continue;
            }
            if (!(ownerEntity instanceof WitherStormEntity owner) || owner.isRemoved() || !owner.isAlive()) {
                segment.discard();
                iterator.remove();
                continue;
            }
            if (segment.getParent() != owner) {
                ((WitherStormSegmentEntityAccessor) segment).witherite$setParentField(owner);
            }
            if (segment.getPhase() != owner.getPhase()) {
                segment.setPhase(owner.getPhase());
            }
            orbit(level, segment, owner);
        }
    }

    private static void orbit(ServerLevel level, WitherStormSegmentEntity segment, WitherStormEntity owner) {
        int index = segment.getPersistentData().getInt(NBT_ORBIT);
        double time = level.getGameTime() * 0.018D;
        double angle = time + index * (Math.PI * 2.0D / 16.0D);
        double radius = 58.0D + (index % 3) * 14.0D;
        double x = owner.getX() + Math.cos(angle) * radius;
        double z = owner.getZ() + Math.sin(angle) * radius;
        double y = owner.getY() + 10.0D + Math.sin(angle * 2.3D + index) * 5.0D;
        float yaw = (float) (Mth.atan2(owner.getZ() - z, owner.getX() - x) * (180.0D / Math.PI)) - 90.0F;

        segment.setPos(x, y, z);
        segment.setYRot(yaw);
        segment.setYBodyRot(yaw);
        segment.setYHeadRot(yaw);
        segment.setDeltaMovement(Vec3.ZERO);
        segment.fallDistance = 0.0F;
        if (segment.areOtherHeadsDisabled()) {
            segment.setOtherHeadsDisabled(false);
        }
    }

    // ------------------------------------------------------------------
    // Server tick
    // ------------------------------------------------------------------

    public static void serverTick(ServerLevel level) {
        processPending(level);

        boolean everySecond = level.getGameTime() % 20L == 0L;
        if (everySecond) {
            Map<UUID, UUID> extras = EXTRA_SEGMENTS.get(level.dimension());
            if (extras != null) {
                for (UUID id : new ArrayList<>(extras.keySet())) {
                    if (level.getEntities().get(id) == null) {
                        extras.remove(id);
                    }
                }
            }
        }
        if (!everySecond) {
            return;
        }
        List<WitherStormEntity> storms = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof WitherStormEntity storm) {
                storms.add(storm);
            }
        }
        for (WitherStormEntity storm : storms) {
            if (storm.isRemoved()) {
                continue;
            }
            if (storm instanceof WitherStormSegmentEntity segment) {
                handleSegmentJoin(segment);
            } else if (isEnhanced(storm)) {
                ensurePresentation(storm);
                maybeGrowHeads(level, storm);
                pullAndDamagePlayers(level, storm);
                if (isReverse(storm)) {
                    reverseStormAI(level, storm);
                    tickReverseSoul(level, storm);
                }
            }
        }
    }

    private static void processPending(ServerLevel level) {
        if (PENDING.isEmpty()) {
            return;
        }
        ListIterator<PendingExtras> iterator = PENDING.listIterator();
        while (iterator.hasNext()) {
            PendingExtras pending = iterator.next();
            if (!pending.dimension().equals(level.dimension())) {
                continue;
            }
            Entity entity = level.getEntities().get(pending.storm());
            if (entity instanceof WitherStormEntity storm) {
                maybeGrowHeads(level, storm);
                iterator.remove();
            } else if (pending.age() > 100) {
                iterator.remove();
            } else {
                iterator.set(new PendingExtras(pending.dimension(), pending.storm(), pending.age() + 1));
            }
        }
    }

    // ------------------------------------------------------------------
    // Combat gate
    // ------------------------------------------------------------------

    /**
     * Called by the WitherStormEntity mixin after CWSM decided that a formidi-bomb
     * can explode inside a storm. Returns false while the witherite shield still
     * absorbs the explosion, or forever while the storm is on Impossible.
     */
    public static boolean registerBomb(WitherStormEntity storm) {
        if (storm.level().isClientSide()) {
            return true;
        }
        WitherStormEntity root = rootOf(storm);
        if (root == null || !isEnhanced(root)) {
            return true;
        }
        if (WitheriteWorldData.difficulty(storm.level()) == WitheriteDifficulty.IMPOSSIBLE) {
            sendNearby(root, Component.translatable("message.witherite.impossible_bomb"));
            return false;
        }
        int bombs = root.getPersistentData().getInt(NBT_BOMBS);
        // One formidi-bomb explosion checks every body of the storm. Count each
        // explosion once even if several segments are inside its radius.
        long now = root.level().getGameTime();
        Long previous = LAST_BOMB_TICK.put(root.getUUID(), now);
        if (previous != null && previous == now) {
            return bombs >= REQUIRED_BOMBS;
        }
        if (bombs >= REQUIRED_BOMBS) {
            return true;
        }
        bombs++;
        root.getPersistentData().putInt(NBT_BOMBS, bombs);
        if (bombs < REQUIRED_BOMBS) {
            sendNearby(root, Component.translatable("message.witherite.bomb_progress", bombs, REQUIRED_BOMBS));
            return false;
        }
        sendNearby(root, Component.translatable("message.witherite.shields_down"));
        return true;
    }

    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof WitherStormEntity storm)) {
            return;
        }
        WitherStormEntity root = rootOf(storm);
        boolean enhanced = isEnhanced(storm) || (root != null && isEnhanced(root));
        if (!enhanced) {
            return;
        }
        if (WitheriteWorldData.difficulty(storm.level()) == WitheriteDifficulty.IMPOSSIBLE) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        // The Reverse Wither Storm's beam is explicitly allowed to burn through
        // the shield, so it can kill an enhanced storm in its early stages.
        if (isReverseAttack(event.getSource())) {
            return;
        }
        WitherStormEntity gate = root != null ? root : storm;
        if (gate.getPhase() <= EARLY_DAMAGE_PHASE) {
            // The witherite shield has not formed yet: early phases are fair game.
            return;
        }
        int bombs = getBombs(storm);
        if (bombs < REQUIRED_BOMBS) {
            event.setCanceled(true);
            if (storm.level().getGameTime() % 100L == 0L) {
                sendNearby(storm, Component.translatable("message.witherite.storm_protected", bombs, REQUIRED_BOMBS));
            }
        }
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof WitherStormEntity storm)) {
            return;
        }
        WitherStormEntity root = rootOf(storm);
        boolean enhanced = isEnhanced(storm) || (root != null && isEnhanced(root));
        if (!enhanced) {
            return;
        }
        if (WitheriteWorldData.difficulty(storm.level()) == WitheriteDifficulty.IMPOSSIBLE) {
            event.setCanceled(true);
            storm.setHealth(storm.getMaxHealth());
            return;
        }
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (!(storm instanceof WitherStormSegmentEntity)) {
                discardExtras(storm);
            }
            return;
        }
        // Second kill path: a storm that the Reverse Wither Storm has weakened
        // can die normally, without the three formidi-bombs. Early storm phases
        // are also directly killable before the shield forms.
        WitherStormEntity gate = root != null ? root : storm;
        boolean reverseKill = isReverseAttack(event.getSource());
        boolean earlyKill = gate.getPhase() <= EARLY_DAMAGE_PHASE;
        boolean weakened = gate.getPersistentData().getBoolean(NBT_WEAKENED);
        if (!reverseKill && !earlyKill && !weakened && getBombs(storm) < REQUIRED_BOMBS) {
            event.setCanceled(true);
            storm.setHealth(storm.getMaxHealth());
            return;
        }
        if (!(storm instanceof WitherStormSegmentEntity)) {
            discardExtras(storm);
        }
    }

    /** True when the damage came from a Reverse Wither Storm's beam. */
    private static boolean isReverseAttack(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof WitherStormEntity storm && isReverse(storm)) {
            return true;
        }
        Entity causing = source.getEntity();
        return causing instanceof WitherStormEntity storm && isReverse(storm);
    }

    /**
     * Reverse Storm AI: hunts other Wither Storms and ignores players.
     * Picks the nearest enemy storm as its target and never retargets onto a
     * player. If no enemy storm exists, clears the target so it just hovers.
     */
    private static void reverseStormAI(ServerLevel level, WitherStormEntity storm) {
        LivingEntity target = storm.getTarget();
        if (target != null && target.isAlive() && target instanceof WitherStormEntity) {
            return;
        }
        WitherStormEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof WitherStormEntity other)) {
                continue;
            }
            if (other == storm || !other.isAlive()) {
                continue;
            }
            if (other instanceof WitherStormSegmentEntity) {
                continue;
            }
            if (isReverse(other)) {
                continue;
            }
            double d = storm.distanceToSqr(other);
            if (d < best) {
                best = d;
                nearest = other;
            }
        }
        if (nearest != null) {
            storm.setTarget(nearest);
        } else {
            storm.setTarget(null);
        }
    }

    // ------------------------------------------------------------------
    // Soul lifecycle
    // ------------------------------------------------------------------

    /**
     * The Reverse Wither Storm's soul logic. Every second it looks for the
     * nearest rival storm within {@link #REVERSE_COMMAND_RANGE} blocks and
     * executes the kill command against it. Each devoured storm raises the soul
     * phase. When no other storms remain in the level, the storm folds back into
     * a soul item for its owner.
     */
    private static void tickReverseSoul(ServerLevel level, WitherStormEntity storm) {
        CompoundTag data = storm.getPersistentData();
        if (!data.getBoolean(NBT_SOUL_ACTIVE)) {
            return;
        }
        long now = level.getGameTime();
        if (!data.contains(NBT_SOUL_READY)) {
            // Give the owner a moment after placing the soul before the storm
            // starts executing commands.
            data.putLong(NBT_SOUL_READY, now + SOUL_READY_DELAY);
            return;
        }
        if (now < data.getLong(NBT_SOUL_READY)) {
            return;
        }

        bindNearestOwnerIfNeeded(storm);
        UUID ownerId = data.hasUUID(NBT_SOUL_OWNER) ? data.getUUID(NBT_SOUL_OWNER) : null;
        String ownerName = data.getString(NBT_SOUL_OWNER_NAME);

        WitherStormEntity target = nearestRival(level, storm, REVERSE_COMMAND_RANGE);
        if (target != null) {
            data.putUUID(NBT_SOUL_TARGET, target.getUUID());
            runReverseKillCommand(level, storm);

            boolean killed = !target.isAlive() || target.isRemoved() || target.isDeadOrDying();
            if (!killed && target.isAlive()) {
                // The vanilla selector only matches CWSM's registered type. Our
                // dedicated witherite entity type needs to be finished directly.
                target.kill();
                killed = !target.isAlive() || target.isRemoved() || target.isDeadOrDying();
            }

            if (killed) {
                int kills = getSoulKills(storm) + 1;
                data.putInt(NBT_SOUL_KILLS, kills);
                int newPhase = Math.min(SoulItem.MAX_PHASE, 1 + kills);
                if (newPhase != getSoulPhase(storm)) {
                    data.putInt(NBT_SOUL_PHASE, newPhase);
                    updateReverseName(storm);
                    applyScaling(storm, true);
                    sendNearby(storm, Component.translatable("message.witherite.soul_evolved", newPhase));
                    level.playSound(null, storm.blockPosition(), SoundEvents.WITHER_DEATH,
                            SoundSource.HOSTILE, 5.0F, 0.6F);
                } else {
                    sendNearby(storm, Component.translatable("message.witherite.reverse_devoured"));
                }
                data.remove(NBT_SOUL_TARGET);
            } else if (now % 200L == 0L) {
                sendNearby(storm, Component.translatable("message.witherite.reverse_blocked"));
            }
            return;
        }

        data.remove(NBT_SOUL_TARGET);
        if (anyRivalStorm(level, storm)) {
            // A storm exists further away. The reverse AI will keep hunting it.
            return;
        }
        foldIntoSoul(level, storm, ownerId, ownerName);
    }

    /** The nearest non-reverse root storm within range, or null. */
    @Nullable
    private static WitherStormEntity nearestRival(ServerLevel level, WitherStormEntity storm, double range) {
        WitherStormEntity nearest = null;
        double best = range * range;
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof WitherStormEntity other)) {
                continue;
            }
            if (other == storm || !other.isAlive() || other.isRemoved()) {
                continue;
            }
            if (other instanceof WitherStormSegmentEntity || isReverse(other)) {
                continue;
            }
            double distance = storm.distanceToSqr(other);
            if (distance <= best) {
                best = distance;
                nearest = other;
            }
        }
        return nearest;
    }

    /** True when any rival root storm still exists in the level. */
    private static boolean anyRivalStorm(ServerLevel level, WitherStormEntity storm) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof WitherStormEntity other && other != storm && other.isAlive()
                    && !(other instanceof WitherStormSegmentEntity) && !isReverse(other)) {
                return true;
            }
        }
        return false;
    }

    private static void runReverseKillCommand(ServerLevel level, WitherStormEntity storm) {
        CommandSourceStack source = level.getServer().createCommandSourceStack()
                .withLevel(level)
                .withPosition(storm.position())
                .withSuppressedOutput();
        level.getServer().getCommands().performPrefixedCommand(source, REVERSE_KILL_COMMAND);
    }

    /**
     * Folds the storm into a soul item. If the owner is offline the storm waits
     * instead, so the soul can never be lost to item despawn.
     */
    private static void foldIntoSoul(ServerLevel level, WitherStormEntity storm,
                                     @Nullable UUID ownerId, String ownerName) {
        ServerPlayer owner = ownerId == null ? null : level.getServer().getPlayerList().getPlayer(ownerId);
        if (ownerId != null && owner == null) {
            return;
        }

        int phase = getSoulPhase(storm);
        int kills = getSoulKills(storm);
        ItemStack soul = SoulItem.create(phase, ownerId, ownerName, kills);

        if (owner != null) {
            if (!owner.getInventory().add(soul.copy())) {
                owner.drop(soul.copy(), false);
            }
            owner.displayClientMessage(Component.translatable("message.witherite.soul_returned", phase), true);
            level.playSound(null, owner.blockPosition(), SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS, 1.0F, 0.8F);
        } else {
            ItemEntity drop = new ItemEntity(level, storm.getX(), storm.getY() + 2.0D, storm.getZ(), soul);
            drop.setNoGravity(true);
            level.addFreshEntity(drop);
        }

        sendNearby(storm, Component.translatable("message.witherite.soul_folded", phase));
        level.playSound(null, storm.blockPosition(), SoundEvents.WITHER_DEATH,
                SoundSource.HOSTILE, 6.0F, 0.5F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                storm.getX(), storm.getY() + 2.0D, storm.getZ(),
                140, 3.0D, 4.0D, 3.0D, 0.08D);

        discardStormSegments(storm);
        discardExtras(storm);
        storm.discard();
    }

    /** Removes CWSM's own split bodies when the reverse storm folds into a soul. */
    private static void discardStormSegments(WitherStormEntity storm) {
        storm.getSegmentsManager().ifPresent(manager -> {
            for (WitherStormSegmentEntity segment : manager.getSegments()) {
                if (segment != null) {
                    segment.discard();
                }
            }
        });
    }

    private static void discardExtras(WitherStormEntity root) {
        if (!(root.level() instanceof ServerLevel level)) {
            return;
        }
        Map<UUID, UUID> extras = EXTRA_SEGMENTS.get(level.dimension());
        if (extras == null) {
            return;
        }
        Iterator<Map.Entry<UUID, UUID>> iterator = extras.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, UUID> entry = iterator.next();
            if (!root.getUUID().equals(entry.getValue())) {
                continue;
            }
            Entity entity = level.getEntities().get(entry.getKey());
            if (entity != null) {
                entity.discard();
            }
            iterator.remove();
        }
    }

    /**
     * Beam effect: enhanced/reverse storms pull nearby players toward themselves
     * and deal passive magic damage to anyone standing inside the beam radius.
     */
    private static void pullAndDamagePlayers(ServerLevel level, WitherStormEntity storm) {
        Vec3 stormPos = storm.position();
        double pullRadius = 24.0D;
        double damageRadius = 12.0D;
        AABB box = new AABB(stormPos.x, stormPos.y, stormPos.z, stormPos.x, stormPos.y, stormPos.z)
                .inflate(pullRadius);
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, box,
                player -> player.isAlive() && !player.isSpectator());
        long time = level.getGameTime();
        for (ServerPlayer player : players) {
            Vec3 toStorm = stormPos.subtract(player.position());
            double dist = toStorm.length();
            if (dist > 0.001D && dist < pullRadius) {
                // Pull toward the storm (stronger the closer you are).
                double strength = 0.12D * (1.0D - dist / pullRadius);
                player.addDeltaMovement(new Vec3(toStorm.x * strength / dist,
                        toStorm.y * strength / dist,
                        toStorm.z * strength / dist));
            }
            // Passive damage every 2 seconds while inside the inner beam.
            if (time % 40L == 0L && dist < damageRadius) {
                player.hurt(player.damageSources().magic(), 2.0F);
            }
        }
        // A reverse storm's beam also sears rival storms. Once a rival is
        // weakened this way it can be finished off without formidi-bombs. That
        // is the second way to kill a Witherite Storm.
        if (isReverse(storm) && time % 20L == 0L) {
            List<WitherStormEntity> rivals = level.getEntitiesOfClass(WitherStormEntity.class,
                    new AABB(stormPos, stormPos).inflate(damageRadius * 2.0D),
                    other -> other != storm && other.isAlive()
                            && !(other instanceof WitherStormSegmentEntity)
                            && isEnhanced(other) && !isReverse(other));
            for (WitherStormEntity rival : rivals) {
                // The reverse storm is passed as the direct entity (but not as
                // the causing entity, which CWSM refuses for storm-vs-storm
                // damage). Our own shield check recognises it and lets it through.
                boolean wasWeakened = rival.getPersistentData().getBoolean(NBT_WEAKENED);
                rival.hurt(rival.damageSources().indirectMagic(storm, null), 20.0F);
                if (!wasWeakened && rival.getHealth() < rival.getMaxHealth() * 0.25F) {
                    rival.getPersistentData().putBoolean(NBT_WEAKENED, true);
                    sendNearby(rival, Component.translatable("message.witherite.storm_weak"));
                }
            }
        }
    }
    // Stormbreaker stun
    // ------------------------------------------------------------------

    /**
     * Stuns every head of every Wither Storm that the given ray starts inside or
     * crosses. Returns the number of storms hit.
     */
    public static int stunAlongRay(Level level, Vec3 start, Vec3 direction, double range) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        Vec3 end = start.add(direction.scale(range));
        AABB searchBox = new AABB(start, end).inflate(10.0D);
        List<WitherStormEntity> storms = serverLevel.getEntitiesOfClass(WitherStormEntity.class, searchBox,
                WitherStormEntity::isAlive);
        int hit = 0;
        for (WitherStormEntity storm : storms) {
            boolean intersects = storm.getBoundingBox().inflate(2.0D).clip(start, end).isPresent();
            if (!intersects) {
                // The storm's main body can be far behind its heads, so also
                // accept a ray that passes close to any of the heads.
                for (WitherStormHead head : storm.getHeadManager().getHeads()) {
                    if (distanceToSegmentSqr(head.getHeadPos(), start, end) <= 6.0D * 6.0D) {
                        intersects = true;
                        break;
                    }
                }
            }
            if (!intersects) {
                continue;
            }
            hit++;
            stunStorm(storm);
            for (WitherStormHead head : storm.getHeadManager().getHeads()) {
                head.setHeadInjuryTicks(com.thewitherite.item.StormbreakerItem.STUN_TICKS);
            }
        }
        return hit;
    }

    /** Squared distance from a point to a finite line segment. */
    private static double distanceToSegmentSqr(Vec3 point, Vec3 start, Vec3 end) {
        Vec3 segment = end.subtract(start);
        double lengthSqr = segment.lengthSqr();
        if (lengthSqr < 1.0E-7D) {
            return point.distanceToSqr(start);
        }
        double t = point.subtract(start).dot(segment) / lengthSqr;
        t = Mth.clamp(t, 0.0D, 1.0D);
        Vec3 closest = start.add(segment.scale(t));
        return point.distanceToSqr(closest);
    }

    private static void stunStorm(WitherStormEntity storm) {
        if (!(storm.level() instanceof ServerLevel level)) {
            return;
        }
        level.playSound(null, storm.blockPosition(),
                net.minecraft.sounds.SoundEvents.WITHER_DEATH, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.4F);
        storm.getPlayDeadManager().setTickAmount(0);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    public static WitherStormEntity parentOf(WitherStormSegmentEntity segment) {
        WitherStormEntity parent = segment.getParent();
        if (parent != null) {
            return parent;
        }
        UUID parentId = segment.getParentUUID();
        if (parentId == null) {
            parentId = segment.getPersistentData().getUUID(NBT_OWNER);
        }
        if (parentId != null && segment.level() instanceof ServerLevel level
                && level.getEntities().get(parentId) instanceof WitherStormEntity found) {
            return found;
        }
        return null;
    }

    private static WitherStormEntity rootOf(WitherStormEntity storm) {
        if (!(storm instanceof WitherStormSegmentEntity segment)) {
            return storm;
        }
        return parentOf(segment);
    }

    /** True when at least one enhanced storm is alive in the dimension. */
    public static boolean anyEnhancedStorm(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof WitherStormEntity storm && isEnhanced(storm) && storm.isAlive()) {
                return true;
            }
            if (entity instanceof WitherStormSegmentEntity segment && segment.isAlive()
                    && segment.getPersistentData().getBoolean(NBT_EXTRA_SEGMENT)) {
                return true;
            }
        }
        return false;
    }

    /** Position of the closest enhanced storm to any player in the dimension. */
    public static Vec3 nearestStormPosition(ServerLevel level) {
        Vec3 best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof WitherStormEntity storm) || !isEnhanced(storm) || !storm.isAlive()) {
                continue;
            }
            if (storm instanceof WitherStormSegmentEntity segment && segment.getPersistentData().getBoolean(NBT_EXTRA_SEGMENT)) {
                continue;
            }
            Vec3 pos = storm.position();
            double distance = Double.MAX_VALUE;
            for (net.minecraft.server.level.ServerPlayer player : level.players()) {
                distance = Math.min(distance, player.position().distanceToSqr(pos));
            }
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos;
            }
        }
        return best;
    }

    /** Removes every extra body of an enhanced storm (called on death and on world unload). */
    public static void clearExtras(ServerLevel level) {
        Map<UUID, UUID> extras = EXTRA_SEGMENTS.get(level.dimension());
        if (extras == null) {
            return;
        }
        for (UUID id : new ArrayList<>(extras.keySet())) {
            if (level.getEntities().get(id) != null) {
                level.getEntities().get(id).discard();
            }
        }
        extras.clear();
    }

    private static void sendNearby(Entity entity, Component message) {
        if (entity.level() instanceof ServerLevel level) {
            for (net.minecraft.server.level.ServerPlayer player : level.players()) {
                if (player.distanceToSqr(entity) < 128.0D * 128.0D) {
                    player.displayClientMessage(message, true);
                }
            }
        }
    }
}
