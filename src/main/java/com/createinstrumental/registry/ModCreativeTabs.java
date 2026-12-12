package com.createinstrumental.registry;

import com.createinstrumental.CreateInstrumental;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateInstrumental.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.create_instrumental"))
                    .icon(() -> ModItems.TRUMPET.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(ModItems.TRUMPET.get());
                        output.accept(ModItems.UNPOLISHED_TRUMPET.get());
                        output.accept(ModItems.TRUMPET_BELL.get());
                        output.accept(ModItems.TRUMPET_VALVE.get());
                        output.accept(ModItems.BRASS_TUBING.get());
                        output.accept(ModItems.TRUMPET_MOUTHPIECE.get());
                        output.accept(ModItems.TROMBONE.get());
                        output.accept(ModItems.UNPOLISHED_TROMBONE.get());
                        output.accept(ModItems.TROMBONE_SLIDE.get());
                        output.accept(ModItems.TROMBONE_BELL.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
