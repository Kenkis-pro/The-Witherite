package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import com.thewitherite.worldgen.HumanRuinsFeature;
import com.thewitherite.worldgen.RubbleDungeonFeature;
import com.thewitherite.worldgen.StormBunkerFeature;
import com.thewitherite.worldgen.TaintedSurfaceFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, WitheriteMod.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> RUBBLE_DUNGEON =
            FEATURES.register("rubble_dungeon", () -> new RubbleDungeonFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> STORM_BUNKER =
            FEATURES.register("storm_bunker", () -> new StormBunkerFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TAINTED_SURFACE =
            FEATURES.register("tainted_surface", () -> new TaintedSurfaceFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> HUMAN_RUINS =
            FEATURES.register("human_ruins", () -> new HumanRuinsFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }
}
