package com.createinstrumental.network;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.item.InstrumentItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Multiplayer sound: each player's client reports what they're playing, and the server
 * relays it to everyone tracking that player, who then play it themselves (positioned
 * at that player, so it fades with distance like any other sound).
 */
@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetwork {
    /** Bump when a payload changes, so mismatched versions refuse to connect instead of misreading. */
    private static final String VERSION = "1";

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToServer(PlayingStatePayload.TYPE, PlayingStatePayload.STREAM_CODEC, ModNetwork::onPlayingState);
        registrar.playToClient(PlayerPlayingPayload.TYPE, PlayerPlayingPayload.STREAM_CODEC,
                (payload, context) -> ClientPackets.onPlayerPlaying(payload));
        registrar.playBidirectional(TootPayload.TYPE, TootPayload.STREAM_CODEC, ModNetwork::onToot);
    }

    private static boolean holdingInstrument(ServerPlayer player) {
        return player.getMainHandItem().getItem() instanceof InstrumentItem
                || player.getOffhandItem().getItem() instanceof InstrumentItem;
    }

    private static void onPlayingState(PlayingStatePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        boolean playing = payload.playing() && holdingInstrument(player);
        PlayingStatePayload clean = new PlayingStatePayload(playing, playing && payload.blowing(),
                Mth.clamp(payload.concertPitch(), 20F, 110F),
                (byte) Mth.clamp(payload.dynamic(), 0, 5), (byte) (payload.valves() & 7));
        PacketDistributor.sendToPlayersTrackingEntity(player, new PlayerPlayingPayload(player.getId(), clean));
    }

    private static void onToot(TootPayload payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            ClientPackets.onToot(payload);
            return;
        }
        if (context.player() instanceof ServerPlayer player && holdingInstrument(player)) {
            PacketDistributor.sendToPlayersTrackingEntity(player,
                    new TootPayload(player.getId(), Mth.clamp(payload.concertPitch(), 20F, 110F)));
        }
    }

    private ModNetwork() {}
}
