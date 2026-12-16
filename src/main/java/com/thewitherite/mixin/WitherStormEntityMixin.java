package com.thewitherite.mixin;

import com.thewitherite.storm.EnhancedStorms;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Witherite storms absorb the first two formidi-bombs. CWSM only asks this
 * method whether a bomb may trigger the play-dead sequence, so returning false
 * here lets the explosion happen (with all of its effects) while keeping the
 * storm alive. The third bomb is allowed through and starts CWSM's normal
 * end-of-phase-five sequence.
 */
@Mixin(WitherStormEntity.class)
public abstract class WitherStormEntityMixin {
    @Inject(method = "canBeFormidibombed(Z)Z", at = @At("RETURN"), cancellable = true, remap = false)
    private void witherite$absorbBomb(boolean isExplosion, CallbackInfoReturnable<Boolean> cir) {
        if (!isExplosion || !cir.getReturnValueZ()) {
            return;
        }
        WitherStormEntity storm = (WitherStormEntity) (Entity) (Object) this;
        if (!EnhancedStorms.registerBomb(storm)) {
            cir.setReturnValue(false);
        }
    }
}
