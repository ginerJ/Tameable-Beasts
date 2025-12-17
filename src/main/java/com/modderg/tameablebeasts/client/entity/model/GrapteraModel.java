package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.GrapteranodonEntity;
import net.minecraft.resources.ResourceLocation;

public class GrapteraModel extends TBGeoModel<GrapteranodonEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/grapteranodon0.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/grapteranodon1.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/grapteranodon2.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/grapteranodon.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/grapteranodon_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "animations/graptera.animation.json");

  public ResourceLocation getModelResource(GrapteranodonEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(GrapteranodonEntity entity) {
    return textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(GrapteranodonEntity entity) {
    return animations;
  }
}
