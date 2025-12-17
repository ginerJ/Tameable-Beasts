package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.ShinyBeetleEntity;
import net.minecraft.resources.ResourceLocation;

public class ShinyBeetleModel extends TBGeoModel<ShinyBeetleEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/shiny_beetle0.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/shiny_beetle1.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/shiny_beetle2.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/shiny_beetle_baby.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/shiny_beetle.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/shiny_beetle_baby.geo.json")
      };
  static final ResourceLocation[] animations =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "animations/shiny_beetle.animation.json"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "animations/shiny_beetle_baby.animation.json")
      };

  public ResourceLocation getModelResource(ShinyBeetleEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(ShinyBeetleEntity entity) {
    return entity.isBaby() ? textures[3] : textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(ShinyBeetleEntity entity) {
    return entity.isBaby() ? animations[1] : animations[0];
  }
}
