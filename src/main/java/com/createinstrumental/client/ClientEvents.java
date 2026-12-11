package com.createinstrumental.client;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = CreateInstrumental.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        // Temporary until Playing Mode: valve keys work whenever a trumpet is in hand,
        // so the valve animation can be checked in game.
        boolean holding = player != null && mc.screen == null
                && (player.getMainHandItem().is(ModItems.TRUMPET.get())
                    || player.getOffhandItem().is(ModItems.TRUMPET.get()));
        for (int i = 0; i < 3; i++) {
            TrumpetValves.setPressed(i, holding && ClientSetup.VALVE_KEYS[i].isDown());
        }
        TrumpetValves.tick();
    }

    private ClientEvents() {}
}
