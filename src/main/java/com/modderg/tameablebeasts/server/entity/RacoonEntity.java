package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.IncludesSitingRidingMeleeAttackGoal;
import com.modderg.tameablebeasts.server.entity.goals.RacoonStealFoodGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowOwnerGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowParentGoal;
import com.modderg.tameablebeasts.server.entity.goals.TameablePanicGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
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
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;

public class RacoonEntity extends TBAnimal implements GeoEntity {
   private static final EntityDataAccessor<Boolean> IS_BELLY_FULL = SynchedEntityData.defineId(RacoonEntity.class, EntityDataSerializers.BOOLEAN);
   private int dropFurTime = this.getRandom().nextInt(300, 1000);

   public void setBellyFull(boolean i) {
      this.getEntityData().set(IS_BELLY_FULL, i);
   }

   public boolean isBellyFull() {
      return (Boolean)this.getEntityData().get(IS_BELLY_FULL);
   }

   public RacoonEntity(EntityType<? extends TBAnimal> p_27557_, Level p_27558_) {
      super(p_27557_, p_27558_);
      this.hasWarmthVariants();
   }

   public static Builder setCustomAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 6.0);
   }

   @Override
   public void updateAttributes() {
      double maxHealth = 10.0;
      double movSpeed = 0.3;
      if (this.isTame()) {
         maxHealth += TBMobConfigs.RACOON.extraTameHP();
      }

      if (this.isBellyFull()) {
         movSpeed = 0.2;
      }

      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(movSpeed);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
   }

   public static boolean checkRacoonSpawnRules(
      EntityType<RacoonEntity> p_218242_, LevelAccessor p_218243_, MobSpawnType p_218244_, BlockPos p_218245_, RandomSource p_218246_
   ) {
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, p_218245_, p_218246_) && TBMobConfigs.RACOON.canSpawnConfig();
   }

   protected void registerGoals() {
      super.registerGoals();
      this.addGoals(
         new Goal[]{
            new TBFollowOwnerGoal(this, 1.0, 10.0F, 6.0F),
            new FloatGoal(this),
            new RacoonStealFoodGoal(this, 1.3),
            new AvoidEntityGoal<Player>(this, Player.class, 16.0F, 1.6, 1.4) {
               @Override
               public boolean canUse() {
                  return RacoonEntity.this.isBellyFull() && !RacoonEntity.this.isTame() && super.canUse();
               }

               @Override
               public boolean canContinueToUse() {
                  return RacoonEntity.this.isBellyFull() && !RacoonEntity.this.isTame() && super.canContinueToUse();
               }
            },
            new LeapAtTargetGoal(this, 0.4F),
            new TemptGoal(this, 1.1, Ingredient.of(TBTagRegistry.Items.RACOON_FOOD), false),
            new SitWhenOrderedToGoal(this),
            new BreedGoal(this, 1.0),
            new TBFollowParentGoal(this, 1.0),
            new TameablePanicGoal(this, 1.2),
            new LookAtPlayerGoal(this, Player.class, 6.0F),
            new WaterAvoidingRandomStrollGoal(this, 1.0),
            new RandomLookAroundGoal(this)
         }
      );
      this.addTargetGoals(new Goal[]{new OwnerHurtByTargetGoal(this), new OwnerHurtTargetGoal(this), new IncludesSitingRidingMeleeAttackGoal(this, 1.0, true)});
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(IS_BELLY_FULL, false);
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("IS_BELLY_FULL")) {
         this.setBellyFull(compound.getBoolean("IS_BELLY_FULL"));
      }
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("IS_BELLY_FULL", this.isBellyFull());
   }

   @NotNull
   @Override
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (this.isTameFood(itemstack) && !this.isTame()) {
         this.tameTBAnimal(player, itemstack, 15);
         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(player, hand);
      }
   }

   @Override
   public Item[] getBrushDrops() {
      return new Item[]{(Item)TBItemRegistry.FUR.get()};
   }

   public boolean isFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.RACOON_FOOD);
   }

   @Override
   public boolean isTameFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.RACOON_TAME_FOOD);
   }

   public void tick() {
      if (this.isBellyFull() && this.dropFurTime-- <= 0) {
         this.dropFurTime = this.getRandom().nextInt(300, 1500);
         this.spawnAtLocation((ItemLike)TBItemRegistry.FUR.get());
         this.setBellyFull(false);
      }

      super.tick();
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)TBSoundRegistry.RACOON_AMBIENT.get();
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)TBSoundRegistry.RACOON_DEATH.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource p_21239_) {
      return (SoundEvent)TBSoundRegistry.RACOON_HURT.get();
   }

   protected void playStepSound(BlockPos p_20135_, BlockState p_20136_) {
      this.playSound((SoundEvent)TBSoundRegistry.RACOON_STEPS.get(), 0.15F, 1.0F);
   }

   @Override
   public SoundEvent getTameSound() {
      return (SoundEvent)TBSoundRegistry.RACOON_INTERACT.get();
   }

   @Override
   public SoundEvent getInteractSound() {
      return (SoundEvent)TBSoundRegistry.RACOON_HAPPY.get();
   }

   @Override
   public void registerControllers(ControllerRegistrar control) {
      control.add(new AnimationController[]{this.addAnimationTriggers(TBAnimControllers.groundController(this))});
   }
}
