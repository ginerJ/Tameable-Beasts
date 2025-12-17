package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.GroundBeetleModel;
import com.modderg.tameablebeasts.server.entity.GroundBeetleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GroundBeetleRender extends GeoEntityRenderer<GroundBeetleEntity> {
  public GroundBeetleRender(Context renderManager) {
    super(renderManager, new GroundBeetleModel());
    this.shadowRadius = 0.6F;
  }

  public void render(
      GroundBeetleEntity entity,
      float entityYaw,
      float partialTicks,
      PoseStack stack,
      MultiBufferSource bufferIn,
      int packedLightIn) {
    if (entity.isBaby()) {
      stack.scale(0.9F, 0.9F, 0.9F);
    } else {
      stack.scale(1.15F, 1.15F, 1.15F);
    }

    super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
  }
}
