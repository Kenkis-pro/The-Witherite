package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import com.thewitherite.entity.StormStarSymbiontEntity;
import com.thewitherite.entity.WitheriteWitherStormEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Entity registration for the witherite boss and the dedicated reverse storm. */
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WitheriteMod.MOD_ID);

    public static final RegistryObject<EntityType<StormStarSymbiontEntity>> STORM_STAR =
            ENTITIES.register("storm_star", () -> EntityType.Builder
                    .of(StormStarSymbiontEntity::new, MobCategory.MONSTER)
                    .sized(3.0F, 5.0F)
                    .clientTrackingRange(10)
                    .build("witherite:storm_star"));

    /**
     * The addon's own Wither Storm entity. It reuses CWSM's storm implementation
     * but has a separate registry id, so it shows up as
     * {@code witherite:witherite_wither_storm} in commands and selectors.
     */
    public static final RegistryObject<EntityType<WitheriteWitherStormEntity>> WITHERITE_WITHER_STORM =
            ENTITIES.register("witherite_wither_storm", () -> EntityType.Builder
                    .of(WitheriteWitherStormEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 3.5F)
                    .clientTrackingRange(512)
                    .updateInterval(512)
                    .fireImmune()
                    .build("witherite:witherite_wither_storm"));

    private ModEntities() {
    }

    @SubscribeEvent
    public static void onAttributeCreate(EntityAttributeCreationEvent event) {
        event.put(STORM_STAR.get(), StormStarSymbiontEntity.createAttributes().build());
        event.put(WITHERITE_WITHER_STORM.get(), WitherStormEntity.createAttributes().build());
    }
}
