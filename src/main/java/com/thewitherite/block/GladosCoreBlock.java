package com.thewitherite.block;

import com.thewitherite.story.StoryManager;
import com.thewitherite.world.WitheriteWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/**
 * The GLaDOS core: a dormant artificial intelligence housed in the ruined
 * Vought laboratory. In Story Mode, switching it on after the Reverse Wither
 * Storm has been released ends the story with the farewell scene at the
 * broken wheat field.
 */
public class GladosCoreBlock extends HorizontalDirectionalBlock {
    /** False while GLaDOS sleeps (lying on the dais), true once she wakes up. */
    public static final BooleanProperty AWAKE = BooleanProperty.create("awake");

    public GladosCoreBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.OBSIDIAN)
                .strength(45.0F, 1200.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .lightLevel(state -> state.getValue(AWAKE) ? 11 : 3));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(AWAKE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, AWAKE);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean awake = false;
        if (context.getLevel() instanceof ServerLevel serverLevel) {
            MinecraftServer server = serverLevel.getServer();
            if (server != null) {
                awake = StoryManager.isGladosAwake(WitheriteWorldData.story(server));
            }
        }
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(AWAKE, awake);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide() && level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            StoryManager.useGladosCore(serverPlayer, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
