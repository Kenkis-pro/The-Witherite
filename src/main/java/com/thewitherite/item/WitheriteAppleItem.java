package com.thewitherite.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The witherite apple. Eating it permanently grants a set of buffs and makes
 * the player immune to the wither effect forever.
 *
 * <p>Infinite effects are requested with a duration of {@link MobEffectInstance#INFINITE_DURATION}
 * so that they never run out, and the immunity flag is stored in the player's
 * persistent data so that it survives death and relogging.</p>
 */
public class WitheriteAppleItem extends Item {
    /** Persistent-data flag that marks a player as wither-immune. */
    public static final String NBT_IMMUNE = "WitheriteWitherImmune";

    public WitheriteAppleItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (level.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return result;
        }
        applyPermanentBuffs(player);
        player.getPersistentData().putBoolean(NBT_IMMUNE, true);
        player.displayClientMessage(Component.translatable("message.witherite.apple_consumed")
                .withStyle(ChatFormatting.DARK_PURPLE), false);
        return result;
    }

    private static void applyPermanentBuffs(ServerPlayer player) {
        // Vanilla treats any negative duration as "infinite".
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION, 1,
                false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 1,
                false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION, 1,
                false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, MobEffectInstance.INFINITE_DURATION, 0,
                false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0,
                false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0,
                false, false, true));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.witherite.witherite_apple").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.witherite.witherite_apple.immune").withStyle(ChatFormatting.GRAY));
    }
}
