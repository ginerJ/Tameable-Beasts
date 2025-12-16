package com.modderg.tameablebeasts.server.entity.abstracts;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public abstract class RideableTBAnimal extends TBAnimal implements ItemSteerable, TBRideable {
   public boolean moving = false;
   Vec3 previousPosition = this.position();

   protected RideableTBAnimal(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
   }

   @NotNull
   @Override
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (this.isOwnedBy(player) && !player.isShiftKeyDown() && this.hasSaddle() && !this.isFood(itemstack) && !itemstack.is(Items.BRUSH)) {
         if (!this.level().isClientSide()) {
            player.startRiding(this);
         }

         this.messageRiding(player);
         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public void tick() {
      super.tick();
      if (this.isVehicle()) {
         this.moving = this.updateMovingState();
      }
   }

   public void travel(@NotNull Vec3 pos) {
      if (this.isAlive()) {
         if (this.getControllingPassenger() instanceof Player passenger) {
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
            this.setMaxUpStep(1.0F);
            this.setYRot(passenger.getYRot());
            this.setXRot(passenger.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            float x = passenger.xxa * 0.5F;
            float z = passenger.zza;
            if (z <= 0.0F) {
               z *= 0.25F;
            }

            float speedMul = this.getRidingSpeedMultiplier();
            this.setSpeed(this.applyPotionEffectsToSpeed(this.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() * (double)speedMul));
            Vec3 nextPos = new Vec3((double)x, pos.y, (double)z);
            if (!this.level().noCollision(this, this.getBoundingBox().inflate(nextPos.x, 0.0, nextPos.z).move(nextPos))) {
               this.horizontalCollision = true;
            }

            super.travel(nextPos);
         } else {
            super.travel(pos);
         }
      }
   }

   public void superTravel(Vec3 pos) {
      super.travel(pos);
   }

   public boolean boost() {
      return false;
   }

   public boolean updateMovingState() {
      Vec3 currentPosition = this.position();
      boolean flag = !currentPosition.equals(this.previousPosition);
      this.previousPosition = currentPosition;
      return flag;
   }
}
