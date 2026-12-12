package com.createinstrumental.client.ponder;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.registry.ModItems;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Registers the instruments' Ponder scenes (hold W over the item). */
public class InstrumentalPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return CreateInstrumental.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(ModItems.TRUMPET.getId())
                .addStoryBoard("trumpet/playing", TrumpetScenes::playing);
        helper.forComponents(ModItems.TROMBONE.getId())
                .addStoryBoard("trombone/playing", TromboneScenes::playing);
    }
}
