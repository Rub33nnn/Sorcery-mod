package dev.sorcery.items;


import dev.sorcery.Sorcery;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModItemsIds {

    //#################################################
    //# Rods
    //#################################################
    //Normal Rod
    public static final ResourceKey<Item> MAGIC_ROD = create("magic_rod");

    //Fire Rod
    public static final ResourceKey<Item> FIRE_ROD = create("fire_rod");

    //Ice Rod
    public static final ResourceKey<Item> ICE_ROD = create("ice_rod");


    public static ResourceKey<Item> create(String name) {
        return ResourceKey.create(Registries.ITEM, Sorcery.id(name));
    }
}

