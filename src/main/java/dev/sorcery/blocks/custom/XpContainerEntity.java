package dev.sorcery.blocks.custom;

import dev.sorcery.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class XpContainerEntity extends BlockEntity {
    private int clicks = 0;
    private int xpstored = 0;
    private final int maxXp = 30970; //Exactly 100 levels starting from 0
    private long tickCount = 0;

    @Override
    protected void saveAdditional(ValueOutput output) {
        output.putInt("xpstored", this.xpstored);

        super.saveAdditional(output);

    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.xpstored = input.getIntOr("xpstored", 0);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup){
        return saveWithoutMetadata(registryLookup);
    }

    @Override
    public void setChanged() {
        super.setChanged();

        if (level == null) return;

        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);

        if(this.level instanceof ServerLevel serverLevel) {
            if(this.xpstored > 0) {
                ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos),xpstored);
            }
        }
    }

    public int getClicks() {
        return xpstored;
    }

    public void incrementClicks() {
        clicks++;
        setChanged();
    }

    public int getXpstored() {
        return xpstored;
    }

    public int removeXpstored(int xp) {
        xpstored -= xp;
        setChanged();

        return xp;
    }

    public void storeXpPoint(Player player, final Level level){
        //If the player has more than 10% of their xp bar it reduces its bar in 10% and store the xp
        if(player.experienceProgress - 0.1F > 0){
            level.playSound((Entity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.GRINDSTONE_USE, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
            float _xpstored = ((float) player.getXpNeededForNextLevel() / 100) * 10; //how many xp points are 10% of the actual level
            //player.sendOverlayMessage(Component.literal("Hay " + _xpstored + " puntos"));
            player.experienceProgress -= 0.1F; //Each iteration on this method subtracts 10% of the XP bar
            xpstored += (int) _xpstored;
        }else{
            //if not, it stored the xp remaining
            float xpremaining = player.getXpNeededForNextLevel() * player.experienceProgress;
            xpstored += (xpremaining > 1) ? (int) xpremaining : 1; //the remain xp should never be > 1, but just in case if it is, store 1 point
            player.experienceProgress = 0;
        }

    }


    public int storeXpLevel(Player player, final Level level) {

        level.playSound((Entity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.experienceLevel--;
        xpstored += player.getXpNeededForNextLevel();

        return 0;
    }

    //Stores  1 level every 5 ticks
    public boolean canStore(){
        tickCount++;
        if(tickCount > 5){
            tickCount = 0;
            return true;
        }
        return false;
    }

    public XpContainerEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.XP_CONTAINER_BLOCK_ENTITY_TYPE, pos, state);
    }
}

