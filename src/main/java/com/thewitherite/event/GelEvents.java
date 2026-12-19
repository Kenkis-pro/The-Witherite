package com.thewitherite.event;

import com.thewitherite.block.GelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Server-side movement rules for the four gels.
 *
 * <p>Per-entity state (bounce cooldown and the sticky gel tether) is stored in
 * the entity's persistent data so that it survives save/load and needs no
 * extra entity attachments.</p>
 */
public final class GelEvents {
    private static final String TAG_BOUNCE = "WitheriteGelBounce";
    private static final String TAG_TETHER = "WitheriteGelTether";
    private static final String TAG_TETHER_X = "WitheriteGelTetherX";
    private static final String TAG_TETHER_Y = "WitheriteGelTetherY";
    private static final String TAG_TETHER_Z = "WitheriteGelTetherZ";
    private static final String TAG_TETHER_DELAY = "WitheriteGelTetherDelay";
    /** Ticks the entity keeps its outward bounce before the sticky gel yanks it back. */
    private static final int TETHER_FLIGHT_TICKS = 5;
    /** Total tether lifetime in ticks. */
    private static final int TETHER_TICKS = 26;

    public GelEvents() {
    }

    /** Called from {@link GelBlock#entityInside}. */
    public static void onInside(GelBlock.Kind kind, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        living.resetFallDistance();
        if (kind.isRepulsion()) {
            maybeBounce(kind, (ServerLevel) level, pos, living, level.getGameTime());
        } else {
            // Speed gels also make you hop a tiny bit on touch so you know they are there.
            applySpeed(living, kind);
        }
    }

    /** Called from {@link GelBlock#stepOn} when an entity lands on a gel. */
    public static void onLand(GelBlock.Kind kind, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        living.resetFallDistance();
        if (kind.isRepulsion()) {
            maybeBounce(kind, (ServerLevel) level, pos, living, level.getGameTime());
        }
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity.isSpectator()) {
            return;
        }
        Level level = entity.level();
        CompoundTag data = entity.getPersistentData();
        long now = level.getGameTime();

        // 1. Sticky repulsion gel: while tethered, pull the entity back to the gel.
        int tether = data.getInt(TAG_TETHER);
        if (tether > 0) {
            if (entity.isShiftKeyDown() || entity instanceof Player player && player.isSpectator()) {
                clearTether(data, now);
            } else {
                int delay = data.getInt(TAG_TETHER_DELAY);
                if (delay > 0) {
                    // Let the bounce carry the entity away before pulling it back.
                    data.putInt(TAG_TETHER_DELAY, delay - 1);
                    if (tether <= 1) {
                        clearTether(data, now);
                    } else {
                        data.putInt(TAG_TETHER, tether - 1);
                    }
                    return;
                }
                Vec3 anchor = new Vec3(data.getDouble(TAG_TETHER_X), data.getDouble(TAG_TETHER_Y),
                        data.getDouble(TAG_TETHER_Z));
                Vec3 delta = anchor.subtract(entity.position());
                double distance = delta.length();
                if (distance <= 0.8D || tether <= 1) {
                    clearTether(data, now);
                } else {
                    double strength = Math.min(0.44D, 0.13D + distance * 0.06D);
                    Vec3 pull = delta.normalize().scale(strength);
                    entity.setDeltaMovement(pull.x, pull.y * 0.9D, pull.z);
                    entity.hurtMarked = true;
                    entity.hasImpulse = true;
                    entity.resetFallDistance();
                    data.putInt(TAG_TETHER, tether - 1);
                    if (level instanceof ServerLevel server && tether % 5 == 0) {
                        server.sendParticles(ParticleTypes.ENTITY_EFFECT, entity.getX(), entity.getY() + 0.4D,
                                entity.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
                    }
                    return;
                }
            }
        }

        // 2. Which gel is the entity standing on?
        BlockPos feetPos = BlockPos.containing(entity.getX(),
                entity.getBoundingBox().minY + 0.02D, entity.getZ());
        BlockState state = level.getBlockState(feetPos);
        if (!(state.getBlock() instanceof GelBlock gel)) {
            return;
        }
        GelBlock.Kind kind = gel.kind();
        if (kind.isSpeed()) {
            applySpeed(entity, kind);
        } else if (kind.isRepulsion()) {
            maybeBounce(kind, (ServerLevel) level, feetPos, entity, now);
        }
    }

    private static void clearTether(CompoundTag data, long now) {
        data.remove(TAG_TETHER);
        data.putLong(TAG_BOUNCE, now + 18L);
    }

    private static void applySpeed(LivingEntity entity, GelBlock.Kind kind) {
        MobEffectInstance current = entity.getEffect(MobEffects.MOVEMENT_SPEED);
        int amplifier = kind.speedAmplifier();
        if (current == null || current.getAmplifier() < amplifier || current.getDuration() < 8) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 16, amplifier,
                    false, false, true));
        }

        // Slide the entity along its facing direction, building speed up to the gel cap.
        Vec3 look = entity.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        double flatLength = flat.length();
        if (flatLength < 0.05D) {
            return;
        }
        flat = flat.scale(1.0D / flatLength);
        Vec3 velocity = entity.getDeltaMovement();
        double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        double target = Math.min(kind.maxSpeed(), Math.max(horizontal * 1.06D + 0.014D, 0.05D));

        Vec3 direction;
        if (horizontal > 0.03D) {
            Vec3 motion = new Vec3(velocity.x / horizontal, 0.0D, velocity.z / horizontal);
            direction = motion.scale(0.6D).add(flat.scale(0.4D));
            double length = direction.length();
            if (length > 0.01D) {
                direction = direction.scale(1.0D / length);
            } else {
                direction = flat;
            }
        } else {
            direction = flat;
        }
        Vec3 pushed = direction.scale(target);
        double vy = velocity.y;
        if (kind == GelBlock.Kind.WITHERITE_SPEED) {
            // Adhesion: you stay glued to the gel - no launches or knock-ups while standing on it.
            vy = Math.min(vy, 0.08D);
            entity.resetFallDistance();
        }
        entity.setDeltaMovement(pushed.x, vy, pushed.z);
        entity.hurtMarked = true;
        entity.hasImpulse = true;
    }

    private static void maybeBounce(GelBlock.Kind kind, ServerLevel level, BlockPos pos,
                                    LivingEntity entity, long now) {
        CompoundTag data = entity.getPersistentData();
        long nextBounce = data.getLong(TAG_BOUNCE);
        if (now < nextBounce) {
            return;
        }
        // Only bounce when touching or descending onto the gel, never mid-jump away from it.
        if (data.getInt(TAG_TETHER) > 0) {
            return;
        }
        double dx = entity.getX() - (pos.getX() + 0.5D);
        double dz = entity.getZ() - (pos.getZ() + 0.5D);
        Vec3 outward;
        if (dx * dx + dz * dz > 0.01D) {
            outward = new Vec3(dx, 0.0D, dz).normalize();
        } else {
            Vec3 look = entity.getLookAngle();
            outward = new Vec3(look.x, 0.0D, look.z);
            if (outward.lengthSqr() < 0.001D) {
                outward = new Vec3(0.0D, 0.0D, 1.0D);
            } else {
                outward = outward.normalize();
            }
        }
        double push = kind.pushPower();
        entity.setDeltaMovement(outward.x * push, kind.bouncePower(), outward.z * push);
        entity.hurtMarked = true;
        entity.hasImpulse = true;
        entity.resetFallDistance();
        data.putLong(TAG_BOUNCE, now + (kind.isSticky() ? 12L : 9L));
        level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 0.55F,
                kind.isSticky() ? 0.7F : 1.1F);
        if (kind.isSticky()) {
            // Remember where to pull the entity back to.
            data.putInt(TAG_TETHER, TETHER_TICKS);
            data.putInt(TAG_TETHER_DELAY, TETHER_FLIGHT_TICKS);
            data.putDouble(TAG_TETHER_X, pos.getX() + 0.5D);
            data.putDouble(TAG_TETHER_Y, pos.getY() + 0.3D);
            data.putDouble(TAG_TETHER_Z, pos.getZ() + 0.5D);
        }
        level.sendParticles(ParticleTypes.ITEM_SLIME, entity.getX(), entity.getY() + 0.2D, entity.getZ(),
                4, 0.2D, 0.05D, 0.2D, 0.02D);
    }
}
