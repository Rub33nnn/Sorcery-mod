package dev.sorcery.client.datagen;

import dev.sorcery.blocks.ModBlocks;
import dev.sorcery.items.ModItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;

public class DatagenModelProvider extends FabricModelProvider {
    public DatagenModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
    blockModelGenerators.createTrivialCube(ModBlocks.XP_CONTAINER);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        itemModelGenerators.generateFlatItem(ModItems.FIRE_ROD, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.ICE_ROD, ModelTemplates.FLAT_HANDHELD_ITEM);

    }

    @Override
    public String getName() {
        return "DatagenModelProvider";
    }
}
