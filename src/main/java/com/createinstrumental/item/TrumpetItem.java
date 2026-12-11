package com.createinstrumental.item;

import com.createinstrumental.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TrumpetItem extends InstrumentItem {
    public TrumpetItem(Properties properties) {
        super(properties);
    }

    /** Plain right-click still plays one test note until real playing lands in step 3. */
    @Override
    protected InteractionResultHolder<ItemStack> useOutsidePlayingMode(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                    ModSounds.TRUMPET_ATTACK.get("d5").get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
