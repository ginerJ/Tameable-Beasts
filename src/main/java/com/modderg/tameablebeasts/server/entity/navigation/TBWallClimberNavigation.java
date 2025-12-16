package com.modderg.tameablebeasts.server.entity.navigation;

import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.level.Level;

public class TBWallClimberNavigation extends WallClimberNavigation {
   TBAnimal animal;

   public TBWallClimberNavigation(TBAnimal p_26580_, Level p_26581_) {
      super(p_26580_, p_26581_);
      this.animal = p_26580_;
   }

   public boolean moveTo(Entity p_26583_, double p_26584_) {
      return this.animal.isOrderedToSit() ? false : super.moveTo(p_26583_, p_26584_);
   }

   public void tick() {
      if (!this.animal.isOrderedToSit()) {
         super.tick();
      }
   }
}
