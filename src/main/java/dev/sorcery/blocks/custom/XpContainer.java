package dev.sorcery.blocks.custom;

import com.mojang.logging.LogUtils;
import dev.sorcery.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class XpContainer extends BaseEntityBlock {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final BooleanProperty TRIGGERED = BooleanProperty.create("triggered");

    public XpContainer(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(TRIGGERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIGGERED);
    }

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

            //it won't store xp if it has a redstone signal
            if(xpContainerEntity.canStore() && !level.hasNeighborSignal(pos)) {
                //First the xp bar must be reduced to 0, then it starts consuming the whole level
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
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        boolean shouldTrigger = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
        //boolean isTriggered = (Boolean) state.getValue(TRIGGERED);

        if(shouldTrigger) {
            level.scheduleTick(pos, this, 5);
            //level.setBlock(pos, (BlockState)state.setValue(TRIGGERED, true), 2);

        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        dispenseXP(level, pos);
        if(level.hasNeighborSignal(pos)){
            level.scheduleTick(pos, this, 5);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        //TODO botella de experiencia
        if(!(level.getBlockEntity(pos) instanceof XpContainerEntity xpContainerEntity)) {
            return super.useWithoutItem(state, level, pos, player, hitResult);
        }

        if(itemStack.isEmpty()){
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        //If the held item is a glass bottle it turns it into an experience bottle
        if(itemStack.is(Items.GLASS_BOTTLE)){

            if(xpContainerEntity.getXpstored() > 8) { //The XPbottle give to the player a random number of xp points, so just pick a midpoint between the values
                level.playSound((Entity)null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.5F, 0.7F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
                level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                //The xp bottle drops experience orbs worth 3–11, the same random value is removed from the container
                //Sometimes you could obtain more or less experience than the stored, before code this I didn't know the xp bottle had a random factor
                int xpPoints = level.getRandom().nextInt(3,12);
                xpContainerEntity.removeXpstored(xpPoints);
                return InteractionResult.SUCCESS.heldItemTransformedTo(turnBottleIntoItem(itemStack, player, Items.EXPERIENCE_BOTTLE.getDefaultInstance()));
            }

        }

        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    //This method is copied directly from the glass bottle behavior, and it works, maybe there is a better way to transform a glass bottle into an experience bottle, but this works so...
    protected ItemStack turnBottleIntoItem(final ItemStack itemStack, final Player player, final ItemStack itemStackToTurnInto) {
        player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
        return ItemUtils.createFilledResult(itemStack, player, itemStackToTurnInto);
    }

    private static void dispenseXP(final ServerLevel level, final BlockPos pos){
        XpContainerEntity blockentity = (XpContainerEntity) level.getBlockEntity(pos, ModBlockEntities.XP_CONTAINER_BLOCK_ENTITY_TYPE).orElse((null));
        if(blockentity == null){
            LOGGER.warn("no dispenseXP");
        }else{
            //LOGGER.warn("dispenseXP");
            //It dispenses 100 xp points if it has it, if not, dispense de remain xp
            int _xpstored = blockentity.getXpstored();
            if(_xpstored >= 100){
                int xpdispensed = blockentity.removeXpstored(100);
                spawnxpOrbs(xpdispensed, level, pos);
            }else if(_xpstored > 0){
                int xpdispensed = blockentity.removeXpstored(_xpstored);
                spawnxpOrbs(xpdispensed, level, pos);
            }

        }
    }

    private static void spawnxpOrbs(int xppoints, ServerLevel level, BlockPos pos){
        LOGGER.warn("dispenseXP");
        level.playSound((Entity)null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.5F, 0.7F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        ExperienceOrb.awardWithDirection(level, Vec3.atCenterOf(pos), new Vec3(0, 3, 0), xppoints);
    }

    //Function not used, but I'll leave this code here if I needed after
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
