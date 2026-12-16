package com.thewitherite.mixin;

import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

/**
 * Extra body parts use the regular segment entity so that they inherit its model,
 * heads and animations, but they must never be picked up by CWSM's
 * {@code SegmentsManager.findSegments()}. That method identifies segments through
 * the synced parent UUID, so the extras clear their UUID and only keep the Java
 * parent reference (used for phase syncing and movement).
 */
@Mixin(WitherStormSegmentEntity.class)
public interface WitherStormSegmentEntityAccessor {
    @Accessor(value = "parent", remap = false)
    void witherite$setParentField(@Nullable WitherStormEntity parent);

    @Accessor(value = "parent", remap = false)
    @Nullable
    WitherStormEntity witherite$getParentField();
}
