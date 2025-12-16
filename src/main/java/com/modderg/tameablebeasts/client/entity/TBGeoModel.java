package com.modderg.tameablebeasts.client.entity;

import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import net.minecraft.util.Mth;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.model.GeoModel;

public abstract class TBGeoModel<T extends TBAnimal> extends GeoModel<T> {
   public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      float pt = animationState.getPartialTick();
      float maxYaw = 45.0F;
      float initialYaw = animatable.getViewYRot(pt) - Mth.lerp(pt, animatable.yBodyRotO, animatable.yBodyRot);
      animatable.cachedHeadYaw = Mth.clamp(initialYaw, -maxYaw, maxYaw);
      animatable.cachedHeadPitch = animatable.getViewXRot(pt);
   }

   public void applyMolangQueries(T animatable, double animTime) {
      super.applyMolangQueries(animatable, animTime);
      MolangParser parser = MolangParser.INSTANCE;
      parser.setValue("query.head_y", () -> (double)animatable.cachedHeadYaw);
      parser.setValue("query.head_x", () -> (double)animatable.cachedHeadPitch);
   }
}
