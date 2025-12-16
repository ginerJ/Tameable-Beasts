package com.modderg.tameablebeasts.server.entity.abstracts;

import com.modderg.tameablebeasts.server.entity.goals.TBFollowOwnerGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

public interface TBSemiAquatic {
   default boolean isAquatic() {
      return ((Mob)this).getMoveControl() instanceof SmoothSwimmingMoveControl;
   }

   default void switchNavigation() {
      if (((Mob)this).getMoveControl() instanceof SmoothSwimmingMoveControl) {
         this.setMoveControl(new MoveControl((TBAnimal)this));
         this.setPathNavigation(new GroundPathNavigation((Mob)this, this.level()));
      } else {
         this.setMoveControl(new SmoothSwimmingMoveControl((Mob)this, 85, 10, 0.02F, 0.1F, false));
         this.setPathNavigation(new WaterBoundPathNavigation((Mob)this, this.level()));
      }

      this.getFollowOwnerGoal().refreshNavigatorPath();
   }

   default void initPathAndMoveControls() {
      this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
      this.switchNavigation();
   }

   Level level();

   TBFollowOwnerGoal getFollowOwnerGoal();

   void setMoveControl(MoveControl var1);

   void setPathNavigation(PathNavigation var1);

   void setPathfindingMalus(BlockPathTypes var1, float var2);
}
