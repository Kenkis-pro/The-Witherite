package com.thewitherite.mixin;

import com.thewitherite.entity.StormStarSymbiontEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Storm Star Symbiont summons regular CWSM Withered Symbionts as its final
 * wave. CWSM normally makes non-vulnerable symbionts immune to damage, so the
 * minions tagged by the boss are allowed to take normal hits. Their individual
 * boss bars are hidden too: the only boss bar on screen is the Storm Star's.
 */
@Mixin(WitheredSymbiontEntity.class)
public abstract class WitheredSymbiontEntityMixin {
    @Inject(method = "m_6469_", at = @At("RETURN"), cancellable = true, remap = false)
    private void witherite$damageStormStarMinion(DamageSource source, float amount,
                                                  CallbackInfoReturnable<Boolean> cir) {
        WitheredSymbiontEntity self = (WitheredSymbiontEntity) (Object) this;
        if (cir.getReturnValueZ() || self.level().isClientSide()) {
            return;
        }
        if (!self.getPersistentData().getBoolean(StormStarSymbiontEntity.MINION_TAG)) {
            return;
        }
        if (self.isInvulnerableTo(source)) {
            return;
        }
        float health = self.getHealth();
        if (amount >= health) {
            self.setHealth(0.0F);
            self.die(source);
        } else {
            self.setHealth(health - amount);
            self.hurtTime = 10;
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "m_6457_", at = @At("HEAD"), cancellable = true, remap = false)
    private void witherite$hideMinionBossBar(ServerPlayer player, CallbackInfo ci) {
        WitheredSymbiontEntity self = (WitheredSymbiontEntity) (Object) this;
        if (self.getPersistentData().getBoolean(StormStarSymbiontEntity.MINION_TAG)) {
            ci.cancel();
        }
    }

    @Inject(method = "m_6452_", at = @At("HEAD"), cancellable = true, remap = false)
    private void witherite$hideMinionBossBarOnStop(ServerPlayer player, CallbackInfo ci) {
        WitheredSymbiontEntity self = (WitheredSymbiontEntity) (Object) this;
        if (self.getPersistentData().getBoolean(StormStarSymbiontEntity.MINION_TAG)) {
            ci.cancel();
        }
    }
}
