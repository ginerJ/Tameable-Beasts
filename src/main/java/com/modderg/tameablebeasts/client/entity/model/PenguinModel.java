package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.PenguinEntity;
import net.minecraft.resources.ResourceLocation;

public class PenguinModel extends TBGeoModel<PenguinEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/penguin0.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/penguin1.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/penguin2.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/penguin_baby.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/penguin.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/penguin_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "animations/penguin.animation.json");

  public ResourceLocation getModelResource(PenguinEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(PenguinEntity entity) {
    return entity.isBaby() ? textures[3] : textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(PenguinEntity entity) {
    return animations;
  }
}
