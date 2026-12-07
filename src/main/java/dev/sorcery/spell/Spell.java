package dev.sorcery.spell;

import dev.sorcery.items.custom.FirerodItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Spell {
    //TODO aquí vas a añadir cosas como modificadores, costes entre otras cosas, a medida que los hechizos se hagan mas complejos
    final Level level;
    final Player player;
    final InteractionHand hand;

    public Spell(Level level, Player player, InteractionHand hand) {
        this.level = level;
        this.player = player;
        this.hand = hand;
    }

    /*TODO Sigue refactorizando, en el futuro esta clase crecerá mucho, separa los hechizos en sus propias clases o en
     Clases por tipos de hechizos y manten esta clase abstracta para la estructura general de un hechizo
     */

    //Fire Ball spell
    public void smallFireBallSpell(){
        //Fireball sound
        level.playSound((Entity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

        //Direction

        Vec3 direction =player.getViewVector(1.0F).normalize();;

        //Spawn a fireball in the position of the player
        SmallFireball entity = new SmallFireball(level, player, direction);
        entity.setPos(player.getX(), player.getY() + (double) 1.0f, player.getZ());

        //each spell has its own cooldown
        player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
        level.addFreshEntity(entity);
    }

    public void iceBall(){
        level.playSound((Entity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOW_GOLEM_SHOOT, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

        //Direction

        Vec3 direction =player.getViewVector(1.0F).normalize();;
        double xd = direction.x;
        double yd = player.getEyeY();
        double zd = direction.z;
        double yo = Math.sqrt(xd * xd + zd * zd) * (double)0.2F;

        if(level instanceof ServerLevel serverLevel){
            //Spawn a snowball projectile in the position of the player
            //I copied this from the snow gollem idk if there is an easier way to create a projectile without an iceball item
            ItemStack itemStack  = new ItemStack(Items.SNOWBALL);
            Projectile.spawnProjectile(new Snowball(serverLevel, player, itemStack), serverLevel, itemStack, (projectile) -> projectile.shoot(xd, yd + yo - projectile.getY(), zd, 1.6F, 5.0F));
        }

    }


}
