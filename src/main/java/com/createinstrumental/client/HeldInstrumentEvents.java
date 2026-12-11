package com.createinstrumental.client;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.item.InstrumentItem;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

/** Outside Playing Mode, left click with an instrument just puffs sound rings: no swing, no attack. */
@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, value = Dist.CLIENT)
public final class HeldInstrumentEvents {
    @SubscribeEvent
    public static void onAttack(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isAttack() || PlayingMode.isActive() || mc.player == null
                || !(mc.player.getMainHandItem().getItem() instanceof InstrumentItem)) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        SoundParticles.puff(mc.player);
    }

    private HeldInstrumentEvents() {}
}
