package com.thewitherite.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Raw witherite metal. Ingots are cast from one netherite scrap and two
 * witherite; the ingot itself is the crafting material for the armor, tools
 * and the beacon fuel.
 */
public class WitheriteIngotItem extends Item {
    public WitheriteIngotItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.witherite.witherite_ingot").withStyle(ChatFormatting.DARK_PURPLE));
    }
}