package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.server.entity.goals.TakeCareOfEggsGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class FurGolemEntity extends Animal implements GeoEntity {
  protected AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

  public FurGolemEntity(EntityType<? extends Animal> p_27557_, Level p_27558_) {
    super(p_27557_, p_27558_);
  }

  public static Builder setCustomAttributes() {
    return Mob.createMobAttributes()
        .add(Attributes.MAX_HEALTH, 20.0)
        .add(Attributes.MOVEMENT_SPEED, 0.3);
  }

  protected void registerGoals() {
    super.registerGoals();
    this.goalSelector.addGoal(0, new TakeCareOfEggsGoal(this, 15));
    this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.9));
    this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
  }

  @Nullable
  public AgeableMob getBreedOffspring(
      @NotNull ServerLevel p_146743_, @NotNull AgeableMob p_146744_) {
    return null;
  }

  @Nullable
  protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
    return SoundEvents.WOOL_BREAK;
  }

  protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
    this.playSound(SoundEvents.WOOL_STEP, 0.15F, 1.0F);
  }

  public static <T extends FurGolemEntity & GeoEntity> AnimationController<T> animController(
      T entity) {
    return new AnimationController(
        entity,
        "movement",
        5,
        event -> {
          event.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
          return PlayState.CONTINUE;
        });
  }

  public void registerControllers(ControllerRegistrar data) {
    data.add(
        new AnimationController[] {
          animController(this)
              .triggerableAnim("interact", RawAnimation.begin().then("hatch", LoopType.PLAY_ONCE))
        });
  }

  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return this.factory;
  }
}
