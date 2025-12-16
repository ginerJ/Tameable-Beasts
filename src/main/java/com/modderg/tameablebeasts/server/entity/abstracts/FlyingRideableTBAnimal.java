package com.modderg.tameablebeasts.server.entity.abstracts;

import com.modderg.tameablebeasts.client.packet.CtoSSyncRiderWantsFlying;
import com.modderg.tameablebeasts.registry.TBPacketRegistry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class FlyingRideableTBAnimal extends FlyingTBAnimal implements TBRideable, PlayerRideableJumping {
   protected final int maxFlyingStamina = 50;
   protected int flyingStamina = 50;
   private int travelCount = 0;
   protected int consumeStaminaModule = 0;
   protected int recoverStaminaModule = 0;
   protected float downMovementAngle = 0.0F;
   protected boolean riderWantsFlying = false;
   protected boolean wasWalking = this.onGround();
   public boolean upInput = false;
   public boolean downInput = false;

   public void setRiderWantsFlying(boolean i) {
      this.riderWantsFlying = i;
   }

   public boolean getRiderWantFlying() {
      return !this.getPassengers().isEmpty() && this.riderWantsFlying;
   }

   protected FlyingRideableTBAnimal(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
      if (this.hasControllingPassenger()) {
         this.riderWantsFlying = this.onGround();
      }
   }

   @Override
   public String getRidingMessage() {
      return this.getJumpKeyName() + " to Ascend, " + this.getCrouchKeyName() + " to Plummet , " + this.getShiftKeyName() + " to Dismount";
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

   @Override
   public void travel(@NotNull Vec3 vec3) {
      if (this.isAlive()) {
         if (this.getControllingPassenger() instanceof Player passenger) {
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
            this.setRot(passenger.getYRot(), passenger.getXRot() * 0.5F);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            float x = passenger.xxa * 0.5F;
            float z = passenger.zza * 0.5F;
            if (z <= 0.0F) {
               z *= 0.25F;
            }

            this.setSpeed(0.1F);
            boolean tryFlyUp = this.upInput && this.flyingStamina > 0;
            if (this.onGround() && !this.wasWalking) {
               this.wasWalking = true;
            }

            if (tryFlyUp) {
               this.wasWalking = false;
            }

            if (this.level().isClientSide() && this.tickCount % 5 == 0 && this.riderWantsFlying == this.wasWalking) {
               this.riderWantsFlying = !this.wasWalking;
               TBPacketRegistry.sendToServer(new CtoSSyncRiderWantsFlying(this.getId(), !this.wasWalking));
            }

            if (this.wasWalking) {
               super.travel(new Vec3((double)x, vec3.y, (double)z));
               this.travelCountProcess();
            } else {
               double yMov = (double)(-(this.downInput ? 45.0F : this.downMovementAngle)) * (Math.PI / 180.0);
               if (tryFlyUp) {
                  this.travelCount++;
                  yMov = 0.4363323129985824;
                  if (this.travelCount % this.consumeStaminaModule == 0) {
                     this.flyingStamina--;
                  }
               }

               float speed = (float)this.getAttributeValue(Attributes.FLYING_SPEED) * 0.2F;
               speed *= this.getRidingSpeedMultiplier();
               this.moveDist = this.moveDist > 0.0F ? this.moveDist : 0.0F;
               vec3 = new Vec3((double)x, yMov, (double)z);
               this.moveRelative(this.applyPotionEffectsToSpeed((double)speed), vec3);
               this.move(MoverType.SELF, this.getDeltaMovement());
               if (x == 0.0F && z == 0.0F) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(new Vec3(0.9, 1.0, 0.9)));
               }

               if (!this.upInput && this.getDeltaMovement().lengthSqr() < 0.1) {
                  this.setDeltaMovement(this.getDeltaMovement().add(0.0, Math.sin((double)((float)this.tickCount / 4.0F)) * 0.02, 0.0));
               }
            }
         } else {
            super.travel(vec3);
            this.travelCountProcess();
         }
      }
   }

   @Override
   protected Boolean shouldFly() {
      Entity owner = this.getOwner();
      return super.shouldFly()
         && (
            this.getGoalsRequireFlying() && (!this.isTame() || !this.isOrderedToSit() && this.isWandering())
               || !this.hasControllingPassenger() && (this.isAggressive() || !this.onGround() && this.isOverFluidOrVoid())
               || this.getRiderWantFlying()
               || owner != null
                  && (this.distanceTo(owner) > 10.0F && !this.isWandering() || this.isServerFlying() && !owner.onGround() && !this.hasPassenger(owner))
         );
   }

   private void travelCountProcess() {
      this.travelCount--;
      if (this.travelCount % this.recoverStaminaModule == 0 && this.flyingStamina < 50) {
         this.flyingStamina++;
      }
   }

   public float getStaminaScale() {
      return (float)this.flyingStamina * 1.0F / 50.0F;
   }

   public boolean canJump() {
      return true;
   }

   public void handleStartJump(int o) {
   }

   public void handleStopJump() {
   }

   public void onPlayerJump(int o) {
   }
}
