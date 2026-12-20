package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import com.thewitherite.block.GelBlock;
import com.thewitherite.block.GladosCoreBlock;
import com.thewitherite.block.PortalGunPortalBlock;
import com.thewitherite.block.RubbleDoorBlock;
import com.thewitherite.block.ReverseCommandBlock;
import com.thewitherite.block.StormForgeBlock;
import com.thewitherite.block.StormiteBlock;
import com.thewitherite.block.WitheritePortalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, WitheriteMod.MOD_ID);

    public static final RegistryObject<Block> WITHERITE_BLOCK = BLOCKS.register("witherite_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK)
                    .strength(50.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK)));

    public static final RegistryObject<Block> WITHERITE_ORE = BLOCKS.register("witherite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_DIAMOND_ORE)
                    .strength(30.0F, 1200.0F)
                    .requiresCorrectToolForDrops(),
                    UniformInt.of(3, 7)));

    public static final RegistryObject<Block> STORMITE_BLOCK = BLOCKS.register("stormite_block",
            () -> new StormiteBlock(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK)
                    .strength(35.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 4)
                    .sound(SoundType.AMETHYST_CLUSTER)));

    public static final RegistryObject<Block> RUBBLE_DOOR = BLOCKS.register("rubble_door",
            () -> new RubbleDoorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_DOOR)
                    .strength(-1.0F, 3_600_000.0F)
                    .noLootTable()
                    .sound(SoundType.NETHERITE_BLOCK),
                    BlockSetType.IRON));

    public static final RegistryObject<Block> STORM_FORGE = BLOCKS.register("storm_forge",
            () -> new StormForgeBlock(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK)
                    .strength(60.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 13)));

    public static final RegistryObject<Block> REVERSE_COMMAND_BLOCK = BLOCKS.register("reverse_command_block",
            () -> new ReverseCommandBlock());

    public static final RegistryObject<Block> WITHERITE_PORTAL = BLOCKS.register("witherite_portal",
            () -> new WitheritePortalBlock());

    // Four gels for Story Mode: thin, glowing pads that change movement.
    public static final RegistryObject<Block> SPEED_GEL = BLOCKS.register("speed_gel",
            () -> new GelBlock(GelBlock.Kind.SPEED));

    public static final RegistryObject<Block> REPULSION_GEL = BLOCKS.register("repulsion_gel",
            () -> new GelBlock(GelBlock.Kind.REPULSION));

    public static final RegistryObject<Block> WITHERITE_SPEED_GEL = BLOCKS.register("witherite_speed_gel",
            () -> new GelBlock(GelBlock.Kind.WITHERITE_SPEED));

    public static final RegistryObject<Block> WITHERITE_REPULSION_GEL = BLOCKS.register("witherite_repulsion_gel",
            () -> new GelBlock(GelBlock.Kind.WITHERITE_REPULSION));

    public static final RegistryObject<Block> GLADOS_CORE = BLOCKS.register("glados_core",
            () -> new GladosCoreBlock());

    // ------------------------------------------------------------------
    // Aperture facility blocks and the Portal Device portals
    // ------------------------------------------------------------------
    public static final RegistryObject<Block> APERTURE_PANEL = BLOCKS.register("aperture_panel",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(6.0F, 20.0F)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<Block> APERTURE_DARK_PANEL = BLOCKS.register("aperture_dark_panel",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK)
                    .strength(8.0F, 30.0F)
                    .sound(SoundType.NETHERITE_BLOCK)));

    public static final RegistryObject<Block> APERTURE_GLASS = BLOCKS.register("aperture_glass",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.GLASS)
                    .strength(1.2F, 6.0F)
                    .noOcclusion()
                    .lightLevel(state -> 3)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> GLADOS_RING = BLOCKS.register("glados_ring",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(25.0F, 1200.0F)
                    .lightLevel(state -> 8)
                    .sound(SoundType.NETHERITE_BLOCK)));

    public static final RegistryObject<Block> GLADOS_CABLE = BLOCKS.register("glados_cable",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.CHAIN)
                    .strength(12.0F, 1200.0F)
                    .sound(SoundType.CHAIN)));

    public static final RegistryObject<Block> GLADOS_MONITOR = BLOCKS.register("glados_monitor",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                    .strength(10.0F, 1200.0F)
                    .lightLevel(state -> 9)
                    .sound(SoundType.GLASS)));

    public static final RegistryObject<Block> PORTAL_GUN_PORTAL = BLOCKS.register("portal_gun_portal",
            () -> new PortalGunPortalBlock());

    private ModBlocks() {
    }
}
