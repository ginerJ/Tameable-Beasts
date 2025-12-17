package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.ArgentavisEntity;
import net.minecraft.resources.ResourceLocation;

public class ArgentavisModel extends TBGeoModel<ArgentavisEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/argentavis0.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/argentavis1.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/argentavis2.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/argentavis.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/argentavis_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath(
          "tameablebeasts", "animations/argentavis.animation.json");

  public ResourceLocation getModelResource(ArgentavisEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(ArgentavisEntity entity) {
    return textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(ArgentavisEntity entity) {
    return animations;
  }
}
