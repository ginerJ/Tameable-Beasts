package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.CrestedGeckoEntity;
import net.minecraft.resources.ResourceLocation;

public class CrestedGeckoModel extends TBGeoModel<CrestedGeckoEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/crested_gecko0.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/crested_gecko1.png"),
        ResourceLocation.fromNamespaceAndPath(
            "tameablebeasts", "textures/entity/crested_gecko2.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/crested_gecko.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/crested_gecko_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath(
          "tameablebeasts", "animations/crested_gecko.animation.json");

  public ResourceLocation getModelResource(CrestedGeckoEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(CrestedGeckoEntity entity) {
    return textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(CrestedGeckoEntity entity) {
    return animations;
  }
}
