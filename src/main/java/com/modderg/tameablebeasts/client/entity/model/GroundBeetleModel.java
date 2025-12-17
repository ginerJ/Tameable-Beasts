package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.GroundBeetleEntity;
import net.minecraft.resources.ResourceLocation;

public class GroundBeetleModel extends TBGeoModel<GroundBeetleEntity> {
  static final ResourceLocation[][] textures =
      new ResourceLocation[][] {
        {
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/jaw_beetle0.png"),
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/jaw_beetle1.png"),
          ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/jaw_beetle2.png")
        },
        {
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/rhyno_beetle0.png"),
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/rhyno_beetle1.png"),
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/rhyno_beetle2.png")
        },
        {
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/jaw_metal_beetle0.png"),
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/jaw_metal_beetle1.png"),
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/jaw_metal_beetle2.png")
        },
        {
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/rhyno_metal_beetle0.png"),
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/rhyno_metal_beetle1.png"),
          ResourceLocation.fromNamespaceAndPath(
              "tameablebeasts", "textures/entity/rhyno_metal_beetle2.png")
        }
      };
  static final ResourceLocation bb_texture =
      ResourceLocation.fromNamespaceAndPath(
          "tameablebeasts", "textures/entity/shiny_beetle_baby.png");
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/ground_beetle.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/shiny_beetle_baby.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/metal_beetle.geo.json")
      };
  static final ResourceLocation[] animations =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "animations/ground_beetle.animation.json"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "animations/shiny_beetle_baby.animation.json"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "animations/metal_beetle.animation.json")
      };

  public ResourceLocation getModelResource(GroundBeetleEntity entity) {
    if (entity.isBaby()) {
      return models[1];
    } else {
      return entity.isMetallic() ? models[2] : models[0];
    }
  }

  public ResourceLocation getTextureResource(GroundBeetleEntity entity) {
    return entity.isBaby()
        ? bb_texture
        : textures[entity.getBeetleID() + (entity.isMetallic() ? 2 : 0)][entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(GroundBeetleEntity entity) {
    if (entity.isBaby()) {
      return animations[1];
    } else {
      return entity.isMetallic() ? animations[2] : animations[0];
    }
  }
}
