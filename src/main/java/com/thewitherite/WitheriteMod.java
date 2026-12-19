package com.thewitherite;

import com.thewitherite.event.CommonEvents;
import com.thewitherite.event.StormEvents;
import com.thewitherite.network.ModNetwork;
import com.thewitherite.registry.ModBlocks;
import com.thewitherite.registry.ModCreativeTabs;
import com.thewitherite.registry.ModEntities;
import com.thewitherite.registry.ModFeatures;
import com.thewitherite.registry.ModItems;
import com.thewitherite.registry.ModSounds;
import com.thewitherite.storm.StormSummoning;
import com.thewitherite.storm.WitheriteRitual;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WitheriteMod.MOD_ID)
public class WitheriteMod {
    public static final String MOD_ID = "witherite";

    public WitheriteMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        modBus.addListener(ModEntities::onAttributeCreate);

        ModNetwork.register();

        MinecraftForge.EVENT_BUS.register(new CommonEvents());
        MinecraftForge.EVENT_BUS.register(new StormEvents());
        MinecraftForge.EVENT_BUS.register(new StormSummoning());
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.storm.StormStarSpawner());
        MinecraftForge.EVENT_BUS.register(new WitheriteRitual());
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.block.WitheritePortalIgnite());
        MinecraftForge.EVENT_BUS.register(com.thewitherite.event.HardMode.class);
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.command.WitheriteCommand());
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.event.AppleEffects());
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.event.GelEvents());
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.event.ChristmasEvents());
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.story.StoryManager());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
