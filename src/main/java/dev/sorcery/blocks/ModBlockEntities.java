package dev.sorcery.blocks;

import dev.sorcery.Sorcery;
import dev.sorcery.blocks.custom.XpContainerEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {

    public static void initialize() {}


    public static final BlockEntityType<XpContainerEntity>
    XP_CONTAINER_BLOCK_ENTITY_TYPE = register(
            "xp_container",
            XpContainerEntity::new,
            ModBlocks.XP_CONTAINER
    );

    private static <T extends BlockEntity>BlockEntityType<T> register(
            String name,
            FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory,
            Block... blocks
    ){
        Identifier id = Sorcery.id(name);

        return Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                id,
                FabricBlockEntityTypeBuilder.<T>create(
                        entityFactory,
                        blocks
                ).build()
        );
    }
}
