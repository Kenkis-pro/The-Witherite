package com.thewitherite.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.ToolAction;

/** Command Witherite shovel that can damage CWSM's command block. */
public class CommandWitheriteShovelItem extends ShovelItem {
    public CommandWitheriteShovelItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction toolAction) {
        return CommandToolAbility.canPerform(toolAction) || super.canPerformAction(stack, toolAction);
    }
}
