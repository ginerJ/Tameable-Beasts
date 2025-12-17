package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.server.entity.RolyPolyEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RolyPolyModel extends GeoModel<RolyPolyEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/roly_poly0.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/roly_poly1.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/roly_poly2.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/roly_poly_baby.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/roly_poly.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/roly_poly_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath(
          "tameablebeasts", "animations/roly_poly.animation.json");

  public ResourceLocation getModelResource(RolyPolyEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(RolyPolyEntity entity) {
    return entity.isBaby() ? textures[3] : textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(RolyPolyEntity entity) {
    return animations;
  }
}
