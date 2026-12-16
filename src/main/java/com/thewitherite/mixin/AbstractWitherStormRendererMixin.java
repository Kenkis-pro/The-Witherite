package com.thewitherite.mixin;

import com.thewitherite.client.EnhancedStormTextures;
import com.thewitherite.storm.EnhancedStorms;
import net.minecraft.resources.ResourceLocation;
import nonamecrackers2.witherstormmod.client.renderer.entity.AbstractWitherStormRenderer;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Swaps the storm body, explosion, emissive decal, pulse and invulnerable textures
 * for witherite-enhanced storms. The replacement depends on the dimension the storm
 * is currently in.
 */
@Mixin(value = AbstractWitherStormRenderer.class, remap = false)
public abstract class AbstractWitherStormRendererMixin {
    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void witherite$getTextureLocation(WitherStormEntity storm, CallbackInfoReturnable<ResourceLocation> cir) {
        remap(storm, cir);
    }

    @Inject(method = "getExplodingTextureLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void witherite$getExplodingTextureLocation(WitherStormEntity storm, CallbackInfoReturnable<ResourceLocation> cir) {
        remap(storm, cir);
    }

    @Inject(method = "getPulseTextureLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void witherite$getPulseTextureLocation(WitherStormEntity storm, CallbackInfoReturnable<ResourceLocation> cir) {
        remap(storm, cir);
    }

    @Inject(method = "getEmissiveDecalLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void witherite$getEmissiveDecalLocation(WitherStormEntity storm, CallbackInfoReturnable<ResourceLocation> cir) {
        remap(storm, cir);
    }

    private static void remap(WitherStormEntity storm, CallbackInfoReturnable<ResourceLocation> cir) {
        if (storm != null && EnhancedStorms.isEnhancedClient(storm)) {
            cir.setReturnValue(EnhancedStormTextures.remap(storm, cir.getReturnValue()));
        }
    }
}
