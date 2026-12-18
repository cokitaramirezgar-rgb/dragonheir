package com.dragonheir.item;

import com.dragonheir.DragonHeirMod;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DragonHeirMod.MODID);

    public static final DeferredItem<Item> DRAGON_TALISMAN =
            ITEMS.register("dragon_talisman", () -> new DragonTalismanItem(new Item.Properties().stacksTo(1)));
}
