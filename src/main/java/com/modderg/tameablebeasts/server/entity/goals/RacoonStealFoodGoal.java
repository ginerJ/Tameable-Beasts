package com.modderg.tameablebeasts.server.entity.goals;

import com.modderg.tameablebeasts.server.entity.RacoonEntity;
import java.util.EnumSet;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class RacoonStealFoodGoal extends Goal {
  private static final TargetingConditions POLEN_TARGETING =
      TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight();
  protected final RacoonEntity mob;
  protected final Level level;
  protected final double speedModifier;
  protected Entity entity;
  protected ItemStack item = new ItemStack(Items.HONEYCOMB);

  public RacoonStealFoodGoal(RacoonEntity racoon, double speedMod) {
    this.mob = racoon;
    this.level = racoon.level();
    this.speedModifier = speedMod;
    this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
  }

  public boolean canUse() {
    return !this.mob.isBaby()
        && this.mob.tickCount % 20 == 0
        && this.hasTargetBeeOrPlayerNearBy()
        && !this.mob.isBellyFull();
  }

  public boolean canContinueToUse() {
    return this.mob.tickCount % 20 == 0
        && this.entity != null
        && (this.entity instanceof Bee bee && bee.hasNectar()
            || this.entity instanceof Player player
                && player.getItemInHand(InteractionHand.MAIN_HAND).isEdible());
  }

  public void stop() {
    super.stop();
    this.entity = null;
  }

  public void tick() {
    this.mob.getLookControl().setLookAt(this.entity, 10.0F, (float) this.mob.getMaxHeadXRot());
    this.mob.getNavigation().moveTo(this.entity, this.speedModifier);
    if (this.mob.distanceToSqr(this.entity) < 2.5) {
      if (this.entity instanceof Bee b) {
        b.dropOffNectar();
      } else if (this.entity instanceof Player p && !this.mob.isOwnedBy(p)) {
        p.getItemInHand(InteractionHand.MAIN_HAND).shrink(1);
      }

      this.mob.setBellyFull(true);
      if (this.mob.level() instanceof ServerLevel) {
        this.mob.triggerAnim("movement", "interact");
      }

      this.mob.playSound(new ItemStack(Items.POTATO).getItem().getEatingSound(), 0.15F, 1.0F);
      this.mob
          .level()
          .addParticle(
              new ItemParticleOption(ParticleTypes.ITEM, this.item),
              this.mob.getX(),
              this.mob.getY(),
              this.mob.getZ(),
              0.0,
              0.0,
              0.0);
    }
  }

  private boolean hasTargetBeeOrPlayerNearBy() {
    for (LivingEntity ent :
        this.level.getNearbyEntities(
            LivingEntity.class,
            POLEN_TARGETING,
            this.mob,
            this.mob.getBoundingBox().inflate(8.0))) {
      if (ent instanceof Bee b && b.hasNectar()) {
        this.entity = b;
        break;
      }

      if (ent instanceof Player b
          && !this.mob.isOwnedBy(b)
          && b.getItemInHand(InteractionHand.MAIN_HAND).isEdible()) {
        this.entity = b;
        break;
      }
    }

    return this.entity != null;
  }
}
