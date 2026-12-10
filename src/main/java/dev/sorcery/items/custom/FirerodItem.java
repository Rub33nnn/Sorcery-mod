package dev.sorcery.items.custom;

import dev.sorcery.spell.Spell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FirerodItem extends Item {

    public FirerodItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {

        //TODO
        //Para la experiencia
        //Usa el parámetro de la experiencia total por nivel
        //La experiencia faltante para el siguiente nivel y la barra de nivel
        //Con eso puedes ir calculando para restar los costes de los hechizos


        //The fabric documentation says that I should add this and I believe them
        if(level.isClientSide()){
            return InteractionResult.SUCCESS;
        }

        //Use fireball spell
        Spell spell = new Spell(level, player, hand);

        spell.smallFireBallSpell();

        return InteractionResult.SUCCESS;
    }
}
