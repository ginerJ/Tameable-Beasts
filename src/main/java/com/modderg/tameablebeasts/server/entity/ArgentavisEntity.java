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
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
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
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.util.ClientUtils;

public class ArgentavisEntity extends FlyingRideableTBAnimal implements CustomJumpMeter {
  public ArgentavisEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
    super(p_21803_, p_21804_);
    this.hasWarmthVariants();
    this.attackAnims.add("attack");
    this.consumeStaminaModule = 2;
    this.recoverStaminaModule = 10;
    this.downMovementAngle = 5.0F;
    this.inventory = new TBItemStackHandler(this, 1);
  }

  public static Builder setCustomAttributes() {
    return Mob.createMobAttributes()
        .add(Attributes.MAX_HEALTH, 30.0)
        .add(Attributes.MOVEMENT_SPEED, 0.25)
        .add(Attributes.FLYING_SPEED, 0.25)
        .add(Attributes.ATTACK_DAMAGE, 10.0)
        .add(Attributes.FOLLOW_RANGE, 48.0)
        .add(Attributes.JUMP_STRENGTH);
  }

  @Override
  public void updateAttributes() {
    double maxHealth = 35.0;
    if (this.isTame()) {
      maxHealth += TBMobConfigs.ARGENTAVIS.extraTameHP();
    }

    this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
  }

  @NotNull
  @Override
  public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
    ItemStack itemstack = player.getItemInHand(hand);
    if (!this.isTame() && this.isTameFood(itemstack)) {
      this.tameTBAnimal(player, itemstack, 33);
      return InteractionResult.SUCCESS;
    } else {
      return super.mobInteract(player, hand);
    }
  }

  @Override
  public Item[] getBrushDrops() {
    return new Item[] {Items.FEATHER};
  }

  public static boolean checkArgentavisSpawnRules(
      EntityType<ArgentavisEntity> p_218242_,
      LevelAccessor p_218243_,
      MobSpawnType p_218244_,
      BlockPos blockpos,
      RandomSource p_218246_) {
    try {
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, blockpos, p_218246_)
          && TBMobConfigs.ARGENTAVIS.canSpawnConfig()
          && blockpos.getY() >= (Integer) ModCommonConfigs.ARGENTAVIS_SPAWN_HEIGHT.get();
    } catch (Exception e) {
      // Config not ready during early chunk generation, use default spawn height
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, blockpos, p_218246_)
          && TBMobConfigs.ARGENTAVIS.canSpawnConfig()
          && blockpos.getY() >= 150; // Default minimum spawn height
    }
  }

  @Override
  protected void registerGoals() {
    super.registerGoals();
    this.addGoals(
        new Goal[] {
          new SitWhenOrderedToGoal(this),
          new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.ARGENTAVIS_POI),
          new TameablePanicGoal(this, 1.25),
          new NoFlyRandomStrollGoal(this, 1.0),
          new TemptGoal(this, 1.0, Ingredient.of(TBTagRegistry.Items.ARGENTAVIS_FOOD), false),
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
          new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]),
          new OwnerHurtTargetGoal(this),
          new OwnerHurtByTargetGoal(this)
        });
  }

  public boolean isFood(ItemStack itemStack) {
    return itemStack.is(TBTagRegistry.Items.ARGENTAVIS_FOOD);
  }

  @Override
  public boolean isTameFood(ItemStack itemStack) {
    return this.getHealth() < 10.0F && itemStack.is(TBTagRegistry.Items.ARGENTAVIS_TAME_FOOD);
  }

  @Override
  public float getRidingSpeedMultiplier() {
    if (this.isInWater()) {
      return 0.6F;
    } else {
      return this.getDeltaMovement().y < 0.0 ? 1.5F : 1.0F;
    }
  }

  public void setBaby(boolean p_146756_) {
    this.setAge(p_146756_ ? -48000 : 0);
  }

  @Override
  public EggBlockItem getEgg() {
    return (EggBlockItem) TBItemRegistry.ARGENTAVIS_EGG_ITEM.get();
  }

  @Override
  public ResourceLocation getStaminaSpriteLocation() {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/gui/argentavis_stamina.png");
  }

  @Override
  public ResourceLocation getStaminaBackgroundLocation() {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/gui/argentavis_stamina_back.png");
  }

  @Override
  public Vec2 getStaminaSpriteDimensions() {
    return new Vec2(47.0F, 30.0F);
  }

  @Override
  public float getStaminaHeight() {
    return (float) this.flyingStamina / 50.0F;
  }

  @Override
  protected TBMenu createMenu(int containerId, Inventory playerInventory) {
    return new TBMenuJustSaddle(containerId, playerInventory, this);
  }

  @Override
  public boolean hasSaddle() {
    return !this.isBaby() && this.inventory.getStackInSlot(0).is(Items.SADDLE);
  }

  public SoundEvent getAmbientSound() {
    return (SoundEvent) TBSoundRegistry.ARGENTAVIS_AMBIENT.get();
  }

  public SoundEvent getDeathSound() {
    return (SoundEvent) TBSoundRegistry.ARGENTAVIS_DEATH.get();
  }

  protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
    return (SoundEvent) TBSoundRegistry.ARGENTAVIS_HURT.get();
  }

  protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
    this.playSound((SoundEvent) TBSoundRegistry.QUETZAL_STEPS.get(), 0.15F, 1.0F);
  }

  @Override
  public SoundEvent getTameSound() {
    return (SoundEvent) TBSoundRegistry.ARGENTAVIS_INTERACT.get();
  }

  @Override
  public SoundEvent getInteractSound() {
    return (SoundEvent) TBSoundRegistry.ARGENTAVIS_INTERACT.get();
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
                      player.playSound(
                          (SoundEvent) TBSoundRegistry.QUETZAL_FLY.get(), 0.75F, 0.75F);
                    }
                  })
        });
  }
}
