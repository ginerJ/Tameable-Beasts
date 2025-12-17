package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.ChikoteEntity;
import net.minecraft.resources.ResourceLocation;

public class ChikoteModel extends TBGeoModel<ChikoteEntity> {
  static final ResourceLocation[] textures =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/chikote0.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/chikote1.png"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/entity/chikote2.png")
      };
  static final ResourceLocation[] models =
      new ResourceLocation[] {
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/chikote.geo.json"),
        ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/chikote_baby.geo.json")
      };
  static final ResourceLocation animations =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "animations/chikote.animation.json");

  public ResourceLocation getModelResource(ChikoteEntity entity) {
    return entity.isBaby() ? models[1] : models[0];
  }

  public ResourceLocation getTextureResource(ChikoteEntity entity) {
    return textures[entity.getTextureID()];
  }

  public ResourceLocation getAnimationResource(ChikoteEntity entity) {
    return animations;
  }
}
