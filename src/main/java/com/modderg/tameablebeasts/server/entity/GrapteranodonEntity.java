package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.CustomJumpMeter;
import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuJustSaddle;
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
import java.util.List;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.ClientUtils;

public class GrapteranodonEntity extends FlyingRideableTBAnimal implements CustomJumpMeter {
  public boolean playGrip = false;
  public boolean eatEmote = false;

  public GrapteranodonEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
    super(p_21803_, p_21804_);
    this.hasWarmthVariants();
    this.attackAnims.add("attack");
    this.consumeStaminaModule = 4;
    this.recoverStaminaModule = 9;
    this.downMovementAngle = 10.0F;
    this.inventory = new TBItemStackHandler(this, 1);
  }

  public static Builder setCustomAttributes() {
    return Mob.createMobAttributes()
        .add(Attributes.MOVEMENT_SPEED, 0.3)
        .add(Attributes.FLYING_SPEED, 0.225)
        .add(Attributes.ATTACK_DAMAGE, 6.0)
        .add(Attributes.FOLLOW_RANGE, 48.0)
        .add(Attributes.JUMP_STRENGTH);
  }

  @Override
  public void updateAttributes() {
    double maxHealth = 25.0;
    if (this.isTame()) {
      maxHealth += TBMobConfigs.GRAPTERA.extraTameHP();
    }

    this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
  }

  public static boolean checkGrapteraSpawnRules(
      EntityType<GrapteranodonEntity> p_218242_,
      LevelAccessor p_218243_,
      MobSpawnType p_218244_,
      BlockPos pos,
      RandomSource p_218246_) {
    try {
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, pos, p_218246_)
          && TBMobConfigs.GRAPTERA.canSpawnConfig()
          && pos.getY() > (Integer) ModCommonConfigs.GRAPTERA_SPAWN_HEIGHT.get();
    } catch (Exception e) {
      // Config not ready during early chunk generation, use default spawn height
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, pos, p_218246_)
          && TBMobConfigs.GRAPTERA.canSpawnConfig()
          && pos.getY() > 150; // Default minimum spawn height
    }
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.addGoals(
        new Goal[] {
          new SitWhenOrderedToGoal(this),
          new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.GRAPTERANODON_POI),
          new TameablePanicGoal(this, 1.25),
          new NoFlyRandomStrollGoal(this, 1.0),
          new TemptGoal(this, 1.0, Ingredient.of(TBTagRegistry.Items.GRAPTERA_FOOD), false),
          new TBFollowParentGoal(this, 1.0),
          new BreedGoal(this, 1.0),
          new TBWaterAvoidRandomFlyingGoal(this, 1.0, 100),
          new LookAtPlayerGoal(this, Player.class, 6.0F),
          new FloatGoal(this),
          new RandomLookAroundGoal(this)
        });
    this.addTargetGoals(
        new Goal[] {
          new IncludesSitingRidingMeleeAttackGoal(this, 1.0, true),
          new HurtByTargetGoal(this, new Class[0]),
          new OwnerHurtTargetGoal(this),
          new OwnerHurtByTargetGoal(this)
        });
  }

  @NotNull
  @Override
  public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
    ItemStack itemstack = player.getItemInHand(hand);
    if (this.isTameFood(itemstack) && !this.isTame()) {
      this.tameTBAnimal(player, itemstack, 33);
      return InteractionResult.SUCCESS;
    } else {
      return super.mobInteract(player, hand);
    }
  }

  @Override
  public boolean hatBoostItem(Player player) {
    return player.getInventory().getArmor(3).is((Item) TBItemRegistry.FLYING_HELMET.get());
  }

  public boolean isFood(ItemStack p_27600_) {
    boolean isFood = p_27600_.is(TBTagRegistry.Items.GRAPTERA_FOOD);
    if (isFood) {
      this.eatEmote = true;
    }

    return isFood;
  }

  @Override
  public boolean isTameFood(ItemStack itemStack) {
    boolean isFood =
        this.getHealth() < 5.0F && itemStack.is(TBTagRegistry.Items.GRAPTERA_TAME_FOOD);
    if (isFood) {
      this.eatEmote = true;
    }

    return isFood;
  }

  @Override
  public EggBlockItem getEgg() {
    return (EggBlockItem) TBItemRegistry.GRAPTERANODON_EGG_ITEM.get();
  }

  @Override
  public float getRidingSpeedMultiplier() {
    if (this.isInWater()) {
      return 0.5F;
    } else {
      if (this.getControllingPassenger() instanceof Player p && this.hatBoostItem(p)) {
        return 1.2F;
      }

      return 0.8F;
    }
  }

  public double getPassengersRidingOffset() {
    return super.getPassengersRidingOffset() - 0.2;
  }

  public void tryGrabbing() {
    if (this.isServerFlying()) {
      if (this.getPassengers().size() >= 2) {
        ((Entity) this.getPassengers().get(1)).stopRiding();
      } else {
        this.playGrip = true;
        AABB boundingBox = this.getBoundingBox().inflate(2.0);
        List<Entity> nearbyEntities =
            this.level().getEntities(this, boundingBox, entity -> entity != this);
        nearbyEntities.stream().findFirst().ifPresent(pickedUp -> pickedUp.startRiding(this));
      }
    }
  }

  protected void positionRider(@NotNull Entity entity, @NotNull MoveFunction moveFunction) {
    if (this.getPassengers().size() >= 2 && ((Entity) this.getPassengers().get(1)).equals(entity)) {
      double d0 = this.getY() + this.getPassengersRidingOffset() + entity.getMyRidingOffset() - 0.4;
      moveFunction.accept(entity, this.getX(), d0 - (double) entity.getBbHeight(), this.getZ());
    } else {
      super.positionRider(entity, moveFunction);
    }
  }

  protected boolean canAddPassenger(@NotNull Entity p_20354_) {
    return this.getPassengers().size() <= 1;
  }

  public boolean onGround() {
    boolean onGround = super.onGround();
    if (onGround && this.getPassengers().size() >= 2) {
      ((Entity) this.getPassengers().get(1)).stopRiding();
    }

    return onGround;
  }

  public boolean shouldRiderSit() {
    return super.shouldRiderSit();
  }

  @Override
  public String getRidingMessage() {
    return super.getRidingMessage() + ", Left Click to Grab";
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
  public ResourceLocation getStaminaSpriteLocation() {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/gui/graptera_stamina.png");
  }

  @Override
  public ResourceLocation getStaminaBackgroundLocation() {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/gui/graptera_stamina_back.png");
  }

  @Override
  public Vec2 getStaminaSpriteDimensions() {
    return new Vec2(43.0F, 29.0F);
  }

  @Override
  public float getStaminaHeight() {
    return (float) this.flyingStamina / 50.0F;
  }

  public SoundEvent getAmbientSound() {
    if (this.isServerFlying()) {
      return (SoundEvent) TBSoundRegistry.GRAPTERA_FLY.get();
    } else {
      this.eatEmote = true;
      return (SoundEvent) TBSoundRegistry.QUETZAL_AMBIENT.get();
    }
  }

  public SoundEvent getDeathSound() {
    this.eatEmote = true;
    return (SoundEvent) TBSoundRegistry.GRAPTERA_DEATH.get();
  }

  protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
    this.eatEmote = true;
    return (SoundEvent) TBSoundRegistry.GRAPTERA_HURT.get();
  }

  protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
    this.playSound((SoundEvent) TBSoundRegistry.CHIKOTE_STEPS.get(), 0.15F, 1.0F);
  }

  @Override
  public SoundEvent getTameSound() {
    this.eatEmote = true;
    return (SoundEvent) TBSoundRegistry.GRAPTERA_INTERACT.get();
  }

  @Override
  public SoundEvent getInteractSound() {
    this.eatEmote = true;
    return (SoundEvent) TBSoundRegistry.GRAPTERA_INTERACT.get();
  }

  @Override
  public void registerControllers(ControllerRegistrar controllers) {
    controllers.add(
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
    controllers.add(new AnimationController[] {this.legsMouthController(this)});
  }

  public <T extends FlyingRideableTBAnimal & GeoEntity> AnimationController<T> legsMouthController(
      T entity) {
    return new AnimationController(
        entity,
        "legs&mouthController",
        5,
        event -> {
          AnimationController<T> controller = event.getController();
          if (this.playGrip) {
            controller.setAnimation(RawAnimation.begin().then("leg_grab", LoopType.PLAY_ONCE));
            this.playGrip = false;
            controller.forceAnimationReset();
          }

          if (this.eatEmote) {
            controller.setAnimation(RawAnimation.begin().then("bite", LoopType.PLAY_ONCE));
            this.eatEmote = false;
            controller.forceAnimationReset();
          }

          return PlayState.CONTINUE;
        });
  }
}
