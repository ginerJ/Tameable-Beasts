package com.modderg.tameablebeasts.server.entity.goals;

import com.modderg.tameablebeasts.server.entity.abstracts.FlyingTBAnimal;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TBWaterAvoidRandomFlyingGoal extends Goal {
   protected final FlyingTBAnimal mob;
   protected final double speedModifier;
   protected final int maxInterval;
   protected Vec3 wantedPos;
   protected int interval;

   public TBWaterAvoidRandomFlyingGoal(FlyingTBAnimal mob, double speedMod, int interval) {
      this.mob = mob;
      this.speedModifier = speedMod;
      this.maxInterval = interval;
      this.interval = mob.getRandom().nextInt(interval);
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      if (!this.mob.isVehicle() && this.mob.isServerFlying()) {
         if (this.mob.getNoActionTime() >= 100) {
            return false;
         } else if (this.interval <= 0 || this.mob.isServerFlying() && this.mob.getFlightCycleCount() < 100) {
            if (this.mob.getFlightCycleCount() < 100 && this.mob.isServerFlying()) {
               this.wantedPos = this.findLandingSpot();
            } else {
               this.wantedPos = this.getPosition();
            }

            return this.wantedPos != null;
         } else {
            this.interval--;
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone() && !this.mob.isVehicle();
   }

   public void start() {
      this.mob.getNavigation().moveTo(this.wantedPos.x, this.wantedPos.y, this.wantedPos.z, this.speedModifier);
   }

   public void stop() {
      this.interval = this.mob.getRandom().nextInt(this.maxInterval);
      this.mob.getNavigation().stop();
      super.stop();
   }

   @Nullable
   protected Vec3 getPosition() {
      Vec3 look = this.mob.getViewVector(0.0F);
      int range = 15;
      Vec3 hover = HoverRandomPos.getPos(this.mob, range, 7, look.x, look.z, (float) (Math.PI / 2), 3, 1);
      return hover != null ? hover : AirAndWaterRandomPos.getPos(this.mob, range, 4, -2, look.x, look.z, (float) (Math.PI / 2));
   }

   @Nullable
   protected Vec3 findLandingSpot() {
      if (this.mob.onGround()) {
         return null;
      } else {
         BlockPos pos = this.mob.blockPosition();
         Level level = this.mob.level();

         while (pos.getY() > level.getMinBuildHeight() && level.isEmptyBlock(pos)) {
            pos = pos.below();
         }

         BlockPos landing = pos.above();
         return level.isEmptyBlock(landing) ? Vec3.atCenterOf(landing) : null;
      }
   }
}
