package com.thewitherite.item;

import com.thewitherite.WitheriteMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Witherite armor item.
 *
 * <p>Vanilla 1.20.1 resolves the worn-armor texture as
 * {@code minecraft:textures/models/armor/<material_name>_layer_<1|2>.png}, which
 * points into the {@code minecraft} namespace. A modded material therefore gets
 * no texture at all (the classic "invisible armor in third person" bug). This
 * subclass overrides {@code getArmorTexture} so the texture is loaded from the
 * {@code witherite} namespace instead.</p>
 */
public class WitheriteArmorItem extends ArmorItem {
    private static final String LAYER_1 = "textures/models/armor/witherite_layer_1.png";
    private static final String LAYER_2 = "textures/models/armor/witherite_layer_2.png";

    public WitheriteArmorItem(ArmorMaterial material, ArmorItem.Type type, Properties properties) {
        super(material, type, properties);
    }

    @Nullable
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        // Leggings use layer 2; helmet, chestplate and boots use layer 1.
        String path = getType() == ArmorItem.Type.LEGGINGS ? LAYER_2 : LAYER_1;
        return WitheriteMod.MOD_ID + ":" + path;
    }
}
