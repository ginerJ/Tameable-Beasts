package com.modderg.tameablebeasts.client.item;

import com.modderg.tameablebeasts.server.item.BugArmorHelmetItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BugArmorHelmerModel extends GeoModel<BugArmorHelmetItem> {
  public ResourceLocation getModelResource(BugArmorHelmetItem animatable) {
    return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/bug_armor_helmet.geo.json");
  }

  public ResourceLocation getTextureResource(BugArmorHelmetItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/models/armor/bug_armor_helmet.png");
  }

  public ResourceLocation getAnimationResource(BugArmorHelmetItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "animations/nothing.animation.json");
  }
}
