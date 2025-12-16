package com.modderg.tameablebeasts.server.entity;

import com.modderg.tameablebeasts.client.entity.TBAnimControllers;
import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.client.gui.TBMenuScarecrow;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.entity.abstracts.FlyingTBAnimal;
import com.modderg.tameablebeasts.server.entity.goals.IncludesSitingRidingMeleeAttackGoal;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.Tags.Items;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;

public class ScarecrowAllayEntity extends FlyingTBAnimal implements GeoEntity {
   public ScarecrowAllayEntity(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
      this.textureIdSize = 3;
      this.attackAnims.add("attack");
      this.setPathfindingMalus(BlockPathTypes.WATER, -3.0F);
      this.setPathfindingMalus(BlockPathTypes.WATER_BORDER, 16.0F);
      this.inventory = new TBItemStackHandler(this, 1);
   }

   public static Builder setCustomAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 45.0)
         .add(Attributes.FLYING_SPEED, 0.15F)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.FOLLOW_RANGE, 48.0);
   }

   @Override
   public void updateAttributes() {
      double atkDamage = 3.0;
      if (this.hasScythe()) {
         atkDamage = 12.0;
      }

      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(atkDamage);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.addGoals(
         new Goal[]{
            new SitWhenOrderedToGoal(this),
            new IncludesSitingRidingMeleeAttackGoal(this, 2.0, true),
            new LookAtPlayerGoal(this, Player.class, 6.0F),
            new RandomLookAroundGoal(this),
            new FloatGoal(this)
         }
      );
      this.addTargetGoals(new Goal[]{new OwnerHurtByTargetGoal(this), new OwnerHurtTargetGoal(this), new HurtByTargetGoal(this, new Class[0])});
   }

   @NotNull
   @Override
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (this.isOwnedBy(player)) {
         if (itemstack.is(Items.SHEARS)) {
            this.setTextureId(this.random.nextInt(3));
            this.spawnItemParticles(new ItemStack(net.minecraft.world.item.Items.PUMPKIN), 16, this);
            return InteractionResult.SUCCESS;
         }
      } else if (!this.isTame()) {
         this.tameTBAnimal(player, null, 100);
      }

      return super.mobInteract(player, hand);
   }

   @Override
   public Item[] getBrushDrops() {
      return new Item[]{net.minecraft.world.item.Items.WHEAT};
   }

   public boolean isFood(ItemStack itemstack) {
      return itemstack.is(TBTagRegistry.Items.SCARECROW_FOOD);
   }

   public boolean hasScythe() {
      return this.inventory.getStackInSlot(0).is((Item)TBItemRegistry.IRON_BIG_HOE.get());
   }

   @Override
   protected TBMenu createMenu(int containerId, Inventory playerInventory) {
      return new TBMenuScarecrow(containerId, playerInventory, this);
   }

   public SoundEvent getAmbientSound() {
      return !this.isStill() ? (SoundEvent)TBSoundRegistry.SCARECROW_AMBIENT.get() : (SoundEvent)TBSoundRegistry.SCARECROW_FLY.get();
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)TBSoundRegistry.SCARECROW_DEATH.get();
   }

   protected SoundEvent getHurtSound(DamageSource p_21239_) {
      return (SoundEvent)TBSoundRegistry.SCARECROW_HURT.get();
   }

   @Override
   public SoundEvent getTameSound() {
      return (SoundEvent)TBSoundRegistry.SCARECROW_INTERACT.get();
   }

   @Override
   public SoundEvent getInteractSound() {
      return (SoundEvent)TBSoundRegistry.SCARECROW_INTERACT.get();
   }

   @Override
   public void registerControllers(ControllerRegistrar control) {
      control.add(new AnimationController[]{this.addAnimationTriggers(TBAnimControllers.flyOnlyController(this))});
   }
}
