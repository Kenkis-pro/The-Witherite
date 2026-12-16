package com.thewitherite.item;

import com.google.common.base.Suppliers;
import com.thewitherite.registry.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

/**
 * Armor material for witherite. Roughly 1.5x the protection of netherite with
 * a high toughness and knockback resistance, and almost no other downside.
 */
public enum WitheriteArmorMaterial implements ArmorMaterial {
    INSTANCE;

    private static final int[] DURABILITY = {13, 15, 16, 11};
    private static final int[] PROTECTION = {5, 9, 7, 5};
    private static final Supplier<Ingredient> REPAIR = Suppliers.memoize(
            () -> Ingredient.of(ModItems.WITHERITE_INGOT.get()));

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return DURABILITY[type.getSlot().getIndex()] * 37;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return PROTECTION[type.getSlot().getIndex()];
    }

    @Override
    public int getEnchantmentValue() {
        return 22;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return REPAIR.get();
    }

    @Override
    public String getName() {
        return "witherite";
    }

    @Override
    public float getToughness() {
        return 4.5F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.2F;
    }
}
