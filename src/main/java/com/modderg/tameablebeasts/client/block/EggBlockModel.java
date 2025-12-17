package com.modderg.tameablebeasts.client.block;

import com.modderg.tameablebeasts.server.block.EggBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class EggBlockModel<T extends BlockEntity & GeoBlockEntity>
    extends GeoModel<EggBlockEntity> {
  public ResourceLocation getModelResource(EggBlockEntity entity) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "geo/" + entity.getCleanSpecies().toLowerCase() + "_egg.geo.json");
  }

  public ResourceLocation getTextureResource(EggBlockEntity entity) {
    return ResourceLocation.fromNamespaceAndPath(
        "tameablebeasts", "textures/block/" + entity.getCleanSpecies().toLowerCase() + "_egg.png");
  }

  public ResourceLocation getAnimationResource(EggBlockEntity animatable) {
    return null;
  }
}
