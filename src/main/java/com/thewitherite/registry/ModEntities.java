package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import com.thewitherite.entity.StormStarSymbiontEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Entity registration for the witherite boss. */
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WitheriteMod.MOD_ID);

    public static final RegistryObject<EntityType<StormStarSymbiontEntity>> STORM_STAR =
            ENTITIES.register("storm_star", () -> EntityType.Builder
                    .of(StormStarSymbiontEntity::new, MobCategory.MONSTER)
                    .sized(3.0F, 5.0F)
                    .clientTrackingRange(10)
                    .build("witherite:storm_star"));

    private ModEntities() {
    }

    @SubscribeEvent
    public static void onAttributeCreate(EntityAttributeCreationEvent event) {
        event.put(STORM_STAR.get(), StormStarSymbiontEntity.createAttributes().build());
    }
}
