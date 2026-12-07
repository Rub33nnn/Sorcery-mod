package dev.sorcery.blocks;
import dev.sorcery.Sorcery;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;

public class ModBlocksId {
    private static ResourceKey<Block> create(String name) {
        Identifier id = Sorcery.id(name);
        return ResourceKey.create(Registries.BLOCK, id);
    }
}
