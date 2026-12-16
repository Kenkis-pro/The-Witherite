package com.thewitherite.storm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Thin wrapper around the CWSM sickened mob types, looked up by id so that the
 * witherite code does not have to link against every generated entity class.
 */
public final class SickenedMobs {
    private static final ResourceLocation ZOMBIE = new ResourceLocation("witherstormmod", "sickened_zombie");
    private static final ResourceLocation SKELETON = new ResourceLocation("witherstormmod", "sickened_skeleton");
    private static final ResourceLocation SPIDER = new ResourceLocation("witherstormmod", "sickened_spider");
    private static final ResourceLocation CREEPER = new ResourceLocation("witherstormmod", "sickened_creeper");

    private SickenedMobs() {
    }

    public static EntityType<? extends Mob> zombie() {
        return lookup(ZOMBIE);
    }

    public static EntityType<? extends Mob> skeleton() {
        return lookup(SKELETON);
    }

    public static EntityType<? extends Mob> spider() {
        return lookup(SPIDER);
    }

    public static EntityType<? extends Mob> creeper() {
        return lookup(CREEPER);
    }

    public static boolean isSickened(EntityType<?> type) {
        return type == lookup(ZOMBIE) || type == lookup(SKELETON)
                || type == lookup(SPIDER) || type == lookup(CREEPER);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends Mob> lookup(ResourceLocation id) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
        if (type != null && Mob.class.isAssignableFrom(type.getBaseClass())) {
            return (EntityType<? extends Mob>) type;
        }
        return null;
    }
}
