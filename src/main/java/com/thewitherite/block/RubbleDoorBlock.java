package com.thewitherite.block;

import com.thewitherite.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The unbreakable doors of the rubble dungeon. Without a debris key in the
 * player's inventory they simply refuse to move.
 */
public class RubbleDoorBlock extends DoorBlock {
    public RubbleDoorBlock(Properties properties, BlockSetType setType) {
        super(properties, setType);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, net.minecraft.core.BlockPos pos) {
        return 0.0F;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, net.minecraft.core.BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        boolean hasKey = player.getAbilities().instabuild
                || player.getInventory().contains(new ItemStack(ModItems.DEBRIS_KEY.get()));
        if (!hasKey) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.witherite.key_required"), true);
            }
            return InteractionResult.FAIL;
        }
        // The door uses an iron block set, so the vanilla hand interaction refuses
        // to open it. Toggle it ourselves once the key requirement is satisfied.
        if (!level.isClientSide) {
            this.setOpen(player, level, state, pos, !state.getValue(OPEN));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.witherite.rubble_door").withStyle(ChatFormatting.GRAY));
    }
}
