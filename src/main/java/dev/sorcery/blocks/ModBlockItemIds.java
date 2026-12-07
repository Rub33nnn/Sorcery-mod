package dev.sorcery.blocks;

import dev.sorcery.Sorcery;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;

public class ModBlockItemIds {
    public static final BlockItemId XP_CONTAINER = create("xpcontainer_block");

    private static BlockItemId create(String name) {
        Identifier id = Sorcery.id(name);
        return BlockItemId.create(id, id);
    }
}

