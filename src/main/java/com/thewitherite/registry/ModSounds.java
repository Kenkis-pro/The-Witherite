package com.thewitherite.registry;

import com.thewitherite.WitheriteMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Sound events for the mod's three original music tracks. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, WitheriteMod.MOD_ID);

    public static final RegistryObject<SoundEvent> MUSIC_DIMENSION = register("music.witherite_dimension");
    public static final RegistryObject<SoundEvent> MUSIC_STORM = register("music.witherite_storm");
    public static final RegistryObject<SoundEvent> MUSIC_STORM_STAR = register("music.witherite_storm_star");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(WitheriteMod.id(name)));
    }

    private ModSounds() {
    }
}
