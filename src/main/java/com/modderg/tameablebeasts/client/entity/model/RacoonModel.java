package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.RacoonEntity;
import net.minecraft.resources.ResourceLocation;

public class RacoonModel extends TBGeoModel<RacoonEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/racoon0.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/racoon1.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/racoon2.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/racoon.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/racoon_baby.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/racoon_fat.geo.json")
      };
  static final ResourceLocation[] animations =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "animations/racoon.animation.json"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "animations/racoon_baby.animation.json")
      };

  public ResourceLocation getModelResource(RacoonEntity entity) {
    if (entity.isBaby()) {
      return models[1];
    } else {
      return entity.isBellyFull() ? models[2] : models[0];
    }
  }

  public ResourceLocation getTextureResource(RacoonEntity entity) {
    return textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(RacoonEntity entity) {
    return entity.isBaby() ? animations[1] : animations[0];
  }
}
