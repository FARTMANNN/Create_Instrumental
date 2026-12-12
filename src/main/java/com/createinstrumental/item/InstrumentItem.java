package com.createinstrumental.item;

import com.createinstrumental.music.Instrument;
import java.util.function.Consumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Base for every playable instrument. Sneak + right-click enters Playing Mode,
 * which is handled on the client by {@code PlayingMode}.
 */
public abstract class InstrumentItem extends Item {
    /** Set by the client at startup; a no-op on dedicated servers. */
    public static Consumer<Player> enterPlayingMode = player -> {};

    private final Instrument instrument;

    protected InstrumentItem(Instrument instrument, Properties properties) {
        super(properties);
        this.instrument = instrument;
    }

    public Instrument instrument() {
        return instrument;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && !player.isPassenger()) {
            if (level.isClientSide) {
                enterPlayingMode.accept(player);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return useOutsidePlayingMode(level, player, hand);
    }

    protected InteractionResultHolder<ItemStack> useOutsidePlayingMode(Level level, Player player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
