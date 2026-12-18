package com.thewitherite.block;

import com.thewitherite.util.CommandReverser;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * The Reverse Command Block.
 *
 * <p>It looks like a command block turned inside out. When it receives a
 * redstone pulse (or is right-clicked) it looks for the nearest command block
 * within eight blocks, reads its command and runs the opposite of it:
 * {@code summon} becomes {@code kill}, {@code kill} becomes {@code summon},
 * day becomes night, give becomes clear, and so on.</p>
 *
 * <p>The block is also the centrepiece of the Reverse Wither Storm summoning
 * structure; {@link com.thewitherite.storm.StormSummoning} checks for it.</p>
 */
public class ReverseCommandBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int SEARCH_RADIUS = 8;

    public ReverseCommandBlock() {
        super(createProperties());
        this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    private static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.copy(Blocks.COMMAND_BLOCK)
                .strength(30.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .noLootTable();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide()) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (powered && !state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_CLIENTS);
            activate(level, pos);
        } else if (!powered && state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide() && level.hasNeighborSignal(pos) && !state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_CLIENTS);
            activate(level, pos);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            activate(level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static void activate(Level level, BlockPos pos) {
        CommandBlockEntity nearest = findCommandBlock(level, pos);
        if (nearest == null) {
            message(level, pos, Component.translatable("message.witherite.reverse_no_command"));
            return;
        }
        String command = nearest.getCommandBlock().getCommand();
        Optional<String> reversed = CommandReverser.reverse(command);
        if (reversed.isEmpty()) {
            message(level, pos, Component.translatable("message.witherite.reverse_failed"));
            return;
        }

        BlockPos sourcePos = nearest.getBlockPos();
        ServerLevel serverLevel = (ServerLevel) level;
        CommandSourceStack source = new CommandSourceStack(
                CommandSource.NULL,
                Vec3.atCenterOf(sourcePos),
                Vec2.ZERO,
                serverLevel,
                4,
                "Reverse Command Block",
                Component.translatable("block.witherite.reverse_command_block"),
                serverLevel.getServer(),
                null
        ).withSuppressedOutput();

        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2F, 0.6F);
        level.getServer().getCommands().performPrefixedCommand(source, reversed.get());
        message(level, pos, Component.translatable("message.witherite.reverse_done", reversed.get()));
    }

    private static CommandBlockEntity findCommandBlock(Level level, BlockPos origin) {
        CommandBlockEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                origin.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            if (!(level.getBlockEntity(pos) instanceof CommandBlockEntity commandBlock)) {
                continue;
            }
            if (commandBlock.getCommandBlock().getCommand().isBlank()) {
                continue;
            }
            double distance = pos.distSqr(origin);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = commandBlock;
            }
        }
        return best;
    }

    private static void message(Level level, BlockPos pos, Component message) {
        if (level.getServer() == null) {
            return;
        }
        for (var player : level.players()) {
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) < 32.0D * 32.0D) {
                player.displayClientMessage(message, true);
            }
        }
    }
}
