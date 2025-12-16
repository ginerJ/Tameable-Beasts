package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.server.entity.FurGolemEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FurGolemModel extends GeoModel<FurGolemEntity> {
   public ResourceLocation getModelResource(FurGolemEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/fur_golem.geo.json");
   }

   public ResourceLocation getTextureResource(FurGolemEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/fur_golem.png");
   }

   public ResourceLocation getAnimationResource(FurGolemEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "animations/fur_golem.animation.json");
   }
}
