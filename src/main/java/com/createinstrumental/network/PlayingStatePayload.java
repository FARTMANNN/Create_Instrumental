package com.createinstrumental.network;

import com.createinstrumental.CreateInstrumental;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: what the sender's instrument is doing right now. Sent whenever it
 * changes, and every half second while in Playing Mode as a keep-alive.
 *
 * @param playing      in Playing Mode
 * @param blowing      a note is sounding
 * @param concertPitch sounding pitch, MIDI semitones (fractional while bending)
 * @param dynamic      0 = pp .. 5 = ff
 * @param valves       bit i set = valve i+1 held
 */
public record PlayingStatePayload(boolean playing, boolean blowing, float concertPitch, byte dynamic, byte valves)
        implements CustomPacketPayload {
    public static final Type<PlayingStatePayload> TYPE = new Type<>(CreateInstrumental.id("playing_state"));
    public static final StreamCodec<ByteBuf, PlayingStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PlayingStatePayload::playing,
            ByteBufCodecs.BOOL, PlayingStatePayload::blowing,
            ByteBufCodecs.FLOAT, PlayingStatePayload::concertPitch,
            ByteBufCodecs.BYTE, PlayingStatePayload::dynamic,
            ByteBufCodecs.BYTE, PlayingStatePayload::valves,
            PlayingStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
