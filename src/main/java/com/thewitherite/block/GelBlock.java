package com.thewitherite.block;

import com.thewitherite.event.GelEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A thin, brightly coloured gel pad. Gels are only three sixteenths of a block
 * tall and come in four kinds:
 *
 * <ul>
 *     <li><b>Speed gel</b> (orange) - accelerates you while you stand on it;</li>
 *     <li><b>Repulsion gel</b> (blue) - bounces you away on touch;</li>
 *     <li><b>Witherite speed gel</b> (orange with purple) - a stronger speed gel
 *         that also holds you fast to its surface (adhesion);</li>
 *     <li><b>Witherite sticky repulsion gel</b> (purple-blue) - bounces you
 *         away and then pulls you back.</li>
 * </ul>
 */
public class GelBlock extends Block {
    public static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 3.0D, 16.0D);

    public enum Kind {
        SPEED("speed_gel", 2, 0.42D, 0.0D, 0.0D, 3),
        REPULSION("repulsion_gel", 0, 0.0D, 0.62D, 0.26D, 3),
        WITHERITE_SPEED("witherite_speed_gel", 4, 0.58D, 0.0D, 0.0D, 9),
        WITHERITE_REPULSION("witherite_repulsion_gel", 0, 0.0D, 0.72D, 0.36D, 9);

        private final String id;
        private final int speedAmplifier;
        private final double maxSpeed;
        private final double bouncePower;
        private final double pushPower;
        private final int lightLevel;

        Kind(String id, int speedAmplifier, double maxSpeed, double bouncePower, double pushPower, int lightLevel) {
            this.id = id;
            this.speedAmplifier = speedAmplifier;
            this.maxSpeed = maxSpeed;
            this.bouncePower = bouncePower;
            this.pushPower = pushPower;
            this.lightLevel = lightLevel;
        }

        public boolean isSpeed() {
            return this == SPEED || this == WITHERITE_SPEED;
        }

        public boolean isRepulsion() {
            return this == REPULSION || this == WITHERITE_REPULSION;
        }

        public boolean isSticky() {
            return this == WITHERITE_REPULSION;
        }

        public int speedAmplifier() {
            return this.speedAmplifier;
        }

        public double maxSpeed() {
            return this.maxSpeed;
        }

        public double bouncePower() {
            return this.bouncePower;
        }

        public double pushPower() {
            return this.pushPower;
        }

        public int lightLevel() {
            return this.lightLevel;
        }
    }

    private final Kind kind;

    public GelBlock(Kind kind) {
        super(createProperties(kind));
        this.kind = kind;
    }

    private static BlockBehaviour.Properties createProperties(Kind kind) {
        return BlockBehaviour.Properties.copy(Blocks.SLIME_BLOCK)
                .noOcclusion()
                .dynamicShape()
                .strength(0.35F)
                .sound(SoundType.SLIME_BLOCK)
                .friction(0.94F)
                .lightLevel(state -> kind.lightLevel());
    }

    public Kind kind() {
        return this.kind;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide()) {
            GelEvents.onInside(this.kind, level, pos, entity);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide()) {
            GelEvents.onLand(this.kind, level, pos, entity);
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // Gels cushion every landing.
        entity.resetFallDistance();
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        // Keep sliding on gels instead of stopping dead like a slime block would.
    }
}
