package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.client.entity.TBGeoModel;
import com.modderg.tameablebeasts.server.entity.ScarecrowAllayEntity;
import net.minecraft.resources.ResourceLocation;

public class ScarecrowAllayModel extends TBGeoModel<ScarecrowAllayEntity> {
  public ResourceLocation getModelResource(ScarecrowAllayEntity entity) {
    return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/scarecrow_allay.geo.json");
  }

  public ResourceLocation getTextureResource(ScarecrowAllayEntity entity) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/entity/scarecrow_allay" + entity.getTextureID() + ".png");
  }

  public ResourceLocation getAnimationResource(ScarecrowAllayEntity entity) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "animations/scarecrow_allay.animation.json");
  }
}
