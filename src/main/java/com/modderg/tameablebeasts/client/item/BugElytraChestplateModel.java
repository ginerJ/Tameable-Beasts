package com.modderg.tameablebeasts.client.item;

import com.modderg.tameablebeasts.server.item.BugElytraChestplateItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BugElytraChestplateModel extends GeoModel<BugElytraChestplateItem> {
  public ResourceLocation getModelResource(BugElytraChestplateItem animatable) {
    return ResourceLocation.fromNamespaceAndPath("tameablebeasts", "geo/bug_elytra.geo.json");
  }

  public ResourceLocation getTextureResource(BugElytraChestplateItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/models/armor/bug_armor_elytra.png");
  }

  public ResourceLocation getAnimationResource(BugElytraChestplateItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "animations/bug_elytra.animation.json");
  }
}
