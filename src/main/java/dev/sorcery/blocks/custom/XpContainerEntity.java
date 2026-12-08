package dev.sorcery.blocks.custom;

import dev.sorcery.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class XpContainerEntity extends BlockEntity {
    private int clicks = 0;
    private int xpstored = 0;
    private final int maxXp = 30970; //Exactly 100 levels starting from 0

    public int getClicks() {
        return clicks;
    }

    public void incrementClicks() {
        clicks++;
        setChanged();
    }

    public int storeXp(int xpcuantity) {
        if(xpstored < maxXp && xpstored + xpcuantity < maxXp) {
            //Comprovation to avoid stored xp exceed the xp limit
            xpstored += xpcuantity;
        }

        return xpstored;
    }

    public XpContainerEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.XP_CONTAINER_BLOCK_ENTITY_TYPE, pos, state);
    }
}
