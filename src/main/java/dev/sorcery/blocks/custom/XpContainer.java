package dev.sorcery.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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

        if (!entity.isSteppingCarefully()) {
            Player player = entity instanceof Player ? (Player) entity : null;
            if (player != null && player.experienceLevel > 0) {
                int totalxpPoints = getTotalxpPoints(player);

                //todo haz la formula para saber cuanta experiencia guardar correctamente, sacala de aquí https://minecraft.wiki/w/Experience
                float xpstored = player.experienceProgress;
                player.sendOverlayMessage(Component.literal("Progreso " + xpstored));
                //player.experienceLevel--;


            }

        }
        super.stepOn(level, pos, onState, entity);
    }

    private static int getTotalxpPoints(Player player) {
        int xpLevel = player.experienceLevel;
        int totalxpPoints;

        //These are the formulas that minecraft use to calculate the level
        // Total experience =
        //level2 + 6 × level (at levels 0–16)
        //2.5 × level2 – 40.5 × level + 360 (at levels 17–31)
        //4.5 × level2 – 162.5 × level + 2220 (at levels 32+)
        totalxpPoints = (xpLevel >= 32)
                ? (int) (4.5 * (xpLevel * xpLevel) - 162.5 * xpLevel + 2220)
                : ( xpLevel > 16)
                    ? (int) (2.5 * (xpLevel * xpLevel) - 40.5 * xpLevel + 360)
                    : (xpLevel * xpLevel) + (6*xpLevel);
        return totalxpPoints;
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
