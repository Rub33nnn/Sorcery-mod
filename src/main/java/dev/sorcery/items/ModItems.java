package dev.sorcery.items;

import dev.sorcery.Sorcery;
import dev.sorcery.blocks.ModBlocks;
import dev.sorcery.items.custom.FirerodItem;
import dev.sorcery.items.custom.IcerodItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class ModItems{

    public static final Item MAGIC_ROD = register(
            ModItemsIds.MAGIC_ROD,
            Item::new,
            new Item.Properties().stacksTo(1)
    );

    public static final Item FIRE_ROD = register(
            ModItemsIds.FIRE_ROD,
            FirerodItem::new,
            new Item.Properties().stacksTo(1)
    );

    public static final Item ICE_ROD = register(
            ModItemsIds.ICE_ROD,
            IcerodItem::new,
            new Item.Properties().stacksTo(1)
    );

    //Creative Tabs
    public static final ResourceKey<CreativeModeTab> CUSTOM_CREATIVE_TAB_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), Sorcery.id("creative_tab")
    );
    public static final CreativeModeTab CUSTOM_CREATIVE_TAB = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(ModItems.MAGIC_ROD))
            .title(Component.translatable("creativeTab.sorcery"))
            .displayItems((params, output) -> {
                //Items
                output.accept(ModItems.MAGIC_ROD);
                output.accept(ModItems.FIRE_ROD);
                output.accept(ModItems.ICE_ROD);

                //Blocks
                //TODO haz bloques
                output.accept(ModBlocks.XP_CONTAINER.asItem());


            }).build();



    public static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> ItemFactory, Item.Properties settings) {
        //Item Instance
        Item item = ItemFactory.apply(settings.setId(itemKey));

        //Register Item
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);


        return item;
    }

    public static void initialize(){
        //Register Creative tab
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CUSTOM_CREATIVE_TAB_KEY, CUSTOM_CREATIVE_TAB);
    }

}
