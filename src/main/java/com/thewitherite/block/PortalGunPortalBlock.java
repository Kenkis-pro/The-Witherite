package com.thewitherite.block;

import com.thewitherite.block.entity.PortalGunPortalBlockEntity;
import com.thewitherite.portal.PortalGunManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The two-block portal created by the Handheld Portal Device. It has no
 * collision; entities that touch it are routed through {@link PortalGunManager}
 * to the linked portal of the other colour.
 */
public class PortalGunPortalBlock extends BaseEntityBlock {
    public static final BooleanProperty ORANGE = BooleanProperty.create("orange");
    public static final IntegerProperty STYLE = IntegerProperty.create("style", 0, 2);

    public PortalGunPortalBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.NETHER_PORTAL)
                .noCollission()
                .noOcclusion()
                .strength(-1.0F, 3_600_000.0F)
                .noLootTable()
                .lightLevel(state -> 11)
                .sound(SoundType.GLASS)
                .pushReaction(PushReaction.BLOCK)
                .randomTicks());
        this.registerDefaultState(this.stateDefinition.any().setValue(ORANGE, false).setValue(STYLE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ORANGE, STYLE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PortalGunPortalBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof PortalGunPortalBlockEntity portal) {
                PortalGunPortalBlockEntity.serverTick(lvl, pos, st, portal);
            }
        };
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel serverLevel && !level.isClientSide()) {
            PortalGunManager.onEntityInside(serverLevel, pos, entity);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!com.thewitherite.config.WitheriteConfig.portalParticles()) {
            return;
        }
        int style = state.getValue(STYLE);
        Direction normal = level.getBlockEntity(pos) instanceof PortalGunPortalBlockEntity be
                ? be.getNormal() : Direction.NORTH;
        double x = pos.getX() + 0.5D + normal.getStepX() * 0.52D;
        double y = pos.getY() + 0.15D + random.nextDouble() * 1.6D;
        double z = pos.getZ() + 0.5D + normal.getStepZ() * 0.52D;
        var particle = style == 2 ? net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH
                : style == 1 ? net.minecraft.core.particles.ParticleTypes.WITCH
                : state.getValue(ORANGE) ? net.minecraft.core.particles.ParticleTypes.FLAME
                : net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME;
        level.sendParticles(particle, x, y, z, 2, 0.12D, 0.2D, 0.12D, 0.01D);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof PortalGunPortalBlockEntity portal) {
                BlockPos link = portal.getLinked();
                if (!link.equals(BlockPos.ZERO) && level.getBlockEntity(link) instanceof PortalGunPortalBlockEntity other
                        && pos.equals(other.getLinked())) {
                    other.setLinked(BlockPos.ZERO);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
