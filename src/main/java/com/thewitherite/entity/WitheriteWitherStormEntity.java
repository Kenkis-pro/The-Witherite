package com.thewitherite.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * The dedicated entity type behind {@code witherite:witherite_wither_storm}.
 *
 * <p>It is a regular CWSM Wither Storm (same AI, models, heads and segments)
 * registered under the addon's namespace so commands and selectors can tell it
 * apart from a normal {@code witherstormmod:wither_storm}. The addon uses it
 * for every newly summoned Reverse Wither Storm.</p>
 */
public class WitheriteWitherStormEntity extends WitherStormEntity {
    public WitheriteWitherStormEntity(EntityType<? extends WitherStormEntity> type, Level level) {
        super(type, level);
    }
}
