package com.thewitherite.event;

import com.thewitherite.registry.ModItems;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Seasonal drops: while Christmas mode is active, hostile monsters have a
 * chance to drop candy canes or wrapped holiday gifts.
 */
public final class ChristmasEvents {
    public ChristmasEvents() {
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Monster monster)) {
            return;
        }
        if (!(monster.level() instanceof ServerLevel level)) {
            return;
        }
        if (!WitheriteWorldData.christmasActive(level)) {
            return;
        }
        double roll = level.random.nextDouble();
        ItemStack drop = ItemStack.EMPTY;
        if (roll < 0.12D) {
            drop = new ItemStack(ModItems.HOLIDAY_GIFT.get());
        } else if (roll < 0.40D) {
            drop = new ItemStack(ModItems.CANDY_CANE.get(), 1 + level.random.nextInt(2));
        }
        if (!drop.isEmpty()) {
            ItemEntity item = new ItemEntity(level, monster.getX(), monster.getY() + 0.5D, monster.getZ(), drop);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
    }
}
