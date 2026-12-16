package com.thewitherite.entity;

import com.thewitherite.registry.ModItems;
import com.thewitherite.storm.EnhancedStorms;
import com.thewitherite.world.WitheriteDifficulty;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/**
 * The Storm Star Symbiont - the hidden super-boss of the Witherite Dimension.
 *
 * <p><b>Stage 1 - disguise.</b> It spawns as a piece of Wither Storm debris
 * (CWSM's own segment body) and does nothing until it is hit or a player
 * lingers nearby.</p>
 *
 * <p><b>Stage 2 - the symbiont.</b> A loud creation sequence plays and the
 * debris bursts open. The boss itself is now the Withered Symbiont: CWSM's own
 * model, scaled up. It fights normally and can be damaged until it reaches
 * half health.</p>
 *
 * <p><b>Stage 3 - the storm.</b> At half health the symbiont tears open and a
 * real, enhanced CWSM Wither Storm erupts from it. The symbiont shell stays
 * behind, invisible and invulnerable, and dies when its storm dies. On
 * Impossible (and if the storm cannot be created) there is no storm to carry
 * the fight, so the symbiont simply finishes there.</p>
 *
 * <p>Damage is only meaningful in the early parts of the fight: the symbiont
 * can be hurt during its awakening and until it transforms, and the storm is
 * directly damageable only in its first phases. After that the witherite
 * shield takes over - unless a Reverse Wither Storm burns it down.</p>
 */
public class StormStarSymbiontEntity extends Monster {
    public static final String NBT_PHASE = "WitheritePhase";
    public static final String NBT_DISGUISED = "WitheriteDisguised";
    public static final String NBT_STORM = "WitheriteStorm";
    public static final String NBT_STORM_POS = "WitheriteStormPos";
    public static final String NBT_FINISHED = "WitheriteFinished";
    public static final Component NAME = Component.translatable("entity.witherite.storm_star");

    /** 0 = disguised/awakening, 1 = symbiont, 2 = storm shell, 3 = finished. */
    private int phase;
    private boolean disguised = true;
    private boolean finished;
    private int revealTimer;
    /** Ticks spent in the creation sequence before the shell bursts. */
    private int awakenTicks;
    private static final int AWAKEN_DURATION = 100;
    private static final int REVEAL_DELAY = 200;
    /** Fraction of max health at which the symbiont becomes the storm. */
    private static final float TRANSFORM_HEALTH = 0.5F;

    /** UUID and last known position of the spawned Wither Storm carrying this boss's soul. */
    private java.util.UUID stormId;
    private BlockPos stormPos;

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

    /** Synced stage for the client renderer: 0 = disguise, 1 = symbiont, 3 = storm. */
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
        } else if (this.phase == 1) {
            if (this.getHealth() <= this.getMaxHealth() * TRANSFORM_HEALTH) {
                this.transformToStormForm();
            }
        } else if (this.phase == 2 && !this.stormAlive()) {
            this.finishBoss();
        }
        this.syncStage();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    /** Pushes the render stage to the client: 0 = disguise, 1 = symbiont, 3 = storm. */
    private void syncStage() {
        int render = this.disguised ? 0 : (this.phase >= 2 ? 3 : 1);
        if (this.entityData.get(DATA_RENDER_PHASE) != render) {
            this.entityData.set(DATA_RENDER_PHASE, render);
        }
        if (this.entityData.get(DATA_DISGUISED) != this.disguised) {
            this.entityData.set(DATA_DISGUISED, this.disguised);
        }
    }

    /**
     * True while the bound storm can still carry the fight. A storm in an
     * unloaded chunk is treated as alive; a storm whose chunk is loaded but
     * whose entity is gone has died (or was removed) and the shell should end.
     */
    private boolean stormAlive() {
        if (this.stormId == null) {
            return false;
        }
        if (!(this.level() instanceof ServerLevel server)) {
            return false;
        }
        Entity storm = server.getEntity(this.stormId);
        if (storm != null) {
            if (storm.isAlive()) {
                this.stormPos = storm.blockPosition();
                return true;
            }
            return false;
        }
        if (this.stormPos == null) {
            return false;
        }
        return !server.hasChunkAt(this.stormPos);
    }

    /** All phases are over: the shell dies and drops the Star of Witherite. */
    private void finishBoss() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        this.phase = 3;
        // The storm died somewhere else; put the shell there so the loot and
        // the death animation appear where the fight actually ended.
        if (this.stormPos != null) {
            this.moveTo(this.stormPos.getX() + 0.5D, this.stormPos.getY(),
                    this.stormPos.getZ() + 0.5D, this.getYRot(), this.getXRot());
        }
        this.setInvulnerable(false);
        this.setInvisible(false);
        this.noPhysics = false;
        this.setNoGravity(false);
        this.setNoAi(false);
        this.bossEvent.setVisible(false);
        // Call super directly so our own "finished" guard cannot swallow the kill.
        super.hurt(this.damageSources().genericKill(), Float.MAX_VALUE);
    }

    private void clientParticles() {
        if (this.isDisguised()) {
            this.level().addParticle(ParticleTypes.SMOKE, this.getX(),
                    this.getY() + 0.5D, this.getZ(), 0.0D, 0.02D, 0.0D);
            return;
        }
        if (this.getRenderPhase() >= 3) {
            // The real storm has its own effects; the shell itself is invisible.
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
        this.phase = Math.max(1, this.phase);
        this.setPersistenceRequired();
        this.addGoals();
        this.refreshDimensions();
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
            }
        }
    }

    /**
     * Phase 3: the symbiont tears open and a real enhanced Wither Storm takes
     * over the fight. The shell becomes an invisible, invulnerable controller;
     * when the storm dies the shell finishes and drops the Star of Witherite.
     */
    private void transformToStormForm() {
        if (this.phase != 1 || !(this.level() instanceof ServerLevel server)) {
            return;
        }
        this.phase = 2;
        this.setHealth(this.getMaxHealth() * TRANSFORM_HEALTH);
        this.bossEvent.setColor(BossEvent.BossBarColor.RED);
        this.syncStage();

        WitheriteDifficulty difficulty = WitheriteWorldData.difficulty(server);
        WitherStormEntity storm = null;
        if (difficulty == WitheriteDifficulty.NORMAL || difficulty == WitheriteDifficulty.HARD) {
            storm = WitherStormModEntityTypes.WITHER_STORM.get().create(server);
        }
        if (storm == null) {
            // Impossible, or the storm could not be created: there is nothing
            // left to carry the fight, so the symbiont ends here.
            this.finishBoss();
            return;
        }

        BlockPos spawn = this.blockPosition().above(6);
        storm.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D,
                server.random.nextFloat() * 360.0F, 0.0F);
        storm.setPersistenceRequired();
        server.addFreshEntity(storm);
        EnhancedStorms.enhanceExisting(server, storm, false);
        storm.getPersistentData().putBoolean("WitheriteStarStorm", true);
        this.stormId = storm.getUUID();
        this.stormPos = storm.blockPosition();

        this.setInvisible(true);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setNoAi(true);
        this.setTarget(null);
        this.setInvulnerable(true);
        this.bossEvent.setVisible(false);
        this.syncStage();
        server.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN,
                SoundSource.HOSTILE, 6.0F, 0.7F);
        for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(this) < 96.0D * 96.0D)) {
            player.displayClientMessage(Component.translatable("message.witherite.storm_star.storm"),
                    true);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.finished || this.isRemoved()) {
            return false;
        }
        boolean bypasses = source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (this.disguised && this.awakenTicks == 0 && !bypasses) {
            // A hit starts the creation sequence rather than dealing normal damage.
            this.beginAwakening();
            this.setTarget(source.getEntity() instanceof LivingEntity living ? living : null);
            return true;
        }
        if (this.disguised && this.awakenTicks > 0) {
            // During the transformation the shell is still vulnerable.
            return super.hurt(source, amount);
        }
        if (this.phase == 1) {
            // Never let a single big hit skip the storm phase entirely: the
            // symbiont always stops at half health and transforms.
            float floor = this.getMaxHealth() * TRANSFORM_HEALTH;
            if (this.getHealth() - amount <= floor) {
                float allowed = Math.max(0.0F, this.getHealth() - floor);
                boolean hurt = allowed > 0.0F && super.hurt(source, allowed);
                if (this.getHealth() <= floor) {
                    this.transformToStormForm();
                }
                return hurt || this.phase >= 2;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        this.finished = true;
        this.bossEvent.setVisible(false);
        super.die(source);
        this.discardBoundStorm();
    }

    /** Removes the bound storm (and therefore its extras) if the shell is killed. */
    private void discardBoundStorm() {
        if (this.stormId != null && this.level() instanceof ServerLevel server) {
            Entity storm = server.getEntity(this.stormId);
            if (storm != null && storm.isAlive()) {
                storm.discard();
            }
        }
        this.stormId = null;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.STAR_OF_WITHERITE.get(),
                1 + this.random.nextInt(2) + (looting > 0 ? 1 : 0)));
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
        if (this.stormId != null) {
            tag.putUUID(NBT_STORM, this.stormId);
        }
        if (this.stormPos != null) {
            tag.putLong(NBT_STORM_POS, this.stormPos.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.phase = tag.getInt(NBT_PHASE);
        this.disguised = tag.getBoolean(NBT_DISGUISED);
        this.finished = tag.getBoolean(NBT_FINISHED);
        if (tag.hasUUID(NBT_STORM)) {
            this.stormId = tag.getUUID(NBT_STORM);
        }
        if (tag.contains(NBT_STORM_POS)) {
            this.stormPos = BlockPos.of(tag.getLong(NBT_STORM_POS));
        }
        if (this.disguised) {
            this.phase = 0;
        } else if (this.phase < 1) {
            this.phase = 1;
        }
        if (!this.disguised) {
            this.addGoals();
        }
        if (this.phase == 2 && !this.finished) {
            // Restore the invisible shell that owns a living storm.
            this.setInvisible(true);
            this.noPhysics = true;
            this.setNoGravity(true);
            this.setNoAi(true);
            this.setInvulnerable(true);
        }
        this.refreshDimensions();
        this.bossEvent.setVisible(!this.disguised && this.phase < 2 && !this.finished);
        this.syncStage();
    }
}
