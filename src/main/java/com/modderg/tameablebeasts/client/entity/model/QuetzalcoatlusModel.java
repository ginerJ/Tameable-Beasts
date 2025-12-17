package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.QuetzalcoatlusEntity;
import net.minecraft.resources.ResourceLocation;

public class QuetzalcoatlusModel extends TBGeoModel<QuetzalcoatlusEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/quetzal0.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/quetzal1.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/quetzal2.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/quetzal.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/quetzal_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "animations/quetzal.animation.json");

  public ResourceLocation getModelResource(QuetzalcoatlusEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(QuetzalcoatlusEntity entity) {
    return textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(QuetzalcoatlusEntity entity) {
    return animations;
  }
}
