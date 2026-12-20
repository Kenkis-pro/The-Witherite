package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import com.thewitherite.block.entity.PortalGunPortalBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, WitheriteMod.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<PortalGunPortalBlockEntity>> PORTAL_GUN_PORTAL =
            BLOCK_ENTITIES.register("portal_gun_portal",
                    () -> BlockEntityType.Builder.of(PortalGunPortalBlockEntity::new,
                            ModBlocks.PORTAL_GUN_PORTAL.get()).build(null));

    private ModBlockEntities() {
    }
}
