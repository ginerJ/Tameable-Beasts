package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuPenguin;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.RideableTBAnimal;
import com.modderg.tameablebeasts.server.entity.abstracts.TBSemiAquatic;
import com.modderg.tameablebeasts.server.entity.goals.IncludesSitingRidingMeleeAttackGoal;
import com.modderg.tameablebeasts.server.entity.goals.RunFromNowAndThenGoal;
import com.modderg.tameablebeasts.server.entity.goals.SemiAquaticRandomStrollGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowOwnerGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowParentGoal;
import com.modderg.tameablebeasts.server.entity.goals.TakeCareOfEggsGoal;
import com.modderg.tameablebeasts.server.entity.goals.TameablePanicGoal;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;

public class PenguinEntity extends RideableTBAnimal implements GeoEntity, TBSemiAquatic {
   TBFollowOwnerGoal followOwnerGoal;

   public PenguinEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
      this.hasWarmthVariants();
      this.attackAnims.add("attack");
      this.attackAnims.add("sword_attack");
      this.attackAnims.add("sword_attack2");
      this.setMaxUpStep(1.0F);
      this.inventory = new TBItemStackHandler(this, 4);
      if (!this.level().isClientSide()) {
         this.initPathAndMoveControls();
      }
   }

   @NotNull
   public MobType getMobType() {
      return MobType.WATER;
   }

   public static Builder setCustomAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 10.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.ATTACK_DAMAGE, 2.5)
         .add(Attributes.ARMOR, 2.0);
   }

   @Override
   public void updateAttributes() {
      double armor = 0.0;
      double movSpeed = 0.3;
      double maxHealth = 10.0;
      double attackDamage = 2.5;
      if (this.isInWater()) {
         movSpeed = 2.5;
      }

      if (this.isTame()) {
         maxHealth += TBMobConfigs.PENGUIN.extraTameHP();
         attackDamage = 5.0 + 5.0 * (double)this.hasSword();
         if (this.getHelmet()) {
            armor += 8.0;
         }

         if (this.hasSaddle()) {
            armor += 12.0;
         }
      }

      this.getAttribute(Attributes.ARMOR).setBaseValue(armor);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(movSpeed);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(attackDamage);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.followOwnerGoal = new TBFollowOwnerGoal(this, 1.0, 10.0F, 6.0F, false, true);
      this.addGoals(
         new Goal[]{
            new SitWhenOrderedToGoal(this),
            new TameablePanicGoal(this, 1.2),
            this.followOwnerGoal,
            new BreedGoal(this, 1.0),
            new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.PENGUIN_POI),
            new RunFromNowAndThenGoal(this),
            new TemptGoal(this, 1.1, Ingredient.of(TBTagRegistry.Items.PENGUIN_FOOD), false),
            new IncludesSitingRidingMeleeAttackGoal(this, 1.0, false),
            new TameablePanicGoal(this, 1.25),
            new SemiAquaticRandomStrollGoal(this, 1.0),
            new TBFollowParentGoal(this, 1.0),
            new LookAtPlayerGoal(this, Player.class, 6.0F),
            new RandomLookAroundGoal(this)
         }
      );
      this.addTargetGoals(
         new Goal[]{new OwnerHurtByTargetGoal(this), new OwnerHurtTargetGoal(this), new NonTameRandomTargetGoal(this, AbstractFish.class, false, null)}
      );
   }

   public int hasSword() {
      return (!this.isBaby() ? 1 : 0)
         * (
            Boolean.compare(this.inventory.getStackInSlot(2).is((Item)TBItemRegistry.ICEPOP.get()), false)
               + Boolean.compare(this.inventory.getStackInSlot(3).is((Item)TBItemRegistry.ICEPOP.get()), false)
         );
   }

   public boolean getHelmet() {
      return !this.isBaby() && this.inventory.getStackInSlot(0).is((Item)TBItemRegistry.ICE_HELMET.get());
   }

   @Override
   public boolean hasSaddle() {
      return !this.isBaby() && this.inventory.getStackInSlot(1).is((Item)TBItemRegistry.ICE_CHESTPLATE.get());
   }

   @Override
   public TBFollowOwnerGoal getFollowOwnerGoal() {
      return this.followOwnerGoal;
   }

   @Override
   public EggBlockItem getEgg() {
      return (EggBlockItem)TBItemRegistry.PENGUIN_EGG_ITEM.get();
   }

   public static boolean isPenguinSpawneableBlock(BlockState blockState) {
      return blockState.is(Blocks.BLUE_ICE)
         || blockState.is(Blocks.ICE)
         || blockState.is(Blocks.BLUE_ICE)
         || blockState.is(Blocks.PACKED_ICE)
         || blockState.is(Blocks.FROSTED_ICE);
   }

   public static boolean checkPenguinSpawnRules(
      EntityType<PenguinEntity> p_218242_, LevelAccessor p_218243_, MobSpawnType p_218244_, BlockPos p_218245_, RandomSource p_218246_
   ) {
      return isPenguinSpawneableBlock(p_218243_.getBlockState(p_218245_.below()))
         && isBrightEnoughToSpawn(p_218243_, p_218245_)
         && TBMobConfigs.PENGUIN.canSpawnConfig();
   }

   @Override
   protected TBMenu createMenu(int containerId, Inventory playerInventory) {
      return new TBMenuPenguin(containerId, playerInventory, this);
   }

   public boolean isNoGravity() {
      return this.isInWater();
   }

   @Override
   public void tick() {
      if (this.isInWater() && !this.getPassengers().isEmpty()) {
         this.ejectPassengers();
      }

      if (!this.level().isClientSide() && this.isInWater() != this.isAquatic()) {
         this.switchNavigation();
         this.updateAttributes();
      }

      super.tick();
   }

   public boolean canDrownInFluidType(FluidType type) {
      return type == ForgeMod.WATER_TYPE.get() ? false : super.canDrownInFluidType(type);
   }

   public boolean isPushedByFluid(FluidType type) {
      return type == ForgeMod.WATER_TYPE.get() ? false : super.isPushedByFluid(type);
   }

   protected boolean isAffectedByFluids() {
      return false;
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
      return new Item[]{Items.FEATHER};
   }

   public boolean isFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.PENGUIN_FOOD);
   }

   @Override
   public boolean isTameFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.PENGUIN_TAME_FOOD);
   }

   public boolean shouldRiderSit() {
      return false;
   }

   @Override
   public float getRidingSpeedMultiplier() {
      BlockState blockState = this.getBlockStateOn();
      return !blockState.is(Blocks.ICE) && !blockState.is(Blocks.BLUE_ICE) && !blockState.is(Blocks.PACKED_ICE) && !blockState.is(Blocks.FROSTED_ICE)
         ? 0.1F
         : 2.0F;
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)TBSoundRegistry.PENGUIN_AMBIENT.get();
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)TBSoundRegistry.PENGUIN_DEATH.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
      return (SoundEvent)TBSoundRegistry.PENGUIN_HURT.get();
   }

   protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState blockState) {
      if (this.isVehicle()
         && (blockState.is(Blocks.ICE) || blockState.is(Blocks.BLUE_ICE) || blockState.is(Blocks.PACKED_ICE) || blockState.is(Blocks.FROSTED_ICE))) {
         this.playSound(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 0.15F, 1.0F);
      }

      this.playSound((SoundEvent)TBSoundRegistry.PENGUIN_STEPS.get(), 0.15F, 1.0F);
   }

   @Override
   public SoundEvent getTameSound() {
      return (SoundEvent)TBSoundRegistry.PENGUIN_HAPPY.get();
   }

   @Override
   public SoundEvent getInteractSound() {
      return (SoundEvent)TBSoundRegistry.PENGUIN_INTERACT.get();
   }

   @Override
   public void playAttackAnim() {
      this.triggerAnim("movement", this.hasSword() < 1 ? "attack" : this.attackAnims.get(this.random.nextInt(this.attackAnims.size())));
   }

   @Override
   public void registerControllers(ControllerRegistrar control) {
      control.add(new AnimationController[]{this.addAnimationTriggers(this.penguinVehicleController(this))});
   }

   public <T extends RideableTBAnimal & GeoEntity> AnimationController<T> penguinVehicleController(T entity) {
      return new AnimationController(entity, "movement", 3, event -> {
         if (entity.isInWater()) {
            if (event.isMoving()) {
               event.getController().setAnimation(RawAnimation.begin().then("swim", LoopType.LOOP));
            } else {
               event.getController().setAnimation(RawAnimation.begin().then("sit", LoopType.LOOP));
            }

            return PlayState.CONTINUE;
         } else {
            return TBAnimControllers.vehicleState(entity, event);
         }
      });
   }
}
