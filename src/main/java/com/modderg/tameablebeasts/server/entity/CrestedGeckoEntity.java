package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuJustSaddle;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.RideableTBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowOwnerGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowParentGoal;
import com.modderg.tameablebeasts.server.entity.goals.TameablePanicGoal;
import com.modderg.tameablebeasts.server.entity.navigation.TBWallClimberNavigation;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.Entity.MoveFunction;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;

public class CrestedGeckoEntity extends RideableTBAnimal {
   public CrestedGeckoEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
      this.hasWarmthVariants();
      this.inventory = new TBItemStackHandler(this, 1);
   }

   public static Builder setCustomAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3);
   }

   @Override
   public void updateAttributes() {
      double maxHealth = 25.0;
      if (this.isTame()) {
         maxHealth += TBMobConfigs.CRESTED_GECKO.extraTameHP();
      }

      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.addGoals(
         new Goal[]{
            new SitWhenOrderedToGoal(this),
            new TBFollowOwnerGoal(this, 1.0, 10.0F, 6.0F),
            new FloatGoal(this),
            new TemptGoal(this, 1.1, Ingredient.of(TBTagRegistry.Items.CRESTED_GECKO_FOOD), false),
            new TameablePanicGoal(this, 1.5),
            new BreedGoal(this, 1.0),
            new WaterAvoidingRandomStrollGoal(this, 1.0),
            new TBFollowParentGoal(this, 1.0),
            new LookAtPlayerGoal(this, Player.class, 6.0F),
            new RandomLookAroundGoal(this)
         }
      );
   }

   @Override
   public float getRidingSpeedMultiplier() {
      return 0.7F;
   }

   @NotNull
   @Override
   public PathNavigation createNavigation(@NotNull Level level) {
      return new TBWallClimberNavigation(this, level);
   }

   public static boolean checkCrestedGeckoSpawnRules(
      EntityType<CrestedGeckoEntity> p_218242_, LevelAccessor p_218243_, MobSpawnType p_218244_, BlockPos p_218245_, RandomSource p_218246_
   ) {
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, p_218245_, p_218246_) && TBMobConfigs.CRESTED_GECKO.canSpawnConfig();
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

   public boolean isFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.CRESTED_GECKO_FOOD);
   }

   @Override
   public boolean isTameFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.CRESTED_GECKO_TAME_FOOD);
   }

   @Override
   public EggBlockItem getEgg() {
      return (EggBlockItem)TBItemRegistry.CRESTED_GECKO_EGG_ITEM.get();
   }

   public boolean causeFallDamage(float p_147187_, float p_147188_, @NotNull DamageSource p_147189_) {
      return !this.isTame() ? super.causeFallDamage(p_147187_, p_147188_, p_147189_) : false;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         this.setClimbing(this.horizontalCollision);
      }
   }

   public boolean onClimbable() {
      return !this.isOrderedToSit() && ((Byte)this.entityData.get(DATA_FLAGS_ID) & 128) != 0 || this.isControlledByLocalInstance() && this.horizontalCollision;
   }

   public void setClimbing(boolean climbing) {
      byte b0 = (Byte)this.entityData.get(DATA_FLAGS_ID);
      if (climbing) {
         b0 = (byte)(b0 | -128);
      } else {
         b0 = (byte)(b0 & 127);
      }

      this.entityData.set(DATA_FLAGS_ID, b0);
   }

   @NotNull
   public EntityDimensions getDimensions(@NotNull Pose p_19975_) {
      return this.onClimbable() ? new EntityDimensions(0.9F, 1.6F, true) : this.getType().getDimensions();
   }

   protected void positionRider(@NotNull Entity rider, @NotNull MoveFunction moveFunction) {
      if (this.hasPassenger(rider)) {
         if (this.onClimbable()) {
            this.positionWithOffSets(rider, moveFunction, -0.5F, 0.0F, 0.0F);
         } else {
            this.positionWithOffSets(rider, moveFunction, 0.5F, 0.0F, 0.0F);
         }
      }
   }

   public void positionWithOffSets(Entity rider, MoveFunction moveF, float xOffset, float zOffset, float yOffset) {
      double offsetX = Math.sin((double)this.getYRot() * (Math.PI / 180.0)) * (double)xOffset;
      double offsetZ = Math.cos((double)this.getYRot() * (Math.PI / 180.0)) * (double)(-xOffset);
      double offsetX2 = Math.cos((double)this.getYRot() * (Math.PI / 180.0)) * (double)zOffset;
      double offsetZ2 = Math.sin((double)this.getYRot() * (Math.PI / 180.0)) * (double)zOffset;
      double d0 = this.getY() + this.getPassengersRidingOffset() + rider.getMyRidingOffset();
      moveF.accept(rider, this.getX() + offsetX + offsetX2, d0 + (double)yOffset, this.getZ() + offsetZ + offsetZ2);
   }

   @NotNull
   public Vec3 handleRelativeFrictionAndCalculateMovement(@NotNull Vec3 p_21075_, float p_21076_) {
      this.moveRelative(this.getFrictionInfluencedSpeed(p_21076_), p_21075_);
      this.setDeltaMovement(this.handleOnClimbable(this.getDeltaMovement()));
      this.move(MoverType.SELF, this.getDeltaMovement());
      Vec3 vec3 = this.getDeltaMovement();
      if ((this.horizontalCollision || this.jumping)
         && (this.onClimbable() || this.getFeetBlockState().is(Blocks.POWDER_SNOW) && PowderSnowBlock.canEntityWalkOnPowderSnow(this))) {
         vec3 = new Vec3(vec3.x, 0.2, vec3.z);
      }

      return vec3;
   }

   protected float getFrictionInfluencedSpeed(float p_21331_) {
      return this.onGround() ? this.getSpeed() * (0.21600002F / (p_21331_ * p_21331_ * p_21331_)) : this.getFlyingSpeed();
   }

   protected Vec3 handleOnClimbable(Vec3 p_21298_) {
      if (this.onClimbable()) {
         this.resetFallDistance();
         float f = 0.45F;
         double d0 = Mth.clamp(p_21298_.x, (double)(-f), (double)f);
         double d1 = Mth.clamp(p_21298_.z, (double)(-f), (double)f);
         double d2 = Math.max(p_21298_.y, (double)(-f));
         if (d2 < 0.0 && !this.getFeetBlockState().isScaffolding(this) && this.isSuppressingSlidingDownLadder()) {
            d2 = 0.0;
         }

         p_21298_ = new Vec3(d0, d2, d1);
      }

      return p_21298_;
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
      return (SoundEvent)TBSoundRegistry.CRESTED_GECKO_AMBIENT.get();
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)TBSoundRegistry.CRESTED_GECKO_DEATH.get();
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
      return (SoundEvent)TBSoundRegistry.CRESTED_GECKO_HURT.get();
   }

   protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
      this.playSound((SoundEvent)TBSoundRegistry.CHIKOTE_STEPS.get(), 0.15F, 1.0F);
   }

   @Override
   public SoundEvent getTameSound() {
      return (SoundEvent)TBSoundRegistry.CRESTED_GECKO_INTERACT.get();
   }

   @Override
   public SoundEvent getInteractSound() {
      return (SoundEvent)TBSoundRegistry.CRESTED_GECKO_INTERACT.get();
   }

   @Override
   public void registerControllers(ControllerRegistrar control) {
      control.add(new AnimationController[]{this.addAnimationTriggers(TBAnimControllers.groundController(this))});
   }
}
