package com.thewitherite.item;

import com.thewitherite.registry.ModItems;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Tool tier for witherite. Sits one step above netherite: more durability,
 * faster mining, more attack damage and a higher enchantability.
 */
public final class WitheriteTier implements Tier {
    public static final WitheriteTier INSTANCE = new WitheriteTier();

    private WitheriteTier() {
    }

    @Override
    public int getUses() {
        return 3200;
    }

    @Override
    public float getSpeed() {
        return 11.0F;
    }

    @Override
    public float getAttackDamageBonus() {
        return 5.0F;
    }

    @Override
    public int getLevel() {
        return 5;
    }

    @Override
    public int getEnchantmentValue() {
        return 22;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModItems.WITHERITE_INGOT.get());
    }
}
