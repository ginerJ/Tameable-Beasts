package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.CustomJumpMeter;
import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuGrasshopper;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.config.TBMobConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.RideableTBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowOwnerGoal;
import com.modderg.tameablebeasts.server.entity.goals.TBFollowParentGoal;
import com.modderg.tameablebeasts.server.entity.goals.TakeCareOfEggsGoal;
import com.modderg.tameablebeasts.server.entity.goals.TameablePanicGoal;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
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
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;

public class GrasshopperEntity extends RideableTBAnimal implements PlayerRideableJumping, CustomJumpMeter {
   protected float playerJumpPendingScale = 0.0F;
   boolean allowStandSliding = true;
   protected int jumpCount = this.random.nextInt(100, 200);
   protected boolean isJumping = false;
   private int jumpingTicks = 100;

   public GrasshopperEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
      this.hasWarmthVariants();
      this.inventory = new TBItemStackHandler(this, 17);
   }

   @NotNull
   public MobType getMobType() {
      return MobType.ARTHROPOD;
   }

   public static Builder setCustomAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.15).add(Attributes.JUMP_STRENGTH, 2.5);
   }

   @Override
   public void updateAttributes() {
      double maxHealth = 25.0;
      if (this.isTame()) {
         maxHealth += TBMobConfigs.GRASSHOPPER.extraTameHP();
      }

      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
   }

   public static boolean checkGrasshopperSpawnRules(
      EntityType<GrasshopperEntity> p_218242_, LevelAccessor p_218243_, MobSpawnType p_218244_, BlockPos p_218245_, RandomSource p_218246_
   ) {
      return checkAnimalSpawnRules(p_218242_, p_218243_, p_218244_, p_218245_, p_218246_) && TBMobConfigs.GRASSHOPPER.canSpawnConfig();
   }

   protected void registerGoals() {
      super.registerGoals();
      this.addGoals(
         new Goal[]{
            new TameablePanicGoal(this, 1.2),
            new TBFollowOwnerGoal(this, 1.0, 10.0F, 6.0F),
            new FloatGoal(this),
            new SitWhenOrderedToGoal(this),
            new TakeCareOfEggsGoal(this, 15, TBPOITypesRegistry.GRASSHOPPER_POI),
            new TemptGoal(this, 1.1, Ingredient.of(TBTagRegistry.Items.GRASSHOPPER_FOOD), false),
            new WaterAvoidingRandomStrollGoal(this, 1.0),
            new TameablePanicGoal(this, 1.25),
            new RandomSwimmingGoal(this, 1.0, 10),
            new BreedGoal(this, 1.0),
            new TBFollowParentGoal(this, 1.0),
            new LookAtPlayerGoal(this, Player.class, 6.0F),
            new RandomLookAroundGoal(this)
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
      return new Item[]{(Item)TBItemRegistry.GRASSHOPPER_LEG.get()};
   }

   @Override
   public String getRidingMessage() {
      return this.getJumpKeyName() + " to Jump, " + this.getShiftKeyName() + " to Dismount";
   }

   public boolean isFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.GRASSHOPPER_FOOD);
   }

   @Override
   public boolean isTameFood(ItemStack itemStack) {
      return itemStack.is(TBTagRegistry.Items.GRASSHOPPER_TAME_FOOD);
   }

   @Override
   public void tick() {
      if (this.jumpCount >= 0) {
         this.jumpCount--;
      }

      this.jumpingTicks = Math.min(this.jumpingTicks + 10, 100);
      super.tick();
   }

   public boolean causeFallDamage(float p_147187_, float p_147188_, @NotNull DamageSource p_147189_) {
      return false;
   }

   @Override
   public EggBlockItem getEgg() {
      return (EggBlockItem)TBItemRegistry.GRASSHOPPER_EGG_ITEM.get();
   }

   @Override
   protected TBMenu createMenu(int containerId, Inventory playerInventory) {
      return new TBMenuGrasshopper(containerId, playerInventory, this);
   }

   @Override
   public boolean hasSaddle() {
      return !this.isBaby() && this.inventory.getStackInSlot(0).is(Items.SADDLE);
   }

   public boolean hasChest() {
      return !this.isBaby() && this.inventory.getStackInSlot(1).is(Items.CHEST);
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)TBSoundRegistry.GRASSHOPPER_AMBIENT.get();
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)TBSoundRegistry.GRASSHOPPER_DEATH.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource p_21239_) {
      return (SoundEvent)TBSoundRegistry.GRASSHOPPER_HURT.get();
   }

   protected void playStepSound(@NotNull BlockPos p_20135_, @NotNull BlockState p_20136_) {
      this.playSound((SoundEvent)TBSoundRegistry.GRASSHOPPER_STEPS.get(), 0.15F, 1.0F);
   }

   @Override
   public SoundEvent getTameSound() {
      return (SoundEvent)TBSoundRegistry.GRASSHOPPER_INTERACT.get();
   }

   @Override
   public SoundEvent getInteractSound() {
      return (SoundEvent)TBSoundRegistry.GRASSHOPPER_INTERACT.get();
   }

   @Override
   public float getRidingSpeedMultiplier() {
      return !this.onGround() ? 2.0F : 0.9F;
   }

   @Override
   public void travel(@NotNull Vec3 vec333) {
      if (this.isAlive()) {
         if (!this.isTame() && this.jumpCount == 0 && this.onGround()) {
            this.jumpFromGround();
            this.playSound((SoundEvent)TBSoundRegistry.GRASSHOPPER_JUMP.get(), 0.15F, 1.0F);
            this.jumpCount = this.random.nextInt(20, 150);
         }

         if (this.getControllingPassenger() instanceof Player passenger) {
            this.setYRot(passenger.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(passenger.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            float f = passenger.xxa * 0.25F;
            float f1 = passenger.zza / 2.0F;
            if (f1 <= 0.0F) {
               f1 *= 0.25F;
            }

            if (this.onGround() && this.playerJumpPendingScale == 0.0F && !this.allowStandSliding) {
               f = 0.0F;
               f1 = 0.0F;
            }

            if (this.playerJumpPendingScale > 0.0F && !this.isJumping() && this.onGround()) {
               double d0 = this.getCustomJump() * (double)this.playerJumpPendingScale * (double)this.getBlockJumpFactor();
               double d1 = d0 + (double)this.getJumpPower();
               Vec3 vec3 = this.getDeltaMovement();
               this.setDeltaMovement(vec3.x, d1 * 0.7F, vec3.z);
               this.setIsJumping(true);
               this.hasImpulse = true;
               ForgeHooks.onLivingJump(this);
               if (f1 > 0.0F) {
                  float f2 = Mth.sin(this.getYRot() * (float) (Math.PI / 180.0));
                  float f3 = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0));
                  this.setDeltaMovement(
                     this.getDeltaMovement().add((double)(-1.5F * f2 * this.playerJumpPendingScale), 0.0, (double)(1.5F * f3 * this.playerJumpPendingScale))
                  );
               }

               this.playerJumpPendingScale = 0.0F;
            }

            if (this.isControlledByLocalInstance()) {
               this.setSpeed((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED));
               super.superTravel(new Vec3((double)f, vec333.y, (double)f1));
            } else if (passenger instanceof Player) {
               this.setDeltaMovement(Vec3.ZERO);
            }

            if (this.onGround()) {
               this.playerJumpPendingScale = 0.0F;
               this.setIsJumping(false);
            }

            this.tryCheckInsideBlocks();
         } else {
            super.superTravel(vec333);
         }
      }
   }

   public boolean isJumping() {
      return this.isJumping;
   }

   public void setIsJumping(boolean b) {
      this.isJumping = b;
   }

   public double getCustomJump() {
      return this.getAttributeValue(Attributes.JUMP_STRENGTH);
   }

   protected float getJumpPower() {
      if (this.jumpCount == 0) {
         this.jumpCount = this.random.nextInt(100, 200);
         return 0.84F * this.getBlockJumpFactor();
      } else {
         return super.getJumpPower();
      }
   }

   public void onPlayerJump(int p_21696_) {
      if (this.hasSaddle()) {
         if (p_21696_ < 0) {
            p_21696_ = 0;
         } else {
            this.allowStandSliding = true;
         }

         if (p_21696_ >= 90) {
            this.playerJumpPendingScale = 1.0F;
         } else {
            this.playerJumpPendingScale = 0.4F + 0.4F * (float)p_21696_ / 90.0F;
         }

         this.jumpingTicks = 0;
      }
   }

   public boolean canJump() {
      return this.hasSaddle();
   }

   public void handleStartJump(int p_21695_) {
      this.playSound((SoundEvent)TBSoundRegistry.GRASSHOPPER_JUMP.get(), 0.15F, 1.0F);
   }

   public void handleStopJump() {
   }

   @Override
   public ResourceLocation getStaminaSpriteLocation() {
      return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/gui/grasshopper_stamina.png");
   }

   @Override
   public ResourceLocation getStaminaBackgroundLocation() {
      return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/gui/grasshopper_stamina_back.png");
   }

   @Override
   public Vec2 getStaminaSpriteDimensions() {
      return new Vec2(40.0F, 32.0F);
   }

   @Override
   public float getStaminaHeight() {
      return (float)this.jumpingTicks / 100.0F;
   }

   public <T extends RideableTBAnimal & GeoEntity> AnimationController<T> jumpController(T entity) {
      return new AnimationController(entity, "movement", 2, event -> {
         if (!entity.onGround() && entity.getDeltaMovement().y > 0.0) {
            event.getController().setAnimation(RawAnimation.begin().then("jump", LoopType.LOOP));
            return PlayState.CONTINUE;
         } else {
            return TBAnimControllers.groundState(entity, event);
         }
      });
   }

   @Override
   public void registerControllers(ControllerRegistrar control) {
      control.add(new AnimationController[]{this.addAnimationTriggers(this.jumpController(this))});
   }
}
