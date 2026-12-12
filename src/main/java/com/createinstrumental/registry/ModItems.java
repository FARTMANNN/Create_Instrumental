package com.createinstrumental.registry;

import com.createinstrumental.CreateInstrumental;
import com.createinstrumental.item.TromboneItem;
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
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_TRUMPET_VALVE = ITEMS.register(
            "incomplete_trumpet_valve", () -> new SequencedAssemblyItem(new Item.Properties()));
    public static final DeferredItem<Item> TRUMPET_VALVE = ITEMS.registerSimpleItem("trumpet_valve");
    public static final DeferredItem<Item> UNPOLISHED_TRUMPET = ITEMS.registerSimpleItem(
            "unpolished_trumpet", new Item.Properties().stacksTo(1));

    public static final DeferredItem<TromboneItem> TROMBONE =
            ITEMS.register("trombone", () -> new TromboneItem(new Item.Properties().stacksTo(1)));

    // ---- trombone parts ----
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_TROMBONE_SLIDE = ITEMS.register(
            "incomplete_trombone_slide", () -> new SequencedAssemblyItem(new Item.Properties()));
    public static final DeferredItem<Item> TROMBONE_SLIDE = ITEMS.registerSimpleItem("trombone_slide");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_TROMBONE_BELL = ITEMS.register(
            "incomplete_trombone_bell", () -> new SequencedAssemblyItem(new Item.Properties()));
    public static final DeferredItem<Item> TROMBONE_BELL = ITEMS.registerSimpleItem("trombone_bell");
    public static final DeferredItem<Item> UNPOLISHED_TROMBONE = ITEMS.registerSimpleItem(
            "unpolished_trombone", new Item.Properties().stacksTo(1));

    private ModItems() {}
}
