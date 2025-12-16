package com.modderg.tameablebeasts.server.entity.goals;

import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import net.minecraft.world.entity.ai.goal.Goal;

public class RunFromNowAndThenGoal extends Goal {
   TBAnimal mob;
   private int timer;
   int maxWait = 1000;

   public RunFromNowAndThenGoal(TBAnimal mob) {
      this.mob = mob;
      this.timer = mob.getRandom().nextInt(0, this.maxWait);
   }

   public boolean canUse() {
      return !this.mob.isTame() && !this.mob.isOrderedToSit() && !this.mob.isInWater();
   }

   public boolean canContinueToUse() {
      return this.canUse();
   }

   public void tick() {
      if (this.timer-- <= 0) {
         this.mob.setRunning(!this.mob.isRunning());
         this.timer = this.mob.getRandom().nextInt(0, this.maxWait);
      }

      super.tick();
   }
}
