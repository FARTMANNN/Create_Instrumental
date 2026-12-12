package com.createinstrumental.client;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.client.sound.TrumpetVoice;
import com.createinstrumental.network.PlayingStatePayload;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Other players' instruments, as the server relays them: one voice per player, so any
 * number can play at once. Each plays at that player's position (it fades with distance),
 * with their particles and valve movement.
 */
@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, value = Dist.CLIENT)
public final class RemotePlayers {
    /** No word from a player for this long (2 s) and their note is let go. */
    private static final int TIMEOUT_TICKS = 40;

    private static final class Remote {
        PlayingStatePayload state;
        TrumpetVoice voice;
        int silentTicks;
        final float[] valves = new float[3];
        final float[] valvesPrevious = new float[3];
    }

    private static final Map<Integer, Remote> PLAYERS = new HashMap<>();
    private static final Map<Integer, Toot> TOOTS = new HashMap<>();

    private record Toot(TrumpetVoice voice, float pitch, int[] ticksLeft) {}

    public static void update(int entityId, PlayingStatePayload state) {
        Remote remote = PLAYERS.computeIfAbsent(entityId, id -> new Remote());
        remote.state = state;
        remote.silentTicks = 0;
    }

    public static void toot(int entityId, float concertPitch) {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = mc.level == null ? null : mc.level.getEntity(entityId);
        if (!(entity instanceof Player player)) {
            return;
        }
        Toot old = TOOTS.remove(entityId);
        if (old != null) {
            old.voice().release();
        }
        TrumpetVoice voice = new TrumpetVoice(player);
        voice.setVolume(0.7F);
        TOOTS.put(entityId, new Toot(voice, concertPitch, new int[] {HeldInstrumentEvents.TOOT_TICKS}));
        SoundParticles.puff(player);
    }

    /** Valve press amount 0..1 for a remote player's trumpet, or -1 if we know nothing about them. */
    public static float valve(Entity entity, int valve, float partialTick) {
        Remote remote = PLAYERS.get(entity.getId());
        if (remote == null) {
            return -1F;
        }
        return Mth.lerp(partialTick, remote.valvesPrevious[valve], remote.valves[valve]);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Iterator<Map.Entry<Integer, Remote>> it = PLAYERS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            Remote remote = entry.getValue();
            Entity entity = mc.level.getEntity(entry.getKey());
            boolean alive = entity instanceof Player && entity.isAlive() && entity != mc.player;
            if (!alive || !remote.state.playing() || ++remote.silentTicks > TIMEOUT_TICKS) {
                if (remote.voice != null) {
                    remote.voice.release();
                }
                it.remove();
                continue;
            }
            Player player = (Player) entity;
            for (int i = 0; i < 3; i++) {
                remote.valvesPrevious[i] = remote.valves[i];
                float target = (remote.state.valves() >> i & 1) != 0 ? 1F : 0F;
                remote.valves[i] += (target - remote.valves[i]) * 0.6F;
            }
            if (remote.voice == null) {
                remote.voice = new TrumpetVoice(player);
            }
            remote.voice.setVolume(PlayingMode.volumeFor(remote.state.dynamic()));
            remote.voice.tick(remote.state.blowing(), remote.state.concertPitch());
            if (remote.state.blowing()) {
                // the particles are coloured by the written note: concert + a tone
                SoundParticles.tick(player, remote.state.concertPitch() + 2);
            }
        }
        Iterator<Map.Entry<Integer, Toot>> toots = TOOTS.entrySet().iterator();
        while (toots.hasNext()) {
            Toot toot = toots.next().getValue();
            if (toot.ticksLeft()[0]-- > 0) {
                toot.voice().tick(true, toot.pitch());
            } else {
                toot.voice().release();
                toots.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        PLAYERS.values().forEach(r -> {
            if (r.voice != null) {
                r.voice.release();
            }
        });
        PLAYERS.clear();
        TOOTS.values().forEach(t -> t.voice().release());
        TOOTS.clear();
    }

    private RemotePlayers() {}
}
