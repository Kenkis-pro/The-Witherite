package com.thewitherite.portal;

import com.thewitherite.block.GelBlock;
import com.thewitherite.block.PortalGunPortalBlock;
import com.thewitherite.block.entity.PortalGunPortalBlockEntity;
import com.thewitherite.config.WitheriteConfig;
import com.thewitherite.item.PortalGunItem;
import com.thewitherite.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Server-side rules of the Handheld Portal Device: travelling between the two
 * linked portals, absorbing the gel modifier and the Burewitherite chrono slow.
 */
public final class PortalGunManager {
    private static final String TAG_TELEPORT_COOLDOWN = "WitheritePortalCooldown";

    private PortalGunManager() {
    }

    /** Called from {@link PortalGunPortalBlock#entityInside}. */
    public static void onEntityInside(ServerLevel level, BlockPos pos, Entity entity) {
        if (entity.isSpectator() || entity.isPassenger()) {
            return;
        }
        long now = level.getGameTime();
        CompoundTag data = entity.getPersistentData();
        if (data.getLong(TAG_TELEPORT_COOLDOWN) > now) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof PortalGunPortalBlockEntity source)) {
            return;
        }
        BlockPos linked = source.getLinked();
        if (linked.equals(BlockPos.ZERO)) {
            return;
        }
        if (!(level.getBlockEntity(linked) instanceof PortalGunPortalBlockEntity other)) {
            return;
        }
        int half = source.getHalf();
        BlockPos exitPos = half == 0 ? other.getLinked() : other.getLinkedSecondary();
        if (exitPos.equals(BlockPos.ZERO) || !(level.getBlockState(exitPos).getBlock() instanceof PortalGunPortalBlock)) {
            exitPos = linked;
        }
        Direction exitNormal = other.getNormal();
        Vec3 out = new Vec3(exitNormal.getStepX(), exitNormal.getStepY(), exitNormal.getStepZ());
        double relativeY = entity.getY() - pos.getY();
        double ex = exitPos.getX() + 0.5D + out.x * 0.62D;
        double ey = exitPos.getY() + Math.max(-0.2D, Math.min(0.85D, relativeY)) + (exitNormal == Direction.UP ? 0.1D : 0.0D);
        double ez = exitPos.getZ() + 0.5D + out.z * 0.62D;

        Vec3 velocity = entity.getDeltaMovement();
        GelBlock.Kind gel = PortalGunItem.gelKind(other.getGel());
        if (gel != null && WitheriteConfig.gelModifierEffects()) {
            applyGelExit(entity, gel, out, now);
        } else if (WitheriteConfig.portalPreserveMomentum()) {
            entity.setDeltaMovement(velocity.add(out.scale(0.42D)));
        } else {
            entity.setDeltaMovement(out.scale(0.45D));
        }
        // A repulsion gel portal always throws you out of the exit.
        if (gel != null && gel.isRepulsion() && WitheriteConfig.gelModifierEffects()) {
            Vec3 current = entity.getDeltaMovement();
            double up = Math.max(current.y, gel.bouncePower() + 0.08D);
            entity.setDeltaMovement(current.x + out.x * gel.pushPower(), up, current.z + out.z * gel.pushPower());
        }
        float yaw = entity.getYRot();
        float pitch = entity.getXRot();
        if (entity instanceof ServerPlayer player) {
            player.teleportTo(level, ex, ey, ez, yaw, pitch);
        } else {
            entity.moveTo(ex, ey, ez, yaw, pitch);
        }
        entity.setDeltaMovement(entity.getDeltaMovement());
        entity.hasImpulse = true;
        entity.hurtMarked = true;
        entity.resetFallDistance();
        data.putLong(TAG_TELEPORT_COOLDOWN, now + WitheriteConfig.portalTeleportCooldown());

        level.playSound(null, exitPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.75F,
                source.getColor() == 0 ? 1.35F : 0.85F);
        if (WitheriteConfig.portalParticles()) {
            level.sendParticles(gel != null ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.PORTAL,
                    ex, ey + 0.8D, ez, 18, 0.25D, 0.5D, 0.25D, 0.08D);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, ex - out.x * 0.6D, ey + 0.8D, ez - out.z * 0.6D,
                    10, 0.2D, 0.45D, 0.2D, 0.02D);
        }
    }

    private static void applyGelExit(Entity entity, GelBlock.Kind gel, Vec3 out, long now) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        int duration = WitheriteConfig.gelModifierDuration();
        if (gel.isSpeed()) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, gel.speedAmplifier(),
                    false, true, true));
            Vec3 velocity = living.getDeltaMovement();
            living.setDeltaMovement(velocity.x + out.x * gel.maxSpeed() * 0.85D,
                    Math.max(velocity.y, 0.12D),
                    velocity.z + out.z * gel.maxSpeed() * 0.85D);
            living.hurtMarked = true;
        } else if (gel.isRepulsion()) {
            living.addEffect(new MobEffectInstance(MobEffects.JUMP, duration, 3, false, true, true));
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, Math.min(duration, 80), 0, false, true, true));
        }
        living.resetFallDistance();
    }

    /** Active Burewitherite chrono slow: slows every hostile creature around the player. */
    public static void activateChrono(ServerPlayer player, ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        long now = player.level().getGameTime();
        long ready = tag.getLong(PortalGunItem.TAG_CHRONO_READY);
        if (now < ready) {
            long seconds = Math.max(1L, (ready - now + 19L) / 20L);
            player.displayClientMessage(Component.translatable("message.witherite.portal_gun.chrono_cooldown", seconds)
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        int duration = WitheriteConfig.burewitheriteChronoSeconds() * 20;
        int radius = WitheriteConfig.burewitheriteChronoRadius();
        tag.putLong(PortalGunItem.TAG_CHRONO_READY, now + WitheriteConfig.burewitheriteChronoCooldown() * 20L);
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        AABB box = player.getBoundingBox().inflate(radius);
        int affected = 0;
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && !(e instanceof Player))) {
            if (living.distanceToSqr(player) <= (double) radius * radius) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 5,
                        false, true, true));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 1,
                        false, true, true));
                living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, 2,
                        false, true, true));
                affected++;
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.1F, 0.55F);
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 0.6F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                60, radius * 0.45D, 0.6D, radius * 0.45D, 0.02D);
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2D, player.getZ(),
                45, radius * 0.35D, 0.8D, radius * 0.35D, 0.01D);
        ModNetwork.broadcastTimeSlow(level.getServer(), duration, radius);
        player.displayClientMessage(Component.translatable("message.witherite.portal_gun.chrono_active", affected)
                .withStyle(ChatFormatting.AQUA), true);
    }
}
