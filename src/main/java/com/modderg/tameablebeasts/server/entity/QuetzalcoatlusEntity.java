package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.CustomJumpMeter;
import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuQuetzal;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.ModCommonConfigs;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.FlyingRideableTBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.IncludesSitingRidingMeleeAttackGoal;
import com.modderg.tameablebeasts.server.entity.goals.NoFlyRandomStrollGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowParentGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBWaterAvoidRandomFlyingGoal;
import com.modderg.tameablebeasts.server.entity.goals.TakeCareOfEggsGoal;
import com.modderg.tameablebeasts.server.entity.goals.TameablePanicGoal;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.MoveFunction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.ClientUtils;

public class QuetzalcoatlusEntity extends FlyingRideableTBAnimal implements CustomJumpMeter {
  public boolean playBite = false;

  public QuetzalcoatlusEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
    super(p_21803_, p_21804_);
    this.hasWarmthVariants();
    this.consumeStaminaModule = 14;
    this.recoverStaminaModule = 8;
    this.downMovementAngle = 8.0F;
    this.inventory = new TBItemStackHandler(this, 18);
  }

  public static Builder setCustomAttributes() {
    return Mob.createMobAttributes()
        .add(Attributes.MOVEMENT_SPEED, 0.25)
        .add(Attributes.FLYING_SPEED, 0.2)
        .add(Attributes.ATTACK_DAMAGE, 10.0)
        .add(Attributes.FOLLOW_RANGE, 48.0)
        .add(Attributes.JUMP_STRENGTH);
  }

  @Override
  public void updateAttributes() {
    double maxHealth = 40.0;
    if (this.isTame()) {
      maxHealth += TBMobConfigs.QUETZAL.extraTameHP();
    }

    this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
  }

  public static boolean checkQuetzalSpawnRules(
      EntityType<QuetzalcoatlusEntity> p_218242_,
      LevelAccessor p_218243_,
      MobSpawnType p_218244_,
      BlockPos pos,
      RandomSource p_218246_) {
    try {
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, pos, p_218246_)
          && TBMobConfigs.QUETZAL.canSpawnConfig()
          && pos.getY() > (Integer) ModCommonConfigs.QUETZAL_SPAWN_HEIGHT.get();
    } catch (Exception e) {
      // Config not ready during early chunk generation, use default spawn height
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, pos, p_218246_)
          && TBMobConfigs.QUETZAL.canSpawnConfig()
          && pos.getY() > 150; // Default minimum spawn height
    }
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.addGoals(
        new Goal[] {
          new SitWhenOrderedToGoal(this),
          new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.QUETZAL_POI),
          new TameablePanicGoal(this, 1.25),
          new NoFlyRandomStrollGoal(this, 1.0),
          new TemptGoal(this, 1.0, Ingredient.of(TBTagRegistry.Items.QUETZAL_FOOD), false),
          new TBFollowParentGoal(this, 1.0),
          new BreedGoal(this, 1.0),
          new TBWaterAvoidRandomFlyingGoal(this, 1.0, 200),
          new LookAtPlayerGoal(this, Player.class, 6.0F),
          new FloatGoal(this),
          new RandomLookAroundGoal(this)
        });
    this.addTargetGoals(
        new Goal[] {
          new OwnerHurtByTargetGoal(this),
          new IncludesSitingRidingMeleeAttackGoal(this, 1.0, true),
          new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]),
          new OwnerHurtTargetGoal(this)
        });
  }

  @NotNull
  @Override
  public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
    ItemStack itemstack = player.getItemInHand(hand);
    if (this.isTameFood(itemstack) && !this.isTame()) {
      this.tameTBAnimal(player, itemstack, 33);
      return InteractionResult.SUCCESS;
    } else if (this.isTame()
        && this.hasStand()
        && !this.isOwnedBy(player)
        && !this.isInSittingPose()) {
      player.startRiding(this);
      return InteractionResult.sidedSuccess(this.level().isClientSide);
    } else {
      return super.mobInteract(player, hand);
    }
  }

  @Override
  public boolean hatBoostItem(Player player) {
    return player.getInventory().getArmor(3).is((Item) TBItemRegistry.FLYING_HELMET.get());
  }

  public boolean isFood(ItemStack p_27600_) {
    boolean isFood = p_27600_.is(TBTagRegistry.Items.QUETZAL_FOOD);
    if (isFood) {
      this.playBite = true;
    }

    return isFood;
  }

  @Override
  public boolean isTameFood(ItemStack itemStack) {
    boolean isFood =
        this.getHealth() < 10.0F && itemStack.is(TBTagRegistry.Items.QUETZAL_TAME_FOOD);
    if (isFood) {
      this.playBite = true;
    }

    return isFood;
  }

  @Override
  public EggBlockItem getEgg() {
    return (EggBlockItem) TBItemRegistry.QUETZAL_EGG_ITEM.get();
  }

  public void setBaby(boolean p_146756_) {
    this.setAge(p_146756_ ? -48000 : 0);
  }

  protected void positionRider(@NotNull Entity rider, @NotNull MoveFunction p_19958_) {
    if (((Entity) this.getPassengers().get(0)).equals(rider)) {
      super.positionRider(rider, p_19958_);
    } else if (((Entity) this.getPassengers().get(1)).equals(rider)) {
      this.positionWithOffSets(rider, 0.9F, -0.7F, 1.1F, 0.9F);
    } else if (((Entity) this.getPassengers().get(2)).equals(rider)) {
      this.positionWithOffSets(rider, 0.9F, 0.7F, 1.1F, 0.9F);
    } else {
      this.positionWithOffSets(rider, 0.6F, 0.0F, 1.0F, 0.9F);
    }
  }

  public void positionWithOffSets(
      Entity rider, float xOffset, float zOffset, float yMovingOffSet, float yStillOffSet) {
    double cos = Math.cos((double) this.getYRot() * (Math.PI / 180.0));
    double sin = Math.sin((double) this.getYRot() * (Math.PI / 180.0));
    double offsetX = sin * (double) xOffset;
    double offsetZ = cos * (double) (-xOffset);
    double offsetX2 = cos * (double) zOffset;
    double offsetZ2 = sin * (double) zOffset;
    rider.setPos(
        this.getX() + offsetX + offsetX2,
        this.getY()
            + rider.getMyRidingOffset()
            + (double) (this.isServerFlying() ? yMovingOffSet : yStillOffSet),
        this.getZ() + offsetZ + offsetZ2);
  }

  protected boolean canAddPassenger(@NotNull Entity entity) {
    return this.getPassengers().size() < 5 && this.hasStand() && !this.getPassengers().isEmpty()
        || this.isOwnedBy((LivingEntity) entity) && super.canAddPassenger(entity);
  }

  @Override
  public float getRidingSpeedMultiplier() {
    if (this.isInWater()) {
      return 0.4F;
    } else {
      if (this.getControllingPassenger() instanceof Player p && this.hatBoostItem(p)) {
        return 1.0F;
      }

      return 0.6F;
    }
  }

  @Override
  protected TBMenu createMenu(int containerId, Inventory playerInventory) {
    return new TBMenuQuetzal(containerId, playerInventory, this);
  }

  @Override
  public boolean hasSaddle() {
    return !this.isBaby() && this.inventory.getStackInSlot(0).is(Items.SADDLE);
  }

  public boolean hasChest() {
    return !this.isBaby() && this.inventory.getStackInSlot(2).is(Items.CHEST);
  }

  public boolean hasStand() {
    return !this.isBaby()
        && this.inventory.getStackInSlot(1).is((Item) TBItemRegistry.QUETZAL_STAND.get());
  }

  @Override
  public ResourceLocation getStaminaSpriteLocation() {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/gui/quetzal_stamina.png");
  }

  @Override
  public ResourceLocation getStaminaBackgroundLocation() {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/gui/quetzal_stamina_back.png");
  }

  @Override
  public Vec2 getStaminaSpriteDimensions() {
    return new Vec2(53.0F, 40.0F);
  }

  @Override
  public float getStaminaHeight() {
    return (float) this.flyingStamina / 50.0F;
  }

  public SoundEvent getAmbientSound() {
    this.playBite = true;
    return (SoundEvent) TBSoundRegistry.QUETZAL_AMBIENT.get();
  }

  public SoundEvent getDeathSound() {
    this.playBite = true;
    return (SoundEvent) TBSoundRegistry.QUETZAL_DEATH.get();
  }

  protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
    this.playBite = true;
    return (SoundEvent) TBSoundRegistry.QUETZAL_HURT.get();
  }

  protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
    this.playSound((SoundEvent) TBSoundRegistry.QUETZAL_STEPS.get(), 0.15F, 1.0F);
  }

  @Override
  public SoundEvent getTameSound() {
    this.playBite = true;
    return (SoundEvent) TBSoundRegistry.QUETZAL_INTERACT.get();
  }

  @Override
  public SoundEvent getInteractSound() {
    this.playBite = true;
    return (SoundEvent) TBSoundRegistry.QUETZAL_INTERACT.get();
  }

  @Override
  public void registerControllers(ControllerRegistrar control) {
    control.add(
        new AnimationController[] {
          this.addAnimationTriggers(TBAnimControllers.flyGliderController(this))
              .setSoundKeyframeHandler(
                  state -> {
                    Player player = ClientUtils.getClientPlayer();
                    if (player != null) {
                      player.playSound((SoundEvent) TBSoundRegistry.QUETZAL_FLY.get(), 0.5F, 0.5F);
                    }
                  })
        });
    control.add(new AnimationController[] {this.biteController(this)});
  }

  public <T extends FlyingRideableTBAnimal & GeoEntity> AnimationController<T> biteController(
      T entity) {
    return new AnimationController(
        entity,
        "mouthController",
        10,
        event -> {
          AnimationController<T> controller = event.getController();
          if (this.playBite) {
            controller.setAnimation(RawAnimation.begin().then("bite", LoopType.PLAY_ONCE));
            this.playBite = false;
            controller.forceAnimationReset();
          }

          return PlayState.CONTINUE;
        });
  }
}
