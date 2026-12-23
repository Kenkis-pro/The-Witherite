package com.thewitherite.item;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.ToolAction;

/** Command Witherite axe that can damage CWSM's command block. */
public class CommandWitheriteAxeItem extends AxeItem {
    public CommandWitheriteAxeItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction toolAction) {
        return CommandToolAbility.canPerform(toolAction) || super.canPerformAction(stack, toolAction);
    }
}
