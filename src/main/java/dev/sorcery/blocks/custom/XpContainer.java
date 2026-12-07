package dev.sorcery.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class XpContainer extends BaseEntityBlock {
    public XpContainer(Properties settings) {
        super(settings);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new XpContainerEntity(pos, state);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState onState, Entity entity) {
        //TODO mira si la mesa de encantamiento o el yunque tienen la respuesta a esto
        //int xp = player.getexperiencianocxd;
        if (!entity.isSteppingCarefully()) {
            //interact(onState, level, pos);
        }
        super.stepOn(level, pos, onState, entity);
    }



    /* No quito esto por que lo voy a necesitar mas adelante
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if(!(level.getBlockEntity(pos) instanceof XpContainerEntity xpContainerEntity)) {
            return super.useWithoutItem(state, level, pos, player, hitResult);
        }

        xpContainerEntity.incrementClicks();

        if(level.isClientSide()){
            player.sendOverlayMessage(Component.literal("Haz dado " + xpContainerEntity.getClicks() + " veces"));
        }


        return InteractionResult.SUCCESS;
    }*/
}
