package dev.sorcery.items.custom;

import dev.sorcery.spell.Spell;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class IcerodItem extends Item {
    public IcerodItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        //The fabric documentation says that I should add this and I believe them
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        //Use iceball spell
        Spell spell = new Spell(level, player, hand);

        spell.iceBall();

        return InteractionResult.SUCCESS;
    }
}
