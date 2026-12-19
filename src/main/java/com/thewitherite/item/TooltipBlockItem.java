package com.thewitherite.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.List;

/** A block item with a one-line lore tooltip and an optional gray hint line. */
public class TooltipBlockItem extends BlockItem {
    private final String tooltipKey;
    private final String hintKey;

    public TooltipBlockItem(Block block, Properties properties, String tooltipKey, @Nullable String hintKey) {
        super(block, properties);
        this.tooltipKey = tooltipKey;
        this.hintKey = hintKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (this.hintKey != null) {
            tooltip.add(Component.translatable(this.hintKey).withStyle(ChatFormatting.GRAY));
        }
    }
}
