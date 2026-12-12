package com.createinstrumental.network;

import com.createinstrumental.CreateInstrumental;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * A short note from a left click outside Playing Mode. Client to server with entityId 0;
 * the server fills in the sender's id and passes it on to the players near them.
 */
public record TootPayload(int entityId, float concertPitch) implements CustomPacketPayload {
    public static final Type<TootPayload> TYPE = new Type<>(CreateInstrumental.id("toot"));
    public static final StreamCodec<ByteBuf, TootPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TootPayload::entityId,
            ByteBufCodecs.FLOAT, TootPayload::concertPitch,
            TootPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
