package com.createinstrumental.client;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.client.sound.TrumpetVoice;
import com.createinstrumental.item.InstrumentItem;
import com.createinstrumental.music.Instrument;
import com.createinstrumental.music.TrombonePitch;
import com.createinstrumental.music.TrumpetPitch;
import net.minecraft.client.Minecraft;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;

/**
 * Outside Playing Mode, left click with an instrument puffs sound rings and toots one
 * short random note: no swing, no attack.
 */
@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, value = Dist.CLIENT)
public final class HeldInstrumentEvents {
    /** How long a toot is held before it is released, in ticks. */
    private static final int TOOT_TICKS = 5;
    private static final RandomSource RANDOM = RandomSource.create();

    private static TrumpetVoice toot;
    private static double tootPitch;
    private static int tootTicksLeft;

    @SubscribeEvent
    public static void onAttack(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isAttack() || PlayingMode.isActive() || mc.player == null
                || !(mc.player.getMainHandItem().getItem() instanceof InstrumentItem)) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        Instrument instrument = ((InstrumentItem) mc.player.getMainHandItem().getItem()).instrument();
        SoundParticles.puff(mc.player, instrument);
        startToot(mc, instrument);
    }

    /**
     * A random note a player could really play: harmonics 2-6 with a random valve combination
     * (trumpet) or slide position (trombone).
     */
    private static void startToot(Minecraft mc, Instrument instrument) {
        if (toot != null) {
            toot.release();
        }
        int partial = TrumpetPitch.LOWEST_PARTIAL + RANDOM.nextInt(5);
        if (instrument == Instrument.TROMBONE) {
            tootPitch = TrombonePitch.openNote(partial) - RANDOM.nextInt(TrombonePitch.POSITIONS);
        } else {
            int lowering = TrumpetPitch.valveLowering(RANDOM.nextBoolean(), RANDOM.nextBoolean(), RANDOM.nextInt(4) == 0);
            tootPitch = TrumpetPitch.toConcert(TrumpetPitch.openNote(partial) - lowering);
        }
        toot = new TrumpetVoice(mc.player);
        toot.setVolume(0.7F);
        tootTicksLeft = TOOT_TICKS;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (toot == null) {
            return;
        }
        if (tootTicksLeft-- > 0) {
            toot.tick(true, tootPitch);
        } else {
            toot.release();
            toot = null;
        }
    }

    private HeldInstrumentEvents() {}
}
