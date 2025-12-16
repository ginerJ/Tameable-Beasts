package com.modderg.tameablebeasts.client.entity.renderer;

import com.modderg.tameablebeasts.client.entity.model.FurGolemModel;
import com.modderg.tameablebeasts.server.entity.FurGolemEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class FurGolemRenderer extends GeoEntityRenderer<FurGolemEntity> {
   public FurGolemRenderer(Context renderManager) {
      super(renderManager, new FurGolemModel());
      this.shadowRadius = 0.6F;
   }
}
