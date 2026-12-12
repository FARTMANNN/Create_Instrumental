package com.createinstrumental.network;

import com.createinstrumental.client.RemotePlayers;

/** Hands received payloads to client-only code; only ever called on the client. */
final class ClientPackets {
    static void onPlayerPlaying(PlayerPlayingPayload payload) {
        RemotePlayers.update(payload.entityId(), payload.state());
    }

    static void onToot(TootPayload payload) {
        RemotePlayers.toot(payload.entityId(), payload.concertPitch());
    }

    private ClientPackets() {}
}
