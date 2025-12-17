package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.ScarecrowAllayModel;
import com.modderg.tameablebeasts.server.entity.ScarecrowAllayEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ScarecrowAllayRenderer extends GeoEntityRenderer<ScarecrowAllayEntity> {
  public ScarecrowAllayRenderer(Context renderManager) {
    super(renderManager, new ScarecrowAllayModel());
    this.shadowRadius = 0.5F;
  }

  public void renderRecursively(
      PoseStack poseStack,
      ScarecrowAllayEntity animatable,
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
    if (bone.getName().contains("light")) {
      packedLight = 15728880;
    }

    if (animatable.hasScythe() || !bone.getName().equals("light_hoe")) {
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
