package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WitheriteMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.witherite"))
                    .icon(() -> new ItemStack(ModItems.WITHERITE.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.WITHERITE.get());
                        output.accept(ModItems.STORMITE.get());
                        output.accept(ModItems.DEBRIS_KEY.get());
                        output.accept(ModItems.WITHERITE_BLOCK_ITEM.get());
                        output.accept(ModItems.WITHERITE_ORE_ITEM.get());
                        output.accept(ModItems.STORMITE_BLOCK_ITEM.get());
                        output.accept(ModItems.RUBBLE_DOOR_ITEM.get());
                        output.accept(ModItems.STORM_FORGE_ITEM.get());
                        output.accept(ModItems.REVERSE_COMMAND_BLOCK_ITEM.get());
                        output.accept(ModItems.STAR_OF_WITHERITE.get());
                        output.accept(ModItems.WITHERITE_INGOT.get());
                        output.accept(ModItems.WITHERITE_APPLE.get());
                        output.accept(ModItems.STORMBREAKER.get());
                        output.accept(ModItems.WITHERITE_SWORD.get());
                        output.accept(ModItems.WITHERITE_PICKAXE.get());
                        output.accept(ModItems.WITHERITE_AXE.get());
                        output.accept(ModItems.WITHERITE_SHOVEL.get());
                        output.accept(ModItems.WITHERITE_HOE.get());
                        output.accept(ModItems.COMMAND_SWORD.get());
                        output.accept(ModItems.COMMAND_PICKAXE.get());
                        output.accept(ModItems.COMMAND_AXE.get());
                        output.accept(ModItems.COMMAND_SHOVEL.get());
                        output.accept(ModItems.COMMAND_HOE.get());
                        output.accept(ModItems.WITHERITE_HELMET.get());
                        output.accept(ModItems.WITHERITE_CHESTPLATE.get());
                        output.accept(ModItems.WITHERITE_LEGGINGS.get());
                        output.accept(ModItems.WITHERITE_BOOTS.get());
                        output.accept(ModItems.SPEED_GEL_ITEM.get());
                        output.accept(ModItems.REPULSION_GEL_ITEM.get());
                        output.accept(ModItems.WITHERITE_SPEED_GEL_ITEM.get());
                        output.accept(ModItems.WITHERITE_REPULSION_GEL_ITEM.get());
                        output.accept(ModItems.GLADOS_CORE_ITEM.get());
                        output.accept(ModItems.PORTAL_GUN.get());
                        output.accept(ModItems.APERTURE_PANEL_ITEM.get());
                        output.accept(ModItems.APERTURE_DARK_PANEL_ITEM.get());
                        output.accept(ModItems.APERTURE_GLASS_ITEM.get());
                        output.accept(ModItems.GLADOS_RING_ITEM.get());
                        output.accept(ModItems.GLADOS_CABLE_ITEM.get());
                        output.accept(ModItems.GLADOS_MONITOR_ITEM.get());
                        output.accept(ModItems.HOLIDAY_GIFT.get());
                        output.accept(ModItems.CANDY_CANE.get());
                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> SOULS = TABS.register("souls",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.witherite.souls"))
                    .icon(() -> new ItemStack(ModItems.REVERSE_SOUL_1.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.REVERSE_SOUL_1.get());
                        output.accept(ModItems.REVERSE_SOUL_2.get());
                        output.accept(ModItems.REVERSE_SOUL_3.get());
                        output.accept(ModItems.REVERSE_SOUL_4.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
