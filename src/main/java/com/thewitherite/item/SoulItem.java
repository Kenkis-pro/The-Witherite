package com.thewitherite.item;

import com.thewitherite.registry.ModEntities;
import com.thewitherite.registry.ModItems;
import com.thewitherite.storm.EnhancedStorms;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * A captured Reverse Wither Storm soul. There are four soul phases, each with
 * its own item and icon. A soul is bound to the player who captured it:
 * <ul>
 *     <li>only the owner can place it;</li>
 *     <li>if dropped, it flies back to its owner like a bound weapon;</li>
 *     <li>right-clicking places the Reverse Storm and consumes the soul.</li>
 * </ul>
 * The Reverse Storm itself gains a phase for every storm it devours; when all
 * storms in the dimension are gone it folds back into a soul of that phase.
 */
public class SoulItem extends Item {
    public static final int MAX_PHASE = 4;
    public static final String NBT_OWNER = "WitheriteSoulOwner";
    public static final String NBT_OWNER_NAME = "WitheriteSoulOwnerName";
    public static final String NBT_KILLS = "WitheriteSoulKills";

    private final int phase;

    public SoulItem(int phase, Properties properties) {
        super(properties);
        this.phase = Math.max(1, Math.min(MAX_PHASE, phase));
    }

    public int getPhase() {
        return this.phase;
    }

    public static ItemStack create(int phase, @Nullable UUID owner, @Nullable String ownerName, int kills) {
        ItemStack stack = new ItemStack(ModItems.soulForPhase(phase).get());
        CompoundTag tag = stack.getOrCreateTag();
        if (owner != null) {
            tag.putUUID(NBT_OWNER, owner);
            if (ownerName != null) {
                tag.putString(NBT_OWNER_NAME, ownerName);
            }
        }
        tag.putInt(NBT_KILLS, Math.max(0, kills));
        return stack;
    }

    public static boolean isSoul(ItemStack stack) {
        return stack.getItem() instanceof SoulItem;
    }

    @Nullable
    public static UUID getOwner(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.hasUUID(NBT_OWNER) ? tag.getUUID(NBT_OWNER) : null;
    }

    public static String getOwnerName(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getString(NBT_OWNER_NAME) : "";
    }

    public static int getKills(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt(NBT_KILLS) : 0;
    }

    public static boolean isBoundToOther(ItemStack stack, Player player) {
        UUID owner = getOwner(stack);
        return owner != null && !owner.equals(player.getUUID()) && !player.isCreative();
    }

    public static void bind(ItemStack stack, Player player) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.hasUUID(NBT_OWNER)) {
            tag.putUUID(NBT_OWNER, player.getUUID());
            tag.putString(NBT_OWNER_NAME, player.getGameProfile().getName());
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isBoundToOther(stack, player)) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("message.witherite.soul_not_owner")
                        .withStyle(ChatFormatting.RED), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide() && level instanceof ServerLevel server) {
            bind(stack, player);
            placeSoul(server, player, stack);
        }
        return InteractionResultHolder.success(stack);
    }

    private void placeSoul(ServerLevel level, Player player, ItemStack stack) {
        BlockPos spawnPos = findPlacement(level, player);
        WitherStormEntity storm = ModEntities.WITHERITE_WITHER_STORM.get().create(level);
        if (storm == null) {
            storm = WitherStormModEntityTypes.WITHER_STORM.get().create(level);
        }
        if (storm == null) {
            player.displayClientMessage(Component.translatable("message.witherite.soul_failed"), true);
            return;
        }
        storm.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                player.getYRot(), 0.0F);
        storm.setYBodyRot(player.getYRot());
        storm.setYHeadRot(player.getYRot());
        storm.setPersistenceRequired();
        level.addFreshEntity(storm);
        EnhancedStorms.enhanceExisting(level, storm, true);
        UUID owner = getOwner(stack);
        String ownerName = getOwnerName(stack);
        EnhancedStorms.initReverseSoulStorm(storm, owner != null ? owner : player.getUUID(),
                ownerName.isEmpty() ? player.getGameProfile().getName() : ownerName,
                this.phase, getKills(stack));

        level.playSound(null, spawnPos, WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(),
                SoundSource.BLOCKS, 4.0F, 0.8F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, spawnPos.getX() + 0.5D, spawnPos.getY() + 1.0D,
                spawnPos.getZ() + 0.5D, 80, 2.0D, 2.5D, 2.0D, 0.05D);
        player.displayClientMessage(Component.translatable("message.witherite.soul_placed", this.phase)
                .withStyle(ChatFormatting.DARK_PURPLE), true);
        if (!player.isCreative()) {
            stack.shrink(1);
        }
    }

    private static BlockPos findPlacement(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(12.0D));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) {
            BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
            return pos.above();
        }
        BlockPos base = player.blockPosition().relative(player.getDirection(), 8);
        return base.above(2);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        super.onCraftedBy(stack, level, player);
        if (!level.isClientSide()) {
            bind(stack, player);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide() && entity instanceof Player player && getOwner(stack) == null) {
            bind(stack, player);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.witherite.soul.phase", this.phase, MAX_PHASE)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        int kills = getKills(stack);
        tooltip.add(Component.translatable("tooltip.witherite.soul.kills", kills)
                .withStyle(ChatFormatting.GRAY));
        UUID owner = getOwner(stack);
        if (owner != null) {
            String name = getOwnerName(stack);
            tooltip.add(Component.translatable("tooltip.witherite.soul.bound",
                    name.isEmpty() ? owner.toString() : name).withStyle(ChatFormatting.DARK_PURPLE));
        } else {
            tooltip.add(Component.translatable("tooltip.witherite.soul.unbound")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable("tooltip.witherite.soul.hint").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return Rarity.EPIC;
    }

    // ------------------------------------------------------------------
    // Loyalty and pickup rules
    // ------------------------------------------------------------------

    public static void onPickup(EntityItemPickupEvent event) {
        ItemStack stack = event.getItem().getItem();
        if (isSoul(stack) && isBoundToOther(stack, event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /**
     * Moves dropped souls toward their owners and puts them back into the
     * owner's inventory when they arrive.
     */
    public static void tickDroppedSouls(ServerLevel level) {
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (!(entity instanceof ItemEntity itemEntity)) {
                continue;
            }
            ItemStack stack = itemEntity.getItem();
            if (!isSoul(stack)) {
                continue;
            }
            UUID ownerId = getOwner(stack);
            if (ownerId == null) {
                continue;
            }
            // A loyal soul never despawns while it is on its way back to its owner.
            itemEntity.setUnlimitedLifetime();
            itemEntity.setTarget(ownerId);
            net.minecraft.server.level.ServerPlayer owner =
                    level.getServer().getPlayerList().getPlayer(ownerId);
            if (owner == null || !owner.isAlive()) {
                itemEntity.setNoGravity(false);
                continue;
            }
            if (owner.level() != level) {
                // The soul is loyal across dimensions: deliver it directly.
                ItemStack copy = stack.copy();
                if (owner.getInventory().add(copy)) {
                    itemEntity.discard();
                } else {
                    owner.drop(copy, false);
                    itemEntity.discard();
                }
                continue;
            }
            itemEntity.setNoGravity(true);
            Vec3 target = owner.getEyePosition().subtract(0.0D, 0.4D, 0.0D);
            Vec3 delta = target.subtract(itemEntity.position());
            double distance = delta.length();
            if (distance < 2.2D) {
                ItemStack copy = stack.copy();
                boolean added = owner.getInventory().add(copy);
                if (added) {
                    itemEntity.discard();
                    owner.level().playSound(null, owner.blockPosition(), SoundEvents.ITEM_PICKUP,
                            SoundSource.PLAYERS, 0.6F, 1.1F);
                } else if (copy.getCount() < stack.getCount()) {
                    stack.setCount(copy.getCount());
                    itemEntity.setItem(stack);
                }
                continue;
            }
            Vec3 motion = delta.normalize().scale(Math.min(0.6D, 0.18D + distance * 0.025D));
            itemEntity.setDeltaMovement(motion);
            itemEntity.hurtMarked = true;
            itemEntity.hasImpulse = true;
        }
    }
}
