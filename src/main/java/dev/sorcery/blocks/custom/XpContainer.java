package dev.sorcery.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class XpContainer extends BaseEntityBlock {
    public XpContainer(Properties settings) {
        super(settings);
    }

    private int xpStoreed;

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new XpContainerEntity(pos, state);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState onState, Entity entity) {
        if(!(level.getBlockEntity(pos)instanceof XpContainerEntity xpContainerEntity)) {
            super.stepOn(level, pos, onState, entity);
            return;
        }

        if(!entity.isSteppingCarefully() && entity instanceof Player player && player.experienceLevel > 0) {

            if(xpContainerEntity.canStore()) {
                //First the xp bar must be reduce to 0, then it starts consuming the whole level
                if(player.experienceProgress > 0) {
                    //player.sendOverlayMessage(Component.literal("Barra de experiencia " + player.experienceProgress));
                    xpContainerEntity.storeXpPoint(player, level);
                }else{
                    xpContainerEntity.storeXpLevel(player, level);
                    //player.sendOverlayMessage(Component.literal("Se guardaron " + stored + " puntos"));
                }

            }
        }

        super.stepOn(level, pos, onState, entity);
    }


    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if(!(level.getBlockEntity(pos) instanceof XpContainerEntity xpContainerEntity)) {
            return super.useWithoutItem(state, level, pos, player, hitResult);
        }

        xpContainerEntity.incrementClicks();

        if(level.isClientSide()){
            player.sendOverlayMessage(Component.literal("Hay guardados " + xpContainerEntity.getClicks() + " puntos de experiencia"));
        }


        return InteractionResult.SUCCESS;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof XpContainerEntity xpContainerEntity)) {
            return super.getDestroyProgress(state, player, level, pos);
        }

        xpStoreed = xpContainerEntity.getXpstored();
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        if(!(level.getBlockEntity(pos) instanceof XpContainerEntity xpContainerEntity)) {
            super.spawnAfterBreak(state, level, pos, tool, dropExperience);
            return;
        }

        int xpStored = xpContainerEntity.getXpstored();
        this.popExperience(level, pos, xpStored);
    }

    //Function not used, but i'll leave this code here if i needed after
    private static int getTotalxpPoints(int xpLevel) {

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

}
