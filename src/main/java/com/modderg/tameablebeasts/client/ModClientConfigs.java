package com.modderg.tameablebeasts.client;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.Builder;

public class ModClientConfigs {
   public static final Builder BUILDER = new Builder();
   public static final ForgeConfigSpec SPEC = BUILDER.build();

   static {
      BUILDER.push("Configs for Tameable Beasts");
      BUILDER.pop();
   }
}
