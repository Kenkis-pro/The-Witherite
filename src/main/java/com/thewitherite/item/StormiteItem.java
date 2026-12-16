package com.thewitherite.item;

import com.thewitherite.event.StormTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class StormiteItem extends Item {
    public StormiteItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean active = level != null && StormTracker.isStormNearAnyPlayer(level);
        tooltip.add(Component.translatable(active
                        ? "tooltip.witherite.stormite.active"
                        : "tooltip.witherite.stormite.inactive")
                .withStyle(active ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.witherite.stormite.hint").withStyle(ChatFormatting.GRAY));
    }

    public static boolean isActive(Level level, net.minecraft.world.entity.Entity holder) {
        return level != null && holder != null && StormTracker.isStormNear(level, holder.position());
    }
}
