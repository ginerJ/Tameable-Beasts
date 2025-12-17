package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.GrasshopperEntity;
import net.minecraft.resources.ResourceLocation;

public class GrasshopperModel extends TBGeoModel<GrasshopperEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/giant_grasshopper0.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/giant_grasshopper1.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/giant_grasshopper2.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/giant_grasshopper.geo.json"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "geo/giant_grasshopper_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath(
          "tameablebeasts", "animations/grasshopper.animation.json");

  public ResourceLocation getModelResource(GrasshopperEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(GrasshopperEntity entity) {
    return textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(GrasshopperEntity entity) {
    return animations;
  }
}
