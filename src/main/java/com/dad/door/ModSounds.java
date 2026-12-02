package com.dad.door;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** custom sounds: the lock-picking loop */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DoorChannelMod.MODID);

    public static final RegistryObject<SoundEvent> UNLOCK = SOUNDS.register("unlock",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(DoorChannelMod.MODID, "unlock")));

    private ModSounds() {}
}
