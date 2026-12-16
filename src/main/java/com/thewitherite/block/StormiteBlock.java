package com.thewitherite.block;

import com.thewitherite.event.StormTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Dormant stormite cannot be broken at all. As soon as a Wither Storm walks
 * within 1000 blocks on the X/Z plane the crystal wakes up and becomes mineable.
 */
public class StormiteBlock extends Block {
    public StormiteBlock(Properties properties) {
        super(properties);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.isCreative() && !isActive(level, pos)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    /** In the Witherite Dimension stormite is always awake; elsewhere it needs a storm. */
    private static boolean isActive(BlockGetter level, BlockPos pos) {
        if (level instanceof Level realLevel
                && realLevel.dimension().equals(com.thewitherite.world.WitheriteDimension.KEY)) {
            return true;
        }
        return StormTracker.isStormNear(level, pos);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        boolean active = level instanceof Level realLevel && StormTracker.isStormNearAnyPlayer(realLevel);
        tooltip.add(Component.translatable(active
                        ? "tooltip.witherite.stormite.active"
                        : "tooltip.witherite.stormite.inactive")
                .withStyle(active ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
    }
}
