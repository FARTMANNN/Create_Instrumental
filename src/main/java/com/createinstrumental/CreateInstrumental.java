package com.createinstrumental;

import com.createinstrumental.registry.ModCreativeTabs;
import com.createinstrumental.registry.ModItems;
import com.createinstrumental.registry.ModParticles;
import com.createinstrumental.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(CreateInstrumental.MOD_ID)
public final class CreateInstrumental {
    public static final String MOD_ID = "create_instrumental";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateInstrumental(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModParticles.PARTICLES.register(modBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
