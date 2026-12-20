package com.thewitherite.item;

import com.thewitherite.block.GelBlock;
import com.thewitherite.config.WitheriteConfig;
import com.thewitherite.portal.PortalGunManager;
import com.thewitherite.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

/**
 * Handheld Portal Device. Right-click fires the blue portal, Shift + right-click
 * the orange portal. Modifiers can be installed from the offhand with Shift +
 * right-click: any gel (the portal carries its movement property), Witherite
 * (place on non-white surfaces) and Stormite / Burewitherite (festive look,
 * passive time field and an active chrono slow on Shift + right-click in air).
 */
public class PortalGunItem extends Item {
    public static final String TAG_GEL = "WitheriteGel";
    public static final String TAG_WITHERITE = "WitheriteCore";
    public static final String TAG_BURE = "BurewitheriteCore";
    public static final String TAG_CHRONO_READY = "WitheriteChronoReady";
    public static final String TAG_HAS_A = "HasPortalA";
    public static final String TAG_HAS_B = "HasPortalB";
    public static final String TAG_A0 = "PortalA0";
    public static final String TAG_A1 = "PortalA1";
    public static final String TAG_ADIM = "PortalADim";
    public static final String TAG_B0 = "PortalB0";
    public static final String TAG_B1 = "PortalB1";
    public static final String TAG_BDIM = "PortalBDim";

    private static final Set<net.minecraft.world.level.block.Block> WHITE_SURFACES = Set.of(
            Blocks.WHITE_CONCRETE, Blocks.WHITE_CONCRETE_POWDER, Blocks.WHITE_WOOL, Blocks.WHITE_CARPET,
            Blocks.WHITE_STAINED_GLASS, Blocks.WHITE_STAINED_GLASS_PANE, Blocks.WHITE_TERRACOTTA,
            Blocks.WHITE_GLAZED_TERRACOTTA, Blocks.WHITE_SHULKER_BOX, Blocks.QUARTZ_BLOCK,
            Blocks.SMOOTH_QUARTZ, Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BRICKS, Blocks.QUARTZ_PILLAR,
            Blocks.SMOOTH_QUARTZ_SLAB, Blocks.SMOOTH_QUARTZ_STAIRS, Blocks.QUARTZ_SLAB, Blocks.QUARTZ_STAIRS,
            Blocks.SNOW_BLOCK, Blocks.SNOW, Blocks.CALCITE, Blocks.DIORITE, Blocks.POLISHED_DIORITE,
            Blocks.IRON_BLOCK, Blocks.SEA_LANTERN, Blocks.PEARLESCENT_FROGLIGHT, Blocks.BONE_BLOCK,
            Blocks.SMOOTH_STONE, Blocks.SMOOTH_STONE_SLAB, Blocks.POLISHED_ANDESITE);

    public PortalGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!WitheriteConfig.enablePortalGun()) {
            return InteractionResultHolder.pass(stack);
        }
        boolean act = player.isShiftKeyDown()
                && (isModifierItem(player.getOffhandItem()) && WitheriteConfig.enablePortalGunModifiers()
                || stack.getOrCreateTag().getBoolean(TAG_BURE) && WitheriteConfig.enablePortalGunModifiers());
        if (level.isClientSide) {
            return act ? InteractionResultHolder.success(stack) : InteractionResultHolder.pass(stack);
        }
        this.handle((ServerLevel) level, (ServerPlayer) player, hand, stack, null);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!WitheriteConfig.enablePortalGun()) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        this.handle((ServerLevel) context.getLevel(), (ServerPlayer) player, context.getHand(), stack,
                context.getLevel().clip(new ClipContext(player.getEyePosition(),
                        player.getEyePosition().add(player.getLookAngle().scale(WitheriteConfig.portalGunRange())),
                        ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player)));
        return InteractionResult.CONSUME;
    }

    private void handle(ServerLevel level, ServerPlayer player, InteractionHand hand, ItemStack stack,
                        @Nullable BlockHitResult hit) {
        boolean sneaking = player.isShiftKeyDown();
        ItemStack offhand = player.getOffhandItem();
        if (sneaking && WitheriteConfig.enablePortalGunModifiers() && isModifierItem(offhand)) {
            this.installModifier(player, stack, offhand);
            return;
        }
        if (hit == null && sneaking && stack.getOrCreateTag().getBoolean(TAG_BURE)
                && WitheriteConfig.enablePortalGunModifiers()) {
            PortalGunManager.activateChrono(player, stack);
            return;
        }
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(Component.translatable("message.witherite.portal_gun.no_target")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return;
        }
        int color = sneaking ? 1 : 0;
        if (!this.firePortal(level, player, stack, hit, color)) {
            return;
        }
        int cooldown = WitheriteConfig.portalGunCooldown();
        if (cooldown > 0) {
            player.getCooldowns().addCooldown(this, cooldown);
        }
    }

    private void installModifier(ServerPlayer player, ItemStack gun, ItemStack modifier) {
        CompoundTag tag = gun.getOrCreateTag();
        Component name;
        if (modifier.is(ModItems.SPEED_GEL_ITEM.get()) || modifier.is(ModItems.REPULSION_GEL_ITEM.get())
                || modifier.is(ModItems.WITHERITE_SPEED_GEL_ITEM.get())
                || modifier.is(ModItems.WITHERITE_REPULSION_GEL_ITEM.get())) {
            int kind = gelKindIndex(modifier);
            tag.putInt(TAG_GEL, kind);
            name = Component.translatable("item.witherite." + gelItemId(kind));
        } else if (modifier.is(ModItems.WITHERITE.get()) || modifier.is(ModItems.WITHERITE_INGOT.get())) {
            tag.putBoolean(TAG_WITHERITE, true);
            name = Component.translatable("item.witherite.witherite");
        } else if (modifier.is(ModItems.STORMITE.get())) {
            tag.putBoolean(TAG_BURE, true);
            name = Component.translatable("item.witherite.stormite");
        } else {
            return;
        }
        if (!player.isCreative()) {
            modifier.shrink(1);
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.displayClientMessage(Component.translatable("message.witherite.portal_gun.modifier_installed", name)
                .withStyle(ChatFormatting.AQUA), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    public static boolean isModifierItem(ItemStack stack) {
        return stack.is(ModItems.SPEED_GEL_ITEM.get()) || stack.is(ModItems.REPULSION_GEL_ITEM.get())
                || stack.is(ModItems.WITHERITE_SPEED_GEL_ITEM.get())
                || stack.is(ModItems.WITHERITE_REPULSION_GEL_ITEM.get())
                || stack.is(ModItems.WITHERITE.get()) || stack.is(ModItems.WITHERITE_INGOT.get())
                || stack.is(ModItems.STORMITE.get());
    }

    public static int gelKindIndex(ItemStack stack) {
        if (stack.is(ModItems.SPEED_GEL_ITEM.get())) {
            return 1;
        }
        if (stack.is(ModItems.REPULSION_GEL_ITEM.get())) {
            return 2;
        }
        if (stack.is(ModItems.WITHERITE_SPEED_GEL_ITEM.get())) {
            return 3;
        }
        if (stack.is(ModItems.WITHERITE_REPULSION_GEL_ITEM.get())) {
            return 4;
        }
        return 0;
    }

    public static String gelItemId(int gel) {
        return switch (gel) {
            case 1 -> "speed_gel";
            case 2 -> "repulsion_gel";
            case 3 -> "witherite_speed_gel";
            case 4 -> "witherite_repulsion_gel";
            default -> "none";
        };
    }

    public static GelBlock.Kind gelKind(int gel) {
        return switch (gel) {
            case 1 -> GelBlock.Kind.SPEED;
            case 2 -> GelBlock.Kind.REPULSION;
            case 3 -> GelBlock.Kind.WITHERITE_SPEED;
            case 4 -> GelBlock.Kind.WITHERITE_REPULSION;
            default -> null;
        };
    }

    private boolean firePortal(ServerLevel level, ServerPlayer player, ItemStack stack, BlockHitResult hit, int color) {
        CompoundTag tag = stack.getOrCreateTag();
        Direction face = hit.getDirection();
        BlockPos hitPos = hit.getBlockPos();
        BlockState hitState = level.getBlockState(hitPos);
        if (hitState.isAir()) {
            return false;
        }
        boolean hasWitherite = tag.getBoolean(TAG_WITHERITE);
        if (!hasWitherite && !isWhiteSurface(hitState)) {
            player.displayClientMessage(Component.translatable("message.witherite.portal_gun.not_white")
                    .withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        BlockPos cell0 = hitPos.relative(face);
        BlockPos cell1;
        if (face.getAxis().isHorizontal()) {
            cell1 = cell0.above();
        } else {
            cell1 = cell0.relative(player.getDirection());
        }
        if (!canHostPortal(level, cell0) || !canHostPortal(level, cell1)) {
            player.displayClientMessage(Component.translatable("message.witherite.portal_gun.no_room")
                    .withStyle(ChatFormatting.GRAY), true);
            return false;
        }

        int style = tag.getBoolean(TAG_BURE) ? 2 : hasWitherite ? 1 : 0;
        int gel = tag.getInt(TAG_GEL);

        // Remove this colour's previous portal.
        BlockPos old0 = color == 0 ? readPos(tag, TAG_A0) : readPos(tag, TAG_B0);
        BlockPos old1 = color == 0 ? readPos(tag, TAG_A1) : readPos(tag, TAG_B1);
        String oldDim = color == 0 ? tag.getString(TAG_ADIM) : tag.getString(TAG_BDIM);
        if (!old0.equals(BlockPos.ZERO) && oldDim.equals(level.dimension().location().toString())) {
            clearPortalCell(level, old0);
            if (!old1.equals(BlockPos.ZERO)) {
                clearPortalCell(level, old1);
            }
        }

        // Place the new two-block portal.
        placePortalCell(level, cell0, face, color, style, gel, 0, player.getUUID());
        placePortalCell(level, cell1, face, color, style, gel, 1, player.getUUID());

        String key0 = color == 0 ? TAG_A0 : TAG_B0;
        String key1 = color == 0 ? TAG_A1 : TAG_B1;
        String keyDim = color == 0 ? TAG_ADIM : TAG_BDIM;
        tag.put(key0, NbtUtils.writeBlockPos(cell0));
        tag.put(key1, NbtUtils.writeBlockPos(cell1));
        tag.putString(keyDim, level.dimension().location().toString());
        tag.putBoolean(color == 0 ? TAG_HAS_A : TAG_HAS_B, true);

        // Relink both portals if the other colour already exists in this dimension.
        int other = 1 - color;
        BlockPos other0 = other == 0 ? readPos(tag, TAG_A0) : readPos(tag, TAG_B0);
        BlockPos other1 = other == 0 ? readPos(tag, TAG_A1) : readPos(tag, TAG_B1);
        String otherDim = other == 0 ? tag.getString(TAG_ADIM) : tag.getString(TAG_BDIM);
        if (!other0.equals(BlockPos.ZERO) && otherDim.equals(level.dimension().location().toString())) {
            setLink(level, cell0, other0, other1);
            setLink(level, cell1, other0, other1);
            setLink(level, other0, cell0, cell1);
            setLink(level, other1, cell0, cell1);
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();

        level.playSound(null, cell0, color == 0 ? SoundEvents.ENDER_EYE_LAUNCH : SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.PLAYERS, 0.8F, color == 0 ? 1.4F : 1.1F);
        level.sendParticles(color == 0 ? net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL
                        : net.minecraft.core.particles.ParticleTypes.FLAME,
                cell0.getX() + 0.5D + face.getStepX() * 0.55D,
                cell0.getY() + 1.0D,
                cell0.getZ() + 0.5D + face.getStepZ() * 0.55D,
                14, 0.2D, 0.8D, 0.2D, 0.03D);
        return true;
    }

    private static boolean canHostPortal(ServerLevel level, BlockPos pos) {
        if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.canBeReplaced() || state.getBlock() instanceof com.thewitherite.block.PortalGunPortalBlock;
    }

    public static void clearPortalCell(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof com.thewitherite.block.PortalGunPortalBlock) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private static void setLink(ServerLevel level, BlockPos pos, BlockPos primary, BlockPos secondary) {
        if (level.getBlockEntity(pos) instanceof com.thewitherite.block.entity.PortalGunPortalBlockEntity portal) {
            portal.setLinked(primary);
            portal.setLinkedSecondary(secondary);
        }
    }

    private static void placePortalCell(ServerLevel level, BlockPos pos, Direction normal, int color, int style,
                                        int gel, int half, java.util.UUID owner) {
        BlockState state = com.thewitherite.registry.ModBlocks.PORTAL_GUN_PORTAL.get().defaultBlockState()
                .setValue(com.thewitherite.block.PortalGunPortalBlock.ORANGE, color == 1)
                .setValue(com.thewitherite.block.PortalGunPortalBlock.STYLE, style);
        level.setBlock(pos, state, 3);
        if (level.getBlockEntity(pos) instanceof com.thewitherite.block.entity.PortalGunPortalBlockEntity portal) {
            portal.configure(normal, color, style, gel, half, owner);
        }
    }

    public static boolean isWhiteSurface(BlockState state) {
        if (WHITE_SURFACES.contains(state.getBlock())) {
            return true;
        }
        if (state.is(com.thewitherite.registry.ModBlocks.APERTURE_PANEL.get())) {
            return true;
        }
        String path = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath();
        return path.contains("white") || path.contains("quartz") || path.contains("snow") || path.contains("calcite");
    }

    public static BlockPos readPos(CompoundTag tag, String key) {
        if (!tag.contains(key)) {
            return BlockPos.ZERO;
        }
        return NbtUtils.readBlockPos(tag.getCompound(key));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getOrCreateTag();
        tooltip.add(Component.translatable("tooltip.witherite.portal_gun.hint").withStyle(ChatFormatting.GRAY));
        int gel = tag.getInt(TAG_GEL);
        tooltip.add(Component.translatable("tooltip.witherite.portal_gun.gel",
                        gel > 0 ? Component.translatable("item.witherite." + gelItemId(gel))
                                : Component.translatable("tooltip.witherite.portal_gun.none"))
                .withStyle(gel > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.witherite.portal_gun.witherite",
                        Component.translatable(tag.getBoolean(TAG_WITHERITE) ? "options.on" : "options.off"))
                .withStyle(tag.getBoolean(TAG_WITHERITE) ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.witherite.portal_gun.burewitherite",
                        Component.translatable(tag.getBoolean(TAG_BURE) ? "options.on" : "options.off"))
                .withStyle(tag.getBoolean(TAG_BURE) ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        boolean hasA = tag.getBoolean(TAG_HAS_A);
        boolean hasB = tag.getBoolean(TAG_HAS_B);
        tooltip.add(Component.translatable("tooltip.witherite.portal_gun.portals",
                        Component.translatable(hasA ? "options.on" : "options.off"),
                        Component.translatable(hasB ? "options.on" : "options.off"))
                .withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getBoolean(TAG_BURE) || tag.getBoolean(TAG_WITHERITE) || super.isFoil(stack);
    }
}
