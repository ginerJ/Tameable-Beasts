package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.BeetleDroneModel;
import com.modderg.tameablebeasts.server.entity.BeetleDrone;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BeetleDroneRenderer extends GeoEntityRenderer<BeetleDrone> {
  public BeetleDroneRenderer(Context renderManager) {
    super(renderManager, new BeetleDroneModel());
    this.shadowRadius = 0.2F;
  }

  public void renderRecursively(
      PoseStack poseStack,
      BeetleDrone animatable,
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
    super.renderRecursively(
        poseStack,
        animatable,
        bone,
        renderType,
        bufferSource,
        buffer,
        isReRender,
        partialTick,
        15728880,
        packedOverlay,
        red,
        green,
        blue,
        alpha);
  }
}
