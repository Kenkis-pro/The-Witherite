package com.thewitherite.block.entity;

import com.thewitherite.block.PortalGunPortalBlock;
import com.thewitherite.config.WitheriteConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

/** Stores the link, colour, style and gel modifier of a portal gun portal. */
public class PortalGunPortalBlockEntity extends BlockEntity {
    private BlockPos linked = BlockPos.ZERO;
    private BlockPos linkedSecondary = BlockPos.ZERO;
    private Direction normal = Direction.NORTH;
    private int color;
    private int style;
    private int gel;
    private int half;
    private UUID owner;

    public PortalGunPortalBlockEntity(BlockPos pos, BlockState state) {
        super(com.thewitherite.registry.ModBlockEntities.PORTAL_GUN_PORTAL.get(), pos, state);
    }

    public BlockPos getLinked() {
        return this.linked;
    }

    public BlockPos getLinkedSecondary() {
        return this.linkedSecondary;
    }

    public void setLinked(BlockPos linked) {
        this.linked = linked == null ? BlockPos.ZERO : linked.immutable();
        this.setChanged();
    }

    public void setLinkedSecondary(BlockPos linkedSecondary) {
        this.linkedSecondary = linkedSecondary == null ? BlockPos.ZERO : linkedSecondary.immutable();
        this.setChanged();
    }

    public Direction getNormal() {
        return this.normal;
    }

    public int getColor() {
        return this.color;
    }

    public int getStyle() {
        return this.style;
    }

    public int getGel() {
        return this.gel;
    }

    public int getHalf() {
        return this.half;
    }

    public UUID getOwner() {
        return this.owner;
    }

    public void configure(Direction normal, int color, int style, int gel, int half, UUID owner) {
        this.normal = normal;
        this.color = color;
        this.style = style;
        this.gel = gel;
        this.half = half;
        this.owner = owner;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Linked", NbtUtils.writeBlockPos(this.linked));
        tag.put("LinkedSecondary", NbtUtils.writeBlockPos(this.linkedSecondary));
        tag.putInt("Normal", this.normal.get3DDataValue());
        tag.putInt("Color", this.color);
        tag.putInt("Style", this.style);
        tag.putInt("Gel", this.gel);
        tag.putInt("Half", this.half);
        if (this.owner != null) {
            tag.putUUID("Owner", this.owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.linked = tag.contains("Linked") ? NbtUtils.readBlockPos(tag.getCompound("Linked")) : BlockPos.ZERO;
        this.linkedSecondary = tag.contains("LinkedSecondary")
                ? NbtUtils.readBlockPos(tag.getCompound("LinkedSecondary")) : BlockPos.ZERO;
        this.normal = Direction.from3DDataValue(tag.getInt("Normal"));
        this.color = tag.getInt("Color");
        this.style = tag.getInt("Style");
        this.gel = tag.getInt("Gel");
        this.half = tag.getInt("Half");
        this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }

    /** Server ticker: Burewitherite portals project a passive time-slowing field. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, PortalGunPortalBlockEntity portal) {
        if (level.isClientSide() || !(level instanceof ServerLevel server)) {
            return;
        }
        portal.style = state.getValue(PortalGunPortalBlock.STYLE);
        if (portal.style != 2 || !WitheriteConfig.enablePortalGunModifiers()) {
            return;
        }
        long time = level.getGameTime();
        if (time % 10L != (pos.asLong() & 7L)) {
            return;
        }
        double radius = WitheriteConfig.burewitheriteSlowRadius();
        int amplifier = WitheriteConfig.burewitheriteSlowAmplifier();
        AABB box = new AABB(pos).inflate(radius);
        for (LivingEntity entity : server.getEntitiesOfClass(LivingEntity.class, box, e -> !(e instanceof Player) && e.isAlive())) {
            double dx = entity.getX() - (pos.getX() + 0.5D);
            double dy = entity.getY() - (pos.getY() + 1.0D);
            double dz = entity.getZ() - (pos.getZ() + 0.5D);
            if (dx * dx + dy * dy + dz * dz <= radius * radius) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, amplifier, true, false, false));
            }
        }
        if (WitheriteConfig.portalParticles()) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    3, radius * 0.35D, 0.6D, radius * 0.35D, 0.01D);
        }
    }
}
