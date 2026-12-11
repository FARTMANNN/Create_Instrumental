package com.createinstrumental.registry;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.item.TrumpetItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateInstrumental.MOD_ID);

    public static final DeferredItem<TrumpetItem> TRUMPET =
            ITEMS.register("trumpet", () -> new TrumpetItem(new Item.Properties().stacksTo(1)));

    // ---- trumpet parts (recipe chain) ----
    public static final DeferredItem<Item> BRASS_TUBING = ITEMS.registerSimpleItem("brass_tubing");
    public static final DeferredItem<Item> TRUMPET_MOUTHPIECE = ITEMS.registerSimpleItem("trumpet_mouthpiece");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_TRUMPET_BELL = ITEMS.register(
            "incomplete_trumpet_bell", () -> new SequencedAssemblyItem(new Item.Properties()));
    public static final DeferredItem<Item> TRUMPET_BELL = ITEMS.registerSimpleItem("trumpet_bell");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_VALVE_SECTION = ITEMS.register(
            "incomplete_valve_section", () -> new SequencedAssemblyItem(new Item.Properties()));
    public static final DeferredItem<Item> VALVE_SECTION = ITEMS.registerSimpleItem("valve_section");
    public static final DeferredItem<Item> UNPOLISHED_TRUMPET = ITEMS.registerSimpleItem(
            "unpolished_trumpet", new Item.Properties().stacksTo(1));

    private ModItems() {}
}
