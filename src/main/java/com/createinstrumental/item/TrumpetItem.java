package com.createinstrumental.item;

import com.createinstrumental.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Step 1 placeholder. Right-click plays one test note so we can hear the samples load
 * in the full modpack. Sneak + right-click will enter Playing Mode in step 2.
 */
public class TrumpetItem extends Item {
    public TrumpetItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.create_instrumental.playing_mode_soon"), true);
            }
            return InteractionResultHolder.success(stack);
        }
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                    ModSounds.TRUMPET_ATTACK.get("d5").get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
