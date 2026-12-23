package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import com.thewitherite.item.CommandWitheriteAxeItem;
import com.thewitherite.item.CommandWitheriteHoeItem;
import com.thewitherite.item.CommandWitheritePickaxeItem;
import com.thewitherite.item.CommandWitheriteShovelItem;
import com.thewitherite.item.CommandWitheriteSwordItem;
import com.thewitherite.item.DebrisKeyItem;
import com.thewitherite.item.HolidayGiftItem;
import com.thewitherite.item.ReverseCommandBlockItem;
import com.thewitherite.item.SoulItem;
import com.thewitherite.item.StarOfWitheriteItem;
import com.thewitherite.item.StormbreakerItem;
import com.thewitherite.item.StormiteItem;
import com.thewitherite.item.TooltipBlockItem;
import com.thewitherite.item.WitheriteAppleItem;
import com.thewitherite.item.WitheriteArmorItem;
import com.thewitherite.item.WitheriteArmorMaterial;
import com.thewitherite.item.WitheriteIngotItem;
import com.thewitherite.item.WitheriteTier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WitheriteMod.MOD_ID);

    public static final RegistryObject<Item> WITHERITE = ITEMS.register("witherite",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> STORMITE = ITEMS.register("stormite",
            () -> new StormiteItem(new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    public static final RegistryObject<Item> DEBRIS_KEY = ITEMS.register("debris_key",
            () -> new DebrisKeyItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));

    public static final RegistryObject<BlockItem> WITHERITE_BLOCK_ITEM = ITEMS.register("witherite_block",
            () -> new BlockItem(ModBlocks.WITHERITE_BLOCK.get(), new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<BlockItem> WITHERITE_ORE_ITEM = ITEMS.register("witherite_ore",
            () -> new BlockItem(ModBlocks.WITHERITE_ORE.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<BlockItem> STORMITE_BLOCK_ITEM = ITEMS.register("stormite_block",
            () -> new BlockItem(ModBlocks.STORMITE_BLOCK.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<BlockItem> RUBBLE_DOOR_ITEM = ITEMS.register("rubble_door",
            () -> new BlockItem(ModBlocks.RUBBLE_DOOR.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<BlockItem> STORM_FORGE_ITEM = ITEMS.register("storm_forge",
            () -> new BlockItem(ModBlocks.STORM_FORGE.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<BlockItem> REVERSE_COMMAND_BLOCK_ITEM = ITEMS.register("reverse_command_block",
            () -> new ReverseCommandBlockItem(ModBlocks.REVERSE_COMMAND_BLOCK.get(),
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    // ------------------------------------------------------------------
    // 1.3.1: gels, GLaDOS core and Christmas items
    // ------------------------------------------------------------------
    public static final RegistryObject<BlockItem> SPEED_GEL_ITEM = ITEMS.register("speed_gel",
            () -> new TooltipBlockItem(ModBlocks.SPEED_GEL.get(),
                    new Item.Properties().rarity(Rarity.UNCOMMON),
                    "tooltip.witherite.speed_gel", "tooltip.witherite.speed_gel.hint"));

    public static final RegistryObject<BlockItem> REPULSION_GEL_ITEM = ITEMS.register("repulsion_gel",
            () -> new TooltipBlockItem(ModBlocks.REPULSION_GEL.get(),
                    new Item.Properties().rarity(Rarity.UNCOMMON),
                    "tooltip.witherite.repulsion_gel", "tooltip.witherite.repulsion_gel.hint"));

    public static final RegistryObject<BlockItem> WITHERITE_SPEED_GEL_ITEM = ITEMS.register("witherite_speed_gel",
            () -> new TooltipBlockItem(ModBlocks.WITHERITE_SPEED_GEL.get(),
                    new Item.Properties().rarity(Rarity.RARE).fireResistant(),
                    "tooltip.witherite.witherite_speed_gel", "tooltip.witherite.witherite_speed_gel.hint"));

    public static final RegistryObject<BlockItem> WITHERITE_REPULSION_GEL_ITEM = ITEMS.register("witherite_repulsion_gel",
            () -> new TooltipBlockItem(ModBlocks.WITHERITE_REPULSION_GEL.get(),
                    new Item.Properties().rarity(Rarity.RARE).fireResistant(),
                    "tooltip.witherite.witherite_repulsion_gel", "tooltip.witherite.witherite_repulsion_gel.hint"));

    public static final RegistryObject<BlockItem> GLADOS_CORE_ITEM = ITEMS.register("glados_core",
            () -> new TooltipBlockItem(ModBlocks.GLADOS_CORE.get(),
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant(),
                    "tooltip.witherite.glados_core", "tooltip.witherite.glados_core.hint"));

    // ------------------------------------------------------------------
    // Aperture facility decorative blocks
    // ------------------------------------------------------------------
    public static final RegistryObject<BlockItem> APERTURE_PANEL_ITEM = ITEMS.register("aperture_panel",
            () -> new BlockItem(ModBlocks.APERTURE_PANEL.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<BlockItem> APERTURE_DARK_PANEL_ITEM = ITEMS.register("aperture_dark_panel",
            () -> new BlockItem(ModBlocks.APERTURE_DARK_PANEL.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<BlockItem> APERTURE_GLASS_ITEM = ITEMS.register("aperture_glass",
            () -> new BlockItem(ModBlocks.APERTURE_GLASS.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<BlockItem> GLADOS_RING_ITEM = ITEMS.register("glados_ring",
            () -> new BlockItem(ModBlocks.GLADOS_RING.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<BlockItem> GLADOS_CABLE_ITEM = ITEMS.register("glados_cable",
            () -> new BlockItem(ModBlocks.GLADOS_CABLE.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<BlockItem> GLADOS_MONITOR_ITEM = ITEMS.register("glados_monitor",
            () -> new BlockItem(ModBlocks.GLADOS_MONITOR.get(), new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> HOLIDAY_GIFT = ITEMS.register("holiday_gift",
            () -> new HolidayGiftItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));

    public static final RegistryObject<Item> CANDY_CANE = ITEMS.register("candy_cane",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder().nutrition(4).saturationMod(0.6F).fast().alwaysEat().build())));

    // ------------------------------------------------------------------
    // Souls of the Reverse Wither Storm: four evolving phases
    // ------------------------------------------------------------------
    public static final RegistryObject<Item> REVERSE_SOUL_1 = ITEMS.register("reverse_soul_1",
            () -> new SoulItem(1, new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
    public static final RegistryObject<Item> REVERSE_SOUL_2 = ITEMS.register("reverse_soul_2",
            () -> new SoulItem(2, new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
    public static final RegistryObject<Item> REVERSE_SOUL_3 = ITEMS.register("reverse_soul_3",
            () -> new SoulItem(3, new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
    public static final RegistryObject<Item> REVERSE_SOUL_4 = ITEMS.register("reverse_soul_4",
            () -> new SoulItem(4, new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));

    public static RegistryObject<Item> soulForPhase(int phase) {
        return switch (Math.max(1, Math.min(SoulItem.MAX_PHASE, phase))) {
            case 2 -> REVERSE_SOUL_2;
            case 3 -> REVERSE_SOUL_3;
            case 4 -> REVERSE_SOUL_4;
            default -> REVERSE_SOUL_1;
        };
    }

    public static final RegistryObject<Item> STAR_OF_WITHERITE = ITEMS.register("star_of_witherite",
            () -> new StarOfWitheriteItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(16)));

    // ------------------------------------------------------------------
    // Witherite gear
    // ------------------------------------------------------------------

    public static final RegistryObject<Item> WITHERITE_INGOT = ITEMS.register("witherite_ingot",
            () -> new WitheriteIngotItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_APPLE = ITEMS.register("witherite_apple",
            () -> new WitheriteAppleItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                    .stacksTo(1)
                    .food(new FoodProperties.Builder().nutrition(20).saturationMod(1.5F).alwaysEat().build())));

    public static final RegistryObject<Item> STORMBREAKER = ITEMS.register("stormbreaker",
            () -> new StormbreakerItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));

    public static final RegistryObject<Item> WITHERITE_SWORD = ITEMS.register("witherite_sword",
            () -> new SwordItem(WitheriteTier.INSTANCE, 4, -2.2F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_PICKAXE = ITEMS.register("witherite_pickaxe",
            () -> new PickaxeItem(WitheriteTier.INSTANCE, 2, -2.6F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_AXE = ITEMS.register("witherite_axe",
            () -> new AxeItem(WitheriteTier.INSTANCE, 6, -2.8F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_SHOVEL = ITEMS.register("witherite_shovel",
            () -> new ShovelItem(WitheriteTier.INSTANCE, 2.5F, -2.8F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_HOE = ITEMS.register("witherite_hoe",
            () -> new HoeItem(WitheriteTier.INSTANCE, -4, 0.0F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    // ------------------------------------------------------------------
    // "Command book junction" variants: base witherite tool + CWSM's
    // command_block_book. Stronger stats, foiled look.
    // ------------------------------------------------------------------
    public static final RegistryObject<Item> COMMAND_SWORD = ITEMS.register("command_witherite_sword",
            () -> new CommandWitheriteSwordItem(WitheriteTier.INSTANCE, 6, -2.0F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> COMMAND_PICKAXE = ITEMS.register("command_witherite_pickaxe",
            () -> new CommandWitheritePickaxeItem(WitheriteTier.INSTANCE, 4, -2.4F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> COMMAND_AXE = ITEMS.register("command_witherite_axe",
            () -> new CommandWitheriteAxeItem(WitheriteTier.INSTANCE, 8, -2.6F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> COMMAND_SHOVEL = ITEMS.register("command_witherite_shovel",
            () -> new CommandWitheriteShovelItem(WitheriteTier.INSTANCE, 4.5F, -2.6F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> COMMAND_HOE = ITEMS.register("command_witherite_hoe",
            () -> new CommandWitheriteHoeItem(WitheriteTier.INSTANCE, -2, 1.0F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_HELMET = ITEMS.register("witherite_helmet",
            () -> new WitheriteArmorItem(WitheriteArmorMaterial.INSTANCE, ArmorItem.Type.HELMET,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_CHESTPLATE = ITEMS.register("witherite_chestplate",
            () -> new WitheriteArmorItem(WitheriteArmorMaterial.INSTANCE, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_LEGGINGS = ITEMS.register("witherite_leggings",
            () -> new WitheriteArmorItem(WitheriteArmorMaterial.INSTANCE, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERITE_BOOTS = ITEMS.register("witherite_boots",
            () -> new WitheriteArmorItem(WitheriteArmorMaterial.INSTANCE, ArmorItem.Type.BOOTS,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    private ModItems() {
    }
}
