package com.thewitherite;

import com.thewitherite.config.WitheriteConfig;
import com.thewitherite.event.CommonEvents;
import com.thewitherite.event.StormEvents;
import com.thewitherite.network.ModNetwork;
import com.thewitherite.registry.ModBlockEntities;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(WitheriteMod.MOD_ID)
public class WitheriteMod {
    public static final String MOD_ID = "witherite";

    public WitheriteMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        modBus.addListener(ModEntities::onAttributeCreate);

        ModNetwork.register();

        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, WitheriteConfig.CLIENT_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, WitheriteConfig.COMMON_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, WitheriteConfig.SERVER_SPEC);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            com.thewitherite.client.ClientConfig.register();
        }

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
        MinecraftForge.EVENT_BUS.register(new com.thewitherite.story.StudyManager());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
