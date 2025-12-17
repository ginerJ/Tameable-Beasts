package com.modderg.tameablebeasts.client.entity.model;

import com.modderg.tameablebeasts.server.entity.BeetleDrone;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BeetleDroneModel extends GeoModel<BeetleDrone> {
  public ResourceLocation getModelResource(BeetleDrone entity) {
    return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/beetle_drone.geo.json");
  }

  public ResourceLocation getTextureResource(BeetleDrone entity) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/entity/beetle_drone.png");
  }

  public ResourceLocation getAnimationResource(BeetleDrone entity) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "animations/shiny_beetle.animation.json");
  }
}
