package com.thewitherite.event;

import com.thewitherite.item.WitheriteAppleItem;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Permanent wither immunity granted by the witherite apple. The flag lives in
 * the player's persistent data, so it survives death and relogging.
 */
public final class AppleEffects {
    @SubscribeEvent
    public void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() != MobEffects.WITHER) {
            return;
        }
        if (event.getEntity() instanceof Player player
                && player.getPersistentData().getBoolean(WitheriteAppleItem.NBT_IMMUNE)) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        boolean immune = event.getOriginal().getPersistentData().getBoolean(WitheriteAppleItem.NBT_IMMUNE);
        if (immune) {
            event.getEntity().getPersistentData().putBoolean(WitheriteAppleItem.NBT_IMMUNE, true);
        }
    }
}
