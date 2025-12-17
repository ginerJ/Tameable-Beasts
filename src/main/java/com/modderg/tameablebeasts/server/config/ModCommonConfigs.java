package com.modderg.tameablebeasts.server.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;

public class ModCommonConfigs {
  public static final Builder BUILDER = new Builder();
  public static final ForgeConfigSpec SPEC = BUILDER.build();
  public static final ConfigValue<Integer> ARGENTAVIS_SPAWN_HEIGHT =
      BUILDER.comment("Argentavis Spawn Height").define("Argentavis minimum spawn height:", 120);
  public static final ConfigValue<Integer> QUETZAL_SPAWN_HEIGHT =
      BUILDER.comment("Quetzal Spawn Height").define("Quetzal minimum spawn height:", 140);
  public static final ConfigValue<Integer> GRAPTERA_SPAWN_HEIGHT =
      BUILDER.comment("Graptera Spawn Height").define("Graptera minimum spawn height:", 100);
  public static final ConfigValue<Integer> MIN_IRON_TRANSFORMS_GROUND_BEETLE =
      BUILDER
          .comment("Raw Iron to Transform Ground Beetle to Metal Beetle")
          .define("Minimum amount of Raw Iron that transforms Ground Beetle:", 64);
  public static final ConfigValue<Integer> ARTHROPOD_TRIM_DROP_CHANCE =
      BUILDER
          .comment("Arthropod Trim Drop Chance")
          .define(
              "Chance (over 100) all arthropods have of dropping Arthropod Upgrade Smithing Template upon defeat:",
              2);
  public static final ConfigValue<Integer> GO_BAD_TIMER =
      BUILDER.comment("Egg Go Bad Timer").define("Seconds Eggs Take To Go Bad In The Cold:", 300);
  public static final ConfigValue<Integer> HATCH_TIMER =
      BUILDER.comment("Egg Hatching Timer").define("Seconds Eggs Take To Mature And Hatch:", 24000);

  static {
    BUILDER.push("Tameable Beasts Configs");
    TBMobConfigs.registerCommonMobsConfigs(BUILDER);
    BUILDER.pop();
  }
}
