package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.PenguinModel;
import com.modderg.tameablebeasts.server.entity.PenguinEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PenguinRendererer extends GeoEntityRenderer<PenguinEntity> {
   public PenguinRendererer(Context renderManager) {
      super(renderManager, new PenguinModel());
      this.shadowRadius = 0.4F;
   }

   public void renderRecursively(
      PoseStack poseStack,
      PenguinEntity animatable,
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
      float alpha
   ) {
      if (animatable.getHelmet() || !bone.getName().contains("helmet")) {
         if (animatable.hasSword() >= 1 || !bone.getName().contains("sword")) {
            if (animatable.hasSword() >= 2 || !bone.getName().contains("sword2")) {
               if (animatable.hasSaddle() || !bone.getName().contains("armor")) {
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
                     alpha
                  );
               }
            }
         }
      }
   }
}
