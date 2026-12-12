package com.createinstrumental.network;

import com.createinstrumental.CreateInstrumental;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to clients near the player: another player's {@link PlayingStatePayload}. */
public record PlayerPlayingPayload(int entityId, PlayingStatePayload state) implements CustomPacketPayload {
    public static final Type<PlayerPlayingPayload> TYPE = new Type<>(CreateInstrumental.id("player_playing"));
    public static final StreamCodec<ByteBuf, PlayerPlayingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PlayerPlayingPayload::entityId,
            PlayingStatePayload.STREAM_CODEC, PlayerPlayingPayload::state,
            PlayerPlayingPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
