package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.registry.TBEntityRegistry;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.FlyingTBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.IncludesSitingRidingMeleeAttackGoal;
import com.modderg.tameablebeasts.server.entity.goals.NoFlyRandomStrollGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowParentGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBWaterAvoidRandomFlyingGoal;
import com.modderg.tameablebeasts.server.entity.goals.TakeCareOfEggsGoal;
import com.modderg.tameablebeasts.server.entity.goals.TameablePanicGoal;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.util.ClientUtils;

public class ShinyBeetleEntity extends FlyingTBAnimal {
  int flyingSoundCount = 80;
  int particleCount = 5;

  public ShinyBeetleEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
    super(p_21803_, p_21804_);
    this.hasWarmthVariants();
    this.extraTameParticles = ParticleTypes.GLOW;
  }

  @NotNull
  public MobType getMobType() {
    return MobType.ARTHROPOD;
  }

  public static Builder setCustomAttributes() {
    return Mob.createMobAttributes()
        .add(Attributes.MAX_HEALTH, 8.0)
        .add(Attributes.MOVEMENT_SPEED, 0.3)
        .add(Attributes.FLYING_SPEED, 0.2)
        .add(Attributes.ATTACK_DAMAGE, 2.0)
        .add(Attributes.ARMOR, 15.0);
  }

  @Override
  public void updateAttributes() {
    double movSpeed = 0.3;
    if (this.isBaby()) {
      movSpeed = 0.1;
    }

    this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(movSpeed);
    double maxHealth = 10.0;
    if (this.isTame()) {
      maxHealth += TBMobConfigs.GROUND_BEETLE.extraTameHP();
    }

    this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
  }

  public static boolean checkFlyingBeetleSpawnRules(
      EntityType<ShinyBeetleEntity> p_218242_,
      LevelAccessor p_218243_,
      MobSpawnType p_218244_,
      BlockPos p_218245_,
      RandomSource p_218246_) {
    return TBMobConfigs.SHINY_BEETLE.canSpawnConfig();
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.addGoals(
        new Goal[] {
          new SitWhenOrderedToGoal(this),
          new OwnerHurtTargetGoal(this),
          new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.FLYING_BEETLE_POI),
          new TameablePanicGoal(this, 1.25),
          new TemptGoal(this, 1.1, Ingredient.of(TBTagRegistry.Items.SHINY_BEETLE_FOOD), false),
          new NoFlyRandomStrollGoal(this, 1.0),
          new BreedGoal(this, 1.0),
          new AvoidEntityGoal(this, Player.class, 6.0F, 1.0, 1.2),
          new TBWaterAvoidRandomFlyingGoal(this, 1.0, 80),
          new TBFollowParentGoal(this, 1.0),
          new LookAtPlayerGoal(this, Player.class, 6.0F),
          new RandomLookAroundGoal(this)
        });
    this.addTargetGoals(
        new Goal[] {
          new IncludesSitingRidingMeleeAttackGoal(this, 1.0, true),
          new OwnerHurtTargetGoal(this),
          new OwnerHurtByTargetGoal(this)
        });
  }

  @Override
  public void tick() {
    super.tick();
    if (!this.level().isClientSide()) {
      if (this.isServerFlying() && this.flyingSoundCount-- == 0) {
        this.playSound((SoundEvent) TBSoundRegistry.BEETLE_FLY.get());
        this.flyingSoundCount = 15;
      }
    } else if (this.isClientFlying() && this.particleCount-- == 0) {
      this.level()
          .addParticle(
              ParticleTypes.GLOW,
              this.getRandomX(0.6),
              this.getRandomY(),
              this.getRandomZ(0.6),
              0.0,
              0.0,
              0.0);
      this.particleCount = 5;
    }

    if (!this.isOrderedToSit() && this.getTarget() != null && this.tickCount % 80 == 0) {
      spawnDroneWithTarget(this, this.getTarget());
    }
  }

  @NotNull
  @Override
  public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
    ItemStack itemstack = player.getItemInHand(hand);
    if (this.isTameFood(itemstack) && !this.isTame()) {
      this.tameTBAnimal(player, itemstack, 20);
      return InteractionResult.SUCCESS;
    } else {
      return super.mobInteract(player, hand);
    }
  }

  @Override
  public Item[] getBrushDrops() {
    return new Item[] {
      (Item) TBItemRegistry.BEETLE_ARMOR_PIECE.get(), (Item) TBItemRegistry.BEETLE_DUST.get()
    };
  }

  @Override
  public boolean isTameFood(ItemStack itemStack) {
    return itemStack.is(TBTagRegistry.Items.SHINY_BEETLE_FOOD);
  }

  public boolean isFood(ItemStack itemStack) {
    return itemStack.is(TBTagRegistry.Items.SHINY_BEETLE_TAME_FOOD);
  }

  @Override
  protected Boolean shouldFly() {
    Entity owner = this.getOwner();
    return super.shouldFly()
        && !this.isBaby()
        && (this.getGoalsRequireFlying() && (!this.isTame() || this.isWandering())
            || !this.hasControllingPassenger() && (this.isAggressive() || this.isOverFluidOrVoid())
            || owner != null
                && (this.distanceTo(owner) > 10.0F && !this.isWandering()
                    || this.isServerFlying() && !owner.onGround()));
  }

  @Override
  public EggBlockItem getEgg() {
    return (EggBlockItem) TBItemRegistry.FLYING_BEETLE_EGG_ITEM.get();
  }

  @Override
  public boolean doHurtTarget(@NotNull Entity entity) {
    if (!this.isBaby() && entity instanceof LivingEntity living) {
      if (this.random.nextInt(100) < 5) {
        this.spawnAtLocation((ItemLike) TBItemRegistry.BEETLE_DUST.get());
      }

      spawnDroneWithTarget(this, living);
      spawnDroneWithTarget(this, living);
    }

    return super.doHurtTarget(entity);
  }

  public boolean hurt(@NotNull DamageSource source, float p_27568_) {
    if (!this.isBaby() && source.getEntity() instanceof LivingEntity living) {
      spawnDroneWithTarget(this, living);
      spawnDroneWithTarget(this, living);
      spawnDroneWithTarget(this, living);
    }

    return super.hurt(source, p_27568_);
  }

  public static void spawnDroneWithTarget(LivingEntity entity, LivingEntity target) {
    BeetleDrone drone =
        (BeetleDrone) ((EntityType) TBEntityRegistry.BEETLE_DRONE.get()).create(entity.level());
    if (drone != null) {
      RandomSource random = entity.getRandom();
      drone.setTarget(target);
      drone.setPos(
          entity.getX() + (double) ((random.nextFloat() - random.nextFloat()) * 2.0F),
          entity.getY() + (double) random.nextFloat(),
          entity.getZ() + (double) ((random.nextFloat() - random.nextFloat()) * 2.0F));
      entity.level().addFreshEntity(drone);
      drone.playSound(SoundEvents.BEEHIVE_EXIT, 1.0F, 1.0F);
    }
  }

  public SoundEvent getAmbientSound() {
    return (SoundEvent) TBSoundRegistry.BEETLE_AMBIENT.get();
  }

  public SoundEvent getDeathSound() {
    return (SoundEvent) TBSoundRegistry.BEETLE_DEATH.get();
  }

  @Nullable
  protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
    return (SoundEvent) TBSoundRegistry.BEETLE_HURT.get();
  }

  protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
    this.playSound((SoundEvent) TBSoundRegistry.BEETLE_STEPS.get(), 0.15F, 1.0F);
  }

  @Override
  public SoundEvent getTameSound() {
    return (SoundEvent) TBSoundRegistry.BEETLE_INTERACT.get();
  }

  @Override
  public SoundEvent getInteractSound() {
    return (SoundEvent) TBSoundRegistry.BEETLE_INTERACT.get();
  }

  @Override
  public void registerControllers(ControllerRegistrar control) {
    control.add(
        new AnimationController[] {
          this.addAnimationTriggers(TBAnimControllers.flyWalkingController(this))
              .setSoundKeyframeHandler(
                  state -> {
                    Player player = ClientUtils.getClientPlayer();
                    if (player != null) {
                      player.playSound((SoundEvent) TBSoundRegistry.BEETLE_FLY.get());
                    }
                  })
        });
  }
}
