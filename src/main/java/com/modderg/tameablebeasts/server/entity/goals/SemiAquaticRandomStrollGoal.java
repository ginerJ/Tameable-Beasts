package com.modderg.tameablebeasts.server.entity.goals;

import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import com.modderg.tameablebeasts.server.entity.abstracts.TBSemiAquatic;
import javax.annotation.Nullable;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;

public class SemiAquaticRandomStrollGoal extends RandomStrollGoal {
   TBAnimal tameable;

   public SemiAquaticRandomStrollGoal(TBAnimal mob, double speed) {
      super(mob, speed, 10);
      this.tameable = mob;
   }

   public boolean canUse() {
      return !this.tameable.isOrderedToSit() && super.canUse();
   }

   public boolean canContinueToUse() {
      return !this.tameable.isOrderedToSit() && super.canContinueToUse();
   }

   @Nullable
   protected Vec3 getPosition() {
      return this.tameable instanceof TBSemiAquatic && this.tameable.isInWater()
         ? BehaviorUtils.getRandomSwimmablePos(this.tameable, 10, 7)
         : super.getPosition();
   }
}
