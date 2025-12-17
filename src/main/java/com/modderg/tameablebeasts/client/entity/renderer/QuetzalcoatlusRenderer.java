package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.QuetzalcoatlusModel;
import com.modderg.tameablebeasts.server.entity.QuetzalcoatlusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class QuetzalcoatlusRenderer extends GeoEntityRenderer<QuetzalcoatlusEntity> {
  public QuetzalcoatlusRenderer(Context renderManager) {
    super(renderManager, new QuetzalcoatlusModel());
    this.shadowRadius = 0.7F;
  }

  public void renderRecursively(
      PoseStack poseStack,
      QuetzalcoatlusEntity animatable,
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
      if (animatable.hasStand() || !bone.getName().contains("stand")) {
        if (animatable.hasChest() || !bone.getName().equals("chest")) {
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
  }
}
