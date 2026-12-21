package dev.sorcery.client;
import dev.sorcery.client.datagen.DatagenBlockLootTableProvider;
import dev.sorcery.client.datagen.DatagenBlockTagProvider;
import dev.sorcery.client.datagen.DatagenModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class SorceryDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(DatagenModelProvider::new);
		pack.addProvider(DatagenBlockLootTableProvider::new);
		pack.addProvider(DatagenBlockTagProvider::new);
	}
}
