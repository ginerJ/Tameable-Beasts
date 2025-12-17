package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuJustSaddle;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.RideableTBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.RaidCropsTameableGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowOwnerGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowParentGoal;
import com.modderg.tameablebeasts.server.entity.goals.TakeCareOfEggsGoal;
import com.modderg.tameablebeasts.server.entity.goals.TameablePanicGoal;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class ChikoteEntity extends RideableTBAnimal {
  public ChikoteEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
    super(p_21803_, p_21804_);
    this.hasWarmthVariants();
    this.inventory = new TBItemStackHandler(this, 4);
  }

  public static Builder setCustomAttributes() {
    return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3);
  }

  @Override
  public void updateAttributes() {
    double movSpeed = 0.3;
    if (this.isBaby()) {
      movSpeed = 0.2;
    }

    this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(movSpeed);
    double maxHealth = 25.0;
    if (this.isTame()) {
      maxHealth += TBMobConfigs.CHIKOTE.extraTameHP();
    }

    this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
  }

  public static boolean checkChikoteSpawnRules(
      EntityType<ChikoteEntity> p_218242_,
      LevelAccessor p_218243_,
      MobSpawnType p_218244_,
      BlockPos p_218245_,
      RandomSource p_218246_) {
    return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, p_218245_, p_218246_)
        && TBMobConfigs.CHIKOTE.canSpawnConfig();
  }

  protected void registerGoals() {
    super.registerGoals();
    this.addGoals(
        new Goal[] {
          new TameablePanicGoal(this, 1.2),
          new TBFollowOwnerGoal(this, 1.0, 10.0F, 6.0F),
          new FloatGoal(this),
          new RaidCropsTameableGoal(this, 15),
          new SitWhenOrderedToGoal(this),
          new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.CHIKOTE_POI),
          new TemptGoal(this, 1.1, Ingredient.of(TBTagRegistry.Items.CHIKOTE_FOOD), false),
          new WaterAvoidingRandomStrollGoal(this, 1.0),
          new AvoidEntityGoal(this, ScarecrowAllayEntity.class, 8.0F, 2.2, 2.2),
          new RandomSwimmingGoal(this, 1.0, 10),
          new BreedGoal(this, 1.0),
          new TBFollowParentGoal(this, 1.0),
          new LookAtPlayerGoal(this, Player.class, 6.0F),
          new RandomStrollGoal(this, 1.0, 10),
          new RandomLookAroundGoal(this)
        });
  }

  @NotNull
  @Override
  public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
    ItemStack itemstack = player.getItemInHand(hand);
    if (this.isTameFood(itemstack) && !this.isTame()) {
      this.tameTBAnimal(player, itemstack, 10);
      return InteractionResult.SUCCESS;
    } else {
      return super.mobInteract(player, hand);
    }
  }

  @Override
  public Item[] getBrushDrops() {
    return new Item[] {Items.FEATHER};
  }

  @Override
  public float getRidingSpeedMultiplier() {
    return 1.2F;
  }

  public boolean isFood(ItemStack itemStack) {
    return itemStack.is(TBTagRegistry.Items.CHIKOTE_FOOD);
  }

  @Override
  public boolean isTameFood(ItemStack itemStack) {
    return itemStack.is(TBTagRegistry.Items.CHIKOTE_TAME_FOOD);
  }

  @Override
  public EggBlockItem getEgg() {
    return (EggBlockItem) TBItemRegistry.CHIKOTE_EGG_ITEM.get();
  }

  @Override
  protected TBMenu createMenu(int containerId, Inventory playerInventory) {
    return new TBMenuJustSaddle(containerId, playerInventory, this);
  }

  @Override
  public boolean hasSaddle() {
    return !this.isBaby() && this.inventory.getStackInSlot(0).is(Items.SADDLE);
  }

  @Override
  public void aiStep() {
    super.aiStep();
    Vec3 vec3 = this.getDeltaMovement();
    if (!this.onGround() && vec3.y < 0.0) {
      this.setDeltaMovement(vec3.multiply(1.0, 0.8, 1.0));
    }
  }

  public boolean causeFallDamage(
      float p_147187_, float p_147188_, @NotNull DamageSource p_147189_) {
    return false;
  }

  public SoundEvent getAmbientSound() {
    return (SoundEvent) TBSoundRegistry.CHIKOTE_AMBIENT.get();
  }

  public SoundEvent getDeathSound() {
    return (SoundEvent) TBSoundRegistry.CHIKOTE_DEATH.get();
  }

  @Nullable
  protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
    return (SoundEvent) TBSoundRegistry.CHIKOTE_HURT.get();
  }

  protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
    this.playSound((SoundEvent) TBSoundRegistry.CHIKOTE_STEPS.get(), 0.15F, 1.0F);
  }

  @Override
  public SoundEvent getTameSound() {
    return (SoundEvent) TBSoundRegistry.CHIKOTE_HAPPY.get();
  }

  @Override
  public SoundEvent getInteractSound() {
    return (SoundEvent) TBSoundRegistry.CHIKOTE_INTERACT.get();
  }

  @Override
  public void registerControllers(ControllerRegistrar control) {
    control.add(
        new AnimationController[] {
          this.addAnimationTriggers(chikoteAnimController(this))
              .triggerableAnim(
                  "eat_crop", RawAnimation.begin().then("eat_crop", LoopType.PLAY_ONCE))
        });
  }

  public static AnimationController<ChikoteEntity> chikoteAnimController(ChikoteEntity entity) {
    return new AnimationController(
        entity,
        "movement",
        5,
        event -> {
          if (!entity.onGround() && entity.getDeltaMovement().y < 0.0) {
            event
                .getController()
                .setAnimation(RawAnimation.begin().then("riding_up", LoopType.LOOP));
            return PlayState.CONTINUE;
          } else if (entity.isControlledByLocalInstance()) {
            if (event.isMoving()) {
              event
                  .getController()
                  .setAnimation(RawAnimation.begin().then("riding_walk", LoopType.LOOP));
            } else {
              event
                  .getController()
                  .setAnimation(RawAnimation.begin().then("idle_riding", LoopType.LOOP));
            }

            return PlayState.CONTINUE;
          } else {
            return TBAnimControllers.groundState(entity, event);
          }
        });
  }
}
