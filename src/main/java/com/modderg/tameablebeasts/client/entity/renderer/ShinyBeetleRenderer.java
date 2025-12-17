package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.ShinyBeetleModel;
import com.modderg.tameablebeasts.server.entity.ShinyBeetleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ShinyBeetleRenderer extends GeoEntityRenderer<ShinyBeetleEntity> {
  public ShinyBeetleRenderer(Context renderManager) {
    super(renderManager, new ShinyBeetleModel());
    this.shadowRadius = 0.6F;
  }

  public void render(
      ShinyBeetleEntity entity,
      float entityYaw,
      float partialTicks,
      @NotNull PoseStack stack,
      @NotNull MultiBufferSource bufferIn,
      int packedLightIn) {
    if (entity.isBaby()) {
      stack.scale(0.75F, 0.75F, 0.75F);
    }

    super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
  }

  public void renderRecursively(
      PoseStack poseStack,
      ShinyBeetleEntity animatable,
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
    String boneName = bone.getName();
    if (boneName.equals("elytra")
        || boneName.equals("elytra3")
        || boneName.equals("eye")
        || boneName.equals("eye2")
        || boneName.equals("belly")) {
      packedLight = 15728880;
    }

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
