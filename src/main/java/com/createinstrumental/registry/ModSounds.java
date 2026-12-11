package com.createinstrumental.registry;

import com.createinstrumental.CreateInstrumental;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * One attack and one loop sound per trumpet sample. Sample names use written pitch
 * for a B-flat trumpet; {@link #TRUMPET_SAMPLE_CONCERT_MIDI} holds the concert pitch
 * each recording actually sounds at, so the player can pick the nearest sample and
 * pitch-shift it.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, CreateInstrumental.MOD_ID);

    /** Written note name -> concert MIDI note the sample is pitched at. */
    public static final Map<String, Integer> TRUMPET_SAMPLE_CONCERT_MIDI = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> TRUMPET_ATTACK = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> TRUMPET_LOOP = new LinkedHashMap<>();

    static {
        String[] names = {"fs3", "bb3", "d4", "fs4", "bb4", "d5", "fs5", "bb5", "d6"};
        int midi = 52; // E3 concert = written F#3
        for (String name : names) {
            TRUMPET_SAMPLE_CONCERT_MIDI.put(name, midi);
            TRUMPET_ATTACK.put(name, register("trumpet." + name + ".attack"));
            TRUMPET_LOOP.put(name, register("trumpet." + name + ".loop"));
            midi += 4;
        }
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(CreateInstrumental.id(name)));
    }

    private ModSounds() {}
}
