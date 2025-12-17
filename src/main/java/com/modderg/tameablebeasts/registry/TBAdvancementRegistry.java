package com.modderg.tameablebeasts.registry;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class TBAdvancementRegistry {
  public static final ResourceLocation BRUSH_A_BEAST =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "brush_a_beast");
  public static final ResourceLocation METAL_BEETLE =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "metal_beetle");
  public static final ResourceLocation FUR_GOLEM =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "fur_golem");
  public static final ResourceLocation ICE_ARMOR =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "ice_armor");
  public static final ResourceLocation QUETZAL_STAND =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "quetzal_stand");
  public static final ResourceLocation BIG_IRON_HOE =
      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "big_iron_hoe");

  public static void grantAdvancement(ServerPlayer player, ResourceLocation advancement) {
    Advancement adv = player.getServer().getAdvancements().getAdvancement(advancement);
    if (adv != null) {
      for (String criteria :
          player.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
        player.getAdvancements().award(adv, criteria);
      }
    }
  }
}
