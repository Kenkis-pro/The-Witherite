package com.thewitherite.item;

import com.thewitherite.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A festive present dropped by monsters while Christmas mode is active.
 * Right-clicking opens it and gives a random holiday treat or gift.
 */
public class HolidayGiftItem extends Item {
    public HolidayGiftItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel server) {
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            ItemStack gift = randomGift(server);
            player.getInventory().placeItemBackInInventory(gift);
            server.playSound(null, player.blockPosition(), SoundEvents.CHEST_OPEN, SoundSource.PLAYERS,
                    0.8F, 1.25F);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 0.9D,
                    player.getZ(), 14, 0.45D, 0.4D, 0.45D, 0.0D);
            player.displayClientMessage(Component.translatable("message.witherite.gift_opened",
                    gift.getHoverName()).withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResultHolder.success(stack);
    }

    private static ItemStack randomGift(ServerLevel server) {
        int roll = server.random.nextInt(100);
        if (roll < 26) {
            return new ItemStack(ModItems.CANDY_CANE.get(), 1 + server.random.nextInt(4));
        }
        if (roll < 46) {
            return new ItemStack(Items.COOKIE, 2 + server.random.nextInt(5));
        }
        if (roll < 60) {
            return new ItemStack(Items.SWEET_BERRIES, 2 + server.random.nextInt(4));
        }
        if (roll < 68) {
            return new ItemStack(Items.PUMPKIN_PIE, 1 + server.random.nextInt(2));
        }
        if (roll < 76) {
            return new ItemStack(Items.GOLD_INGOT, 1 + server.random.nextInt(2));
        }
        if (roll < 84) {
            return new ItemStack(Items.IRON_INGOT, 1 + server.random.nextInt(3));
        }
        if (roll < 89) {
            return new ItemStack(Items.EMERALD, 1);
        }
        if (roll < 93) {
            return new ItemStack(Items.DIAMOND, 1);
        }
        if (roll < 96) {
            return new ItemStack(ModItems.WITHERITE.get(), 1 + server.random.nextInt(2));
        }
        if (roll < 98) {
            return new ItemStack(ModItems.STORMITE.get(), 1);
        }
        return new ItemStack(Items.NAME_TAG, 1);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.witherite.holiday_gift").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.witherite.holiday_gift.hint").withStyle(ChatFormatting.GRAY));
    }
}
