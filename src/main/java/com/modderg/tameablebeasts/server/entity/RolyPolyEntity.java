package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuJustSaddle;
import com.modderg.tameablebeasts.registry.TBBlockRegistry;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.RideableTBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.RunFromNowAndThenGoal;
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
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;

public class RolyPolyEntity extends RideableTBAnimal {
   public RolyPolyEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
      this.hasWarmthVariants();
      this.inventory = new TBItemStackHandler(this, 1);
   }

   public static Builder setCustomAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.225).add(Attributes.MAX_HEALTH, 20.0);
   }

   @Override
   public void updateAttributes() {
      double movSpeed = 0.25;
      if (this.isRunning()) {
         movSpeed = 0.3;
      }

      double maxHealth = 20.0;
      if (this.isTame()) {
         maxHealth += TBMobConfigs.ROLY_POLY.extraTameHP();
      }

      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(movSpeed);
   }

   @NotNull
   public MobType getMobType() {
      return MobType.ARTHROPOD;
   }

   @Override
   public boolean hatBoostItem(Player player) {
      return player.getInventory().getArmor(3).is((Item)TBItemRegistry.BIKER_HELMET.get());
   }

   public static boolean checkRolyPolySpawnRules(
      EntityType<RolyPolyEntity> p_218242_, LevelAccessor p_218243_, MobSpawnType p_218244_, BlockPos p_218245_, RandomSource p_218246_
   ) {
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, p_218245_, p_218246_) && TBMobConfigs.ROLY_POLY.canSpawnConfig();
   }

   protected void registerGoals() {
      super.registerGoals();
      this.addGoals(
         new Goal[]{
            new TameablePanicGoal(this, 1.2),
            new TBFollowOwnerGoal(this, 1.0, 10.0F, 6.0F),
            new FloatGoal(this),
            new SitWhenOrderedToGoal(this),
            new TemptGoal(this, 1.0, Ingredient.of(TBTagRegistry.Items.ROLY_POLY_FOOD), false),
            new RunFromNowAndThenGoal(this),
            new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.ROLY_POLY_POI),
            new WaterAvoidingRandomStrollGoal(this, 1.0),
            new BreedGoal(this, 1.0),
            new TBFollowParentGoal(this, 1.0),
            new LookAtPlayerGoal(this, Player.class, 6.0F)
         }
      );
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
      return new Item[]{(Item)TBItemRegistry.ROLY_POLY_PLAQUE.get()};
   }

   public boolean isFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.ROLY_POLY_FOOD);
   }

   @Override
   public boolean isTameFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.ROLY_POLY_TAME_FOOD);
   }

   @Override
   public EggBlockItem getEgg() {
      return (EggBlockItem)TBItemRegistry.ROLY_POLY_EGG_ITEM.get();
   }

   @Override
   public float getRidingSpeedMultiplier() {
      return super.getRidingSpeedMultiplier() * (this.getBlockStateOn().is((Block)TBBlockRegistry.ASPHALTED_DIRT.get()) ? 1.75F : 1.0F);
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
      return (SoundEvent)TBSoundRegistry.ROLYPOLY_AMBIENT.get();
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)TBSoundRegistry.ROLYPOLY_DEATH.get();
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
      return (SoundEvent)TBSoundRegistry.ROLYPOLY_HURT.get();
   }

   protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
      if (this.isRunning()) {
         this.playSound((SoundEvent)TBSoundRegistry.ROLYPOLY_ROLL.get(), 0.15F, 1.0F);
      } else {
         this.playSound((SoundEvent)TBSoundRegistry.ROLYPOLY_STEPS.get(), 0.15F, 1.0F);
      }
   }

   @Override
   public SoundEvent getTameSound() {
      return (SoundEvent)TBSoundRegistry.ROLYPOLY_INTERACT.get();
   }

   @Override
   public SoundEvent getInteractSound() {
      return (SoundEvent)TBSoundRegistry.ROLYPOLY_INTERACT.get();
   }

   @Override
   public boolean isRunning() {
      return super.isRunning() || this.hasControllingPassenger();
   }

   @Override
   public void registerControllers(ControllerRegistrar control) {
      control.add(new AnimationController[]{this.addAnimationTriggers(TBAnimControllers.vehicleController(this))});
   }
}
