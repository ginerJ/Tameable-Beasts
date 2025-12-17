package com.modderg.tameablebeasts.server.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;

public class BeetleDrone extends Animal implements GeoEntity {
  int life = this.random.nextInt(1, 1000);
  public static final RawAnimation FLY = RawAnimation.begin().thenLoop("fly");
  protected AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

  public BeetleDrone(EntityType<? extends Animal> p_27557_, Level p_27558_) {
    super(p_27557_, p_27558_);
    this.navigation = new FlyingPathNavigation(this, this.level());
    this.moveControl = new FlyingMoveControl(this, 20, false);
  }

  @NotNull
  public MobType getMobType() {
    return MobType.ARTHROPOD;
  }

  public static Builder setCustomAttributes() {
    return Mob.createMobAttributes()
        .add(Attributes.FLYING_SPEED, 0.3)
        .add(Attributes.MOVEMENT_SPEED, 0.3)
        .add(Attributes.ATTACK_DAMAGE, 1.5)
        .add(Attributes.MAX_HEALTH, 1.0);
  }

  protected void registerGoals() {
    super.registerGoals();
    this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1.5, true));
    this.goalSelector.addGoal(0, new WaterAvoidingRandomFlyingGoal(this, 1.0));
  }

  public void tick() {
    super.tick();
    if (this.life-- == 0) {
      this.explodeDrone();
    }
  }

  public boolean doHurtTarget(@NotNull Entity p_21372_) {
    boolean value = super.doHurtTarget(p_21372_);
    this.explodeDrone();
    return value;
  }

  private void explodeDrone() {
    if (!this.level().isClientSide()) {
      int particleCount = 20;
      double radius = 1.0;
      double speed = 0.1;

      for (int i = 0; i < particleCount; i++) {
        double tita = Math.random() * 2.0 * Math.PI;
        double fi = Math.random() * Math.PI;
        double xDir = Math.sin(fi) * Math.cos(tita);
        double yDir = Math.sin(fi) * Math.sin(tita);
        double zDir = Math.cos(fi);
        double xOffset = xDir * radius;
        double yOffset = yDir * radius;
        double zOffset = zDir * radius;
        ((ServerLevel) this.level())
            .sendParticles(
                ParticleTypes.GLOW,
                this.getX(),
                this.getY(),
                this.getZ(),
                1,
                xOffset,
                yOffset,
                zOffset,
                speed);
      }

      this.playSound(SoundEvents.SHULKER_BULLET_HIT, 1.0F, 1.0F);
      this.remove(RemovalReason.UNLOADED_TO_CHUNK);
    }
  }

  public boolean isNoGravity() {
    return true;
  }

  public boolean causeFallDamage(
      float p_147187_, float p_147188_, @NotNull DamageSource p_147189_) {
    return false;
  }

  @Nullable
  public AgeableMob getBreedOffspring(
      @NotNull ServerLevel p_146743_, @NotNull AgeableMob p_146744_) {
    return null;
  }

  public void registerControllers(ControllerRegistrar controllerRegistrar) {
    controllerRegistrar.add(
        new AnimationController[] {
          new AnimationController(this, "movement", 5, state -> state.setAndContinue(FLY))
        });
  }

  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return this.factory;
  }
}
