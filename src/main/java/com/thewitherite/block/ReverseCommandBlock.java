package com.thewitherite.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Обратный командный блок. Ставится в центр структуры призыва Визер Шторма
 * вместо обычного командного блока и при активации структуры призывает
 * Обратный Визер Шторм — ультимативное оружие, охотящееся на другие штормы.
 */
public class ReverseCommandBlock extends Block {
    public ReverseCommandBlock() {
        super(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.COMMAND_BLOCK)
                .strength(30.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .noLootTable());
    }
}
