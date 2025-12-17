package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.ArgentavisModel;
import com.modderg.tameablebeasts.server.entity.ArgentavisEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ArgentavisRenderer extends GeoEntityRenderer<ArgentavisEntity> {
  public ArgentavisRenderer(Context renderManager) {
    super(renderManager, new ArgentavisModel());
    this.shadowRadius = 0.7F;
  }

  public void renderRecursively(
      PoseStack poseStack,
      ArgentavisEntity animatable,
      GeoBone bone,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      float red,
      float green,
      float blue,
      float alpha) {
    if (animatable.hasSaddle() || !bone.getName().contains("saddle")) {
      super.renderRecursively(
          poseStack,
          animatable,
          bone,
          renderType,
          bufferSource,
          buffer,
          isReRender,
          partialTick,
          packedLight,
          packedOverlay,
          red,
          green,
          blue,
          alpha);
    }
  }
}
