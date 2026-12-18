package com.thewitherite.entity;

import com.thewitherite.registry.ModItems;
import com.thewitherite.world.WitheriteDifficulty;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The Storm Star Symbiont - the hidden super-boss of the Witherite Dimension.
 *
 * <p><b>Disguise.</b> It spawns as a piece of Wither Storm debris (CWSM's own
 * segment body) and does nothing until it is hit or a player lingers nearby.</p>
 *
 * <p><b>Phase 2 - the symbiont shell.</b> The debris bursts open and the boss
 * awakens as CWSM's Withered Symbiont, scaled up. In this phase it is
 * invulnerable: damage does not lower its health, but every hit is tallied
 * against a 100-heart shield (200 damage). The boss bar shows how much of the
 * shell is left.</p>
 *
 * <p><b>Retreat and minions.</b> Once the 200 damage threshold is reached the
 * shell cracks. The boss retreats, turns invisible and invulnerable, and
 * summons several regular Withered Symbionts. The boss cannot be hurt while any
 * of them are alive.</p>
 *
 * <p><b>Reward.</b> When the last minion falls the boss reappears, dies, and
 * drops 9-23 Witherite Ingots, 2 Witherite Apples and the Star of Witherite.</p>
 */
public class StormStarSymbiontEntity extends Monster {
    public static final String NBT_PHASE = "WitheritePhase";
    public static final String NBT_DISGUISED = "WitheriteDisguised";
    public static final String NBT_FINISHED = "WitheriteFinished";
    public static final String NBT_SHELL_DAMAGE = "WitheriteShellDamage";
    public static final String NBT_MINIONS = "WitheriteMinions";
    /** Persistent-data/tag marker used by {@code WitheredSymbiontEntityMixin}. */
    public static final String MINION_TAG = "WitheriteMinion";
    public static final Component NAME = Component.translatable("entity.witherite.storm_star");

    public static final int PHASE_DISGUISED = 0;
    /** The symbiont shell: invulnerable, accumulates {@link #SHELL_DAMAGE} damage. */
    public static final int PHASE_SYMBIONT = 2;
    /** The boss has retreated and is untouchable until its minions die. */
    public static final int PHASE_MINIONS = 3;
    public static final int PHASE_FINISHED = 4;

    /** 100 hearts of damage breaks the shell. */
    public static final float SHELL_DAMAGE = 200.0F;

    private int phase;
    private boolean disguised = true;
    private boolean finished;
    private int revealTimer;
    /** Ticks spent in the creation sequence before the shell bursts. */
    private int awakenTicks;
    /** Accumulated damage against the phase 2 shell. */
    private float shellDamage;
    private final List<UUID> minionIds = new ArrayList<>();

    private static final int AWAKEN_DURATION = 100;
    private static final int REVEAL_DELAY = 200;

    private static final EntityDimensions DISGUISED_SIZE = EntityDimensions.scalable(1.8F, 1.6F);
    private static final EntityDimensions SYMBIONT_SIZE = EntityDimensions.scalable(3.0F, 5.0F);

    private final ServerBossEvent bossEvent =
            new ServerBossEvent(NAME, BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    public StormStarSymbiontEntity(EntityType<? extends StormStarSymbiontEntity> type, Level level) {
        super(type, level);
        this.bossEvent.setDarkenScreen(true);
        this.bossEvent.setVisible(false);
        this.xpReward = 500;
        this.refreshDimensions();
    }

    /** Synced stage for the client renderer: 0 = disguise, 2 = symbiont, 3 = hidden. */
    private static final EntityDataAccessor<Integer> DATA_RENDER_PHASE =
            SynchedEntityData.defineId(StormStarSymbiontEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DISGUISED =
            SynchedEntityData.defineId(StormStarSymbiontEntity.class, EntityDataSerializers.BOOLEAN);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_RENDER_PHASE, 0);
        this.entityData.define(DATA_DISGUISED, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 360.0D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D);
    }

    @Override
    protected void registerGoals() {
        // No AI while disguised: it must look like inert storm debris.
    }

    private void addGoals() {
        this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
        this.goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(7, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(9, new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getPhase() {
        return this.phase;
    }

    /** Client-side view of the boss stage, synced from the server. */
    public int getRenderPhase() {
        return this.entityData.get(DATA_RENDER_PHASE);
    }

    public boolean isDisguised() {
        return this.level().isClientSide() ? this.entityData.get(DATA_DISGUISED) : this.disguised;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_DISGUISED.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isDisguised() ? DISGUISED_SIZE : SYMBIONT_SIZE;
    }

    @Override
    public Component getName() {
        return this.isDisguised()
                ? Component.translatable("entity.witherite.storm_star.disguised")
                : super.getName();
    }

    @Override
    public void tick() {
        if (this.level().isClientSide()) {
            // The client still needs the normal living-entity tick for hurtTime,
            // deathTime and tickCount; only the AI/phase logic is server-side.
            super.tick();
            if (!this.isDeadOrDying()) {
                this.clientParticles();
            }
            return;
        }
        if (this.isDeadOrDying() || this.finished) {
            // Let the death animation finish without restarting the awakening.
            super.tick();
            return;
        }
        if (this.awakenTicks > 0) {
            this.awakenTicks--;
            this.serverAwakening();
            this.bossEvent.setProgress(1.0F);
            super.tick();
            return;
        }
        super.tick();
        if (this.disguised) {
            this.revealTimer++;
            if (this.getTarget() != null || this.revealTimer > REVEAL_DELAY) {
                this.beginAwakening();
            }
        } else if (this.phase == PHASE_SYMBIONT) {
            // The shell is invulnerable: keep the real health full and show the
            // remaining shell strength on the boss bar instead.
            if (this.getHealth() != this.getMaxHealth()) {
                this.setHealth(this.getMaxHealth());
            }
            this.bossEvent.setProgress(Mth.clamp(1.0F - this.shellDamage / SHELL_DAMAGE, 0.0F, 1.0F));
        } else if (this.phase == PHASE_MINIONS) {
            if (this.minionsDefeated()) {
                this.finishBoss();
            }
        }
        this.syncStage();
        if (this.phase != PHASE_SYMBIONT && this.phase != PHASE_MINIONS) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        }
    }

    /** Pushes the render stage to the client: 0 = disguise, 2 = symbiont, 3 = hidden. */
    private void syncStage() {
        int render = this.disguised ? 0 : (this.phase >= PHASE_MINIONS ? 3 : 2);
        if (this.entityData.get(DATA_RENDER_PHASE) != render) {
            this.entityData.set(DATA_RENDER_PHASE, render);
        }
        if (this.entityData.get(DATA_DISGUISED) != this.disguised) {
            this.entityData.set(DATA_DISGUISED, this.disguised);
        }
    }

    /** True while at least one summoned minion is still alive (or loaded). */
    private boolean minionsDefeated() {
        if (!(this.level() instanceof ServerLevel server)) {
            return true;
        }
        if (this.minionIds.isEmpty()) {
            return true;
        }
        this.minionIds.removeIf(id -> {
            Entity minion = server.getEntity(id);
            return minion == null || !minion.isAlive() || minion.isRemoved();
        });
        return this.minionIds.isEmpty();
    }

    /** All phases are over: the boss reappears and dies, dropping the reworked loot. */
    private void finishBoss() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        this.phase = PHASE_FINISHED;
        this.setInvulnerable(false);
        this.setInvisible(false);
        this.noPhysics = false;
        this.setNoGravity(false);
        this.setNoAi(false);
        this.bossEvent.setVisible(false);
        this.syncStage();
        // Call super directly so our own "finished" guard cannot swallow the kill.
        super.hurt(this.damageSources().genericKill(), Float.MAX_VALUE);
    }

    private void clientParticles() {
        if (this.isDisguised()) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(),
                    this.getY() + 0.5D, this.getZ(), 0.0D, 0.02D, 0.0D);
            return;
        }
        if (this.getRenderPhase() >= PHASE_MINIONS) {
            // Hidden while the minions are alive; the minions have their own effects.
            return;
        }
        for (int i = 0; i < 4; i++) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 2.4D,
                    this.getY() + this.random.nextDouble() * 4.0D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 2.4D,
                    0.0D, 0.02D, 0.0D);
        }
    }

    /**
     * The creation sequence. Like the Wither spawning, the boss shakes, throws
     * out particles and sounds, and only after {@link #AWAKEN_DURATION} ticks
     * violently bursts out of its shell.
     */
    private void beginAwakening() {
        if (this.awakenTicks > 0) {
            return;
        }
        this.awakenTicks = AWAKEN_DURATION;
        this.disguised = true;
        if (this.level() instanceof ServerLevel server) {
            server.playSound(null, this.blockPosition(), SoundEvents.WITHER_AMBIENT,
                    SoundSource.HOSTILE, 4.0F, 0.4F);
        }
    }

    private void serverAwakening() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        int elapsed = AWAKEN_DURATION - this.awakenTicks;
        // Shake: nudge around the original spot.
        if (elapsed % 4 == 0) {
            Vec3 wobble = new Vec3((this.random.nextDouble() - 0.5D) * 0.12D, 0.0D,
                    (this.random.nextDouble() - 0.5D) * 0.12D);
            this.setDeltaMovement(wobble);
            this.hurtMarked = true;
        }
        if (elapsed % 20 == 0) {
            server.playSound(null, this.blockPosition(), SoundEvents.WITHER_AMBIENT,
                    SoundSource.HOSTILE, 2.0F, 0.5F + elapsed / (float) AWAKEN_DURATION);
        }
        server.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 2.0D, this.getZ(),
                8, 1.6D, 1.6D, 1.6D, 0.01D);
        if (this.awakenTicks == 0) {
            this.reveal();
        }
    }

    private void reveal() {
        if (!this.disguised) {
            return;
        }
        this.disguised = false;
        this.phase = PHASE_SYMBIONT;
        this.shellDamage = 0.0F;
        this.setPersistenceRequired();
        this.addGoals();
        this.refreshDimensions();
        this.setInvulnerable(true);
        this.setHealth(this.getMaxHealth());
        this.syncStage();
        this.bossEvent.setVisible(true);
        if (this.level() instanceof ServerLevel server) {
            server.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN,
                    SoundSource.HOSTILE, 5.0F, 0.6F);
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0D,
                    this.getZ(), 8, 2.0D, 2.0D, 2.0D, 0.0D);
            server.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.5D, this.getZ(),
                    120, 2.5D, 2.5D, 2.5D, 0.05D);
            for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(this) < 64.0D * 64.0D)) {
                player.displayClientMessage(Component.translatable("message.witherite.storm_star.awaken"),
                        true);
                player.displayClientMessage(Component.translatable("message.witherite.storm_star.shell"),
                        true);
            }
        }
    }

    /**
     * The shell has absorbed 100 hearts of damage. The boss retreats, hides and
     * summons regular Withered Symbionts; it stays invulnerable until all of them
     * are killed.
     */
    private void retreatAndSummonMinions() {
        if (this.phase != PHASE_SYMBIONT) {
            return;
        }
        this.phase = PHASE_MINIONS;
        this.shellDamage = SHELL_DAMAGE;
        this.setInvisible(true);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setNoAi(true);
        this.setInvulnerable(true);
        this.setTarget(null);
        this.bossEvent.setVisible(false);
        this.syncStage();
        if (!(this.level() instanceof ServerLevel server)) {
            this.finishBoss();
            return;
        }
        server.playSound(null, this.blockPosition(), SoundEvents.WITHER_DEATH,
                SoundSource.HOSTILE, 5.0F, 0.7F);
        server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 2.0D,
                this.getZ(), 4, 2.0D, 2.0D, 2.0D, 0.0D);
        for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(this) < 96.0D * 96.0D)) {
            player.displayClientMessage(Component.translatable("message.witherite.storm_star.retreat"),
                    true);
        }

        int count = minionCount(server);
        for (int i = 0; i < count; i++) {
            this.spawnMinion(server, i, count);
        }
        if (this.minionIds.isEmpty()) {
            // If CWSM's symbiont entity is somehow unavailable, do not soft-lock
            // the fight: finish immediately.
            this.finishBoss();
        }
    }

    private static int minionCount(ServerLevel server) {
        WitheriteDifficulty difficulty = WitheriteWorldData.difficulty(server);
        if (difficulty == WitheriteDifficulty.IMPOSSIBLE) {
            return 5;
        }
        if (difficulty == WitheriteDifficulty.HARD) {
            return 4;
        }
        return 3;
    }

    private void spawnMinion(ServerLevel server, int index, int count) {
        WitheredSymbiontEntity minion = WitherStormModEntityTypes.WITHERED_SYMBIONT.get().create(server);
        if (minion == null) {
            return;
        }
        double angle = Math.PI * 2.0D * index / Math.max(1, count);
        double x = this.getX() + Math.cos(angle) * 7.0D;
        double z = this.getZ() + Math.sin(angle) * 7.0D;
        double y = this.getY() + 1.0D;
        minion.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
        minion.setNonBossMode(true);
        minion.setHalfHealthLimit(false);
        minion.setStageTicks(0);
        minion.setPersistenceRequired();
        minion.getPersistentData().putBoolean(MINION_TAG, true);
        minion.addTag(MINION_TAG);

        Player nearest = server.getNearestPlayer(minion, 64.0D);
        if (nearest != null && !nearest.isSpectator() && !nearest.isCreative()) {
            minion.setTarget(nearest);
        }
        server.addFreshEntity(minion);
        this.minionIds.add(minion.getUUID());
        server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 1.0D, z,
                40, 1.2D, 1.8D, 1.2D, 0.03D);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.finished || this.isRemoved()) {
            return false;
        }
        boolean bypasses = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (this.disguised && this.awakenTicks == 0 && !bypasses) {
            // A hit starts the creation sequence rather than dealing normal damage.
            this.beginAwakening();
            this.setTarget(source.getEntity() instanceof LivingEntity living ? living : null);
            return true;
        }
        if (this.disguised) {
            // During the creation sequence the debris shell cannot be damaged, so
            // the boss always reaches its invulnerable phase 2 at full health.
            return bypasses && super.hurt(source, amount);
        }
        if (this.phase == PHASE_SYMBIONT) {
            if (bypasses) {
                // /kill and other invulnerability-bypassing sources still work.
                return super.hurt(source, amount);
            }
            if (amount <= 0.0F) {
                return false;
            }
            // Invulnerable phase: health never drops, but the damage is counted
            // against the 100-heart shell.
            this.shellDamage = Math.min(SHELL_DAMAGE, this.shellDamage + amount);
            this.hurtTime = 10;
            if (this.level() instanceof ServerLevel server) {
                server.broadcastEntityEvent(this, (byte) 2);
                server.playSound(null, this.blockPosition(), SoundEvents.WITHER_HURT,
                        SoundSource.HOSTILE, 2.0F, 0.75F);
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        this.getX(), this.getY() + 2.5D, this.getZ(),
                        12, 1.6D, 2.0D, 1.6D, 0.05D);
            }
            if (this.shellDamage >= SHELL_DAMAGE) {
                this.retreatAndSummonMinions();
            }
            return false;
        }
        if (this.phase == PHASE_MINIONS) {
            // Untouchable while any minion is alive; only /kill-style damage can
            // end it early.
            return bypasses && super.hurt(source, amount);
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        this.finished = true;
        this.bossEvent.setVisible(false);
        super.die(source);
        this.discardMinions();
    }

    private void discardMinions() {
        if (this.level() instanceof ServerLevel server) {
            for (UUID id : this.minionIds) {
                Entity minion = server.getEntity(id);
                if (minion != null) {
                    minion.discard();
                }
            }
        }
        this.minionIds.clear();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        // 9-23 Witherite Ingots, 2 Witherite Apples and the Star of Witherite.
        int ingots = 9 + this.random.nextInt(15);
        this.spawnAtLocation(new ItemStack(ModItems.WITHERITE_INGOT.get(), ingots));
        this.spawnAtLocation(new ItemStack(ModItems.WITHERITE_APPLE.get()));
        this.spawnAtLocation(new ItemStack(ModItems.WITHERITE_APPLE.get()));
        this.spawnAtLocation(new ItemStack(ModItems.STAR_OF_WITHERITE.get()));
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 1.0D,
                    this.getZ(), 120, 1.5D, 1.5D, 1.5D, 0.2D);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        // Inert debris may despawn; once revealed the boss persists until killed.
        return this.isDisguised();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return this.isDisguised() ? null : SoundEvents.WITHER_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(NBT_PHASE, this.phase);
        tag.putBoolean(NBT_DISGUISED, this.disguised);
        tag.putBoolean(NBT_FINISHED, this.finished);
        tag.putFloat(NBT_SHELL_DAMAGE, this.shellDamage);
        ListTag minions = new ListTag();
        for (UUID id : this.minionIds) {
            minions.add(NbtUtils.createUUID(id));
        }
        tag.put(NBT_MINIONS, minions);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.phase = tag.getInt(NBT_PHASE);
        if (tag.contains(NBT_DISGUISED)) {
            this.disguised = tag.getBoolean(NBT_DISGUISED);
        } else {
            // Freshly summoned entities (/summon, spawn eggs) have no tag yet:
            // they must start disguised instead of skipping straight to phase 2.
            this.disguised = !tag.contains(NBT_PHASE) || tag.getInt(NBT_PHASE) == PHASE_DISGUISED;
        }
        this.finished = tag.getBoolean(NBT_FINISHED);
        this.shellDamage = tag.getFloat(NBT_SHELL_DAMAGE);
        this.minionIds.clear();
        ListTag minions = tag.getList(NBT_MINIONS, 11);
        for (int i = 0; i < minions.size(); i++) {
            this.minionIds.add(NbtUtils.loadUUID(minions.get(i)));
        }
        if (this.disguised) {
            this.phase = PHASE_DISGUISED;
        } else if (this.phase < PHASE_SYMBIONT) {
            // Old 1.2.1 saves used phase 1 for the symbiont.
            this.phase = PHASE_SYMBIONT;
        }
        if (this.finished) {
            this.discard();
            return;
        }
        if (!this.disguised) {
            this.addGoals();
        }
        if (this.phase == PHASE_SYMBIONT) {
            this.setInvulnerable(true);
            this.setHealth(this.getMaxHealth());
            this.bossEvent.setVisible(true);
        } else if (this.phase >= PHASE_MINIONS) {
            this.setInvisible(true);
            this.noPhysics = true;
            this.setNoGravity(true);
            this.setNoAi(true);
            this.setInvulnerable(true);
            this.bossEvent.setVisible(false);
        }
        this.refreshDimensions();
        this.syncStage();
    }
}
