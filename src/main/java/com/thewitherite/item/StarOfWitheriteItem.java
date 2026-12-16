package com.thewitherite.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Star of Witherite - the core ingredient that unlocks the crafting recipe
 * of the Reverse Command Block. It only drops from the Storm Star Symbiont,
 * the hidden super-boss of the Witherite Dimension.
 */
public class StarOfWitheriteItem extends Item {
    public StarOfWitheriteItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return Rarity.EPIC;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.witherite.star_of_witherite").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.witherite.star_of_witherite.hint").withStyle(ChatFormatting.GRAY));
    }
}
