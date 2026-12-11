package com.createinstrumental.registry;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.item.TrumpetItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateInstrumental.MOD_ID);

    public static final DeferredItem<TrumpetItem> TRUMPET =
            ITEMS.register("trumpet", () -> new TrumpetItem(new Item.Properties().stacksTo(1)));

    private ModItems() {}
}
