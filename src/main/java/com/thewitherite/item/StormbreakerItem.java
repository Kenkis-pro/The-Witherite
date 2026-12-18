package com.thewitherite.item;

import com.thewitherite.storm.EnhancedStorms;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Stormbreaker ("Бурелом"), a shoulder-fired siege weapon.
 *
 * <p>It has to be charged for {@link #CHARGE_TICKS} ticks. When the charge is
 * released the shot travels in a straight line and stuns every Wither Storm
 * head it passes through for {@link #STUN_TICKS} ticks. The recoil engulfing
 * the shooter is intentionally violent, but only when the muzzle is pressed
 * directly against a wall: firing in the open - even while standing on the
 * ground - is safe. After a shot the weapon needs {@link #COOLDOWN_TICKS} ticks
 * to recharge.</p>
 */
public class StormbreakerItem extends Item {
    public static final int CHARGE_TICKS = 100;
    public static final int COOLDOWN_TICKS = 200;
    public static final int STUN_TICKS = 20 * 20;
    public static final double RANGE = 96.0D;
    public static final float RECOIL_POWER = 5.0F;
    /** How close the wall has to be for the recoil explosion to trigger. */
    public static final double POINT_BLANK_DISTANCE = 2.25D;

    public StormbreakerItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return;
        }
        int charge = this.getUseDuration(stack) - timeLeft;
        if (charge < CHARGE_TICKS) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("message.witherite.stormbreaker_not_ready",
                        Math.max(0, (CHARGE_TICKS - charge + 19) / 20)).withStyle(ChatFormatting.GRAY), true);
            }
            return;
        }
        if (level.isClientSide()) {
            player.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.6F);
            return;
        }
        this.fire(level, player, stack);
    }

    private void fire(Level level, Player player, ItemStack stack) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();

        // Reliable beam: tests the storm body and every head along the ray.
        EnhancedStorms.stunAlongRay(level, start, direction, RANGE);
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 4.0F, 0.7F);

        // Only a solid block directly in front of the muzzle triggers the
        // recoil detonation. Standing on the ground is no longer enough.
        Vec3 reach = start.add(direction.scale(POINT_BLANK_DISTANCE + 0.25D));
        BlockHitResult hit = level.clip(new ClipContext(start, reach, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        boolean wallPointBlank = hit.getType() == HitResult.Type.BLOCK
                && hit.getLocation().distanceToSqr(start) <= POINT_BLANK_DISTANCE * POINT_BLANK_DISTANCE;
        if (wallPointBlank) {
            level.explode(player, player.getX(), player.getY(), player.getZ(), RECOIL_POWER,
                    Level.ExplosionInteraction.TNT);
            if (!player.isCreative()) {
                player.hurt(player.damageSources().explosion(player, player), 10.0F);
                player.setSecondsOnFire(5);
            }
            player.push(direction.x * -1.2D, 0.6D, direction.z * -1.2D);
        }

        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.witherite.stormbreaker").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.witherite.stormbreaker.charge", CHARGE_TICKS / 20)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.witherite.stormbreaker.cooldown", COOLDOWN_TICKS / 20)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.witherite.stormbreaker.stun", STUN_TICKS / 20)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.witherite.stormbreaker.recoil").withStyle(ChatFormatting.DARK_RED));
    }
}
