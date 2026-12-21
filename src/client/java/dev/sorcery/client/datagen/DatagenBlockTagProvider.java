package dev.sorcery.client.datagen;

import dev.sorcery.blocks.ModBlockItemIds;
import dev.sorcery.blocks.ModBlocks;
import dev.sorcery.blocks.ModBlocksId;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;

import java.util.concurrent.CompletableFuture;

public class DatagenBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {

    public DatagenBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlockItemIds.XP_CONTAINER);

        builder(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlockItemIds.XP_CONTAINER);
    }

}
