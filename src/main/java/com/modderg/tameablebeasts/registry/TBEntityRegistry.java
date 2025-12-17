package com.modderg.tameablebeasts.registry;

import com.modderg.tameablebeasts.server.entity.ArgentavisEntity;
import com.modderg.tameablebeasts.server.entity.BeetleDrone;
import com.modderg.tameablebeasts.server.entity.ChikoteEntity;
import com.modderg.tameablebeasts.server.entity.CrestedGeckoEntity;
import com.modderg.tameablebeasts.server.entity.FurGolemEntity;
import com.modderg.tameablebeasts.server.entity.GrapteranodonEntity;
import com.modderg.tameablebeasts.server.entity.GrasshopperEntity;
import com.modderg.tameablebeasts.server.entity.GroundBeetleEntity;
import com.modderg.tameablebeasts.server.entity.PenguinEntity;
import com.modderg.tameablebeasts.server.entity.QuetzalcoatlusEntity;
import com.modderg.tameablebeasts.server.entity.RacoonEntity;
import com.modderg.tameablebeasts.server.entity.RolyPolyEntity;
import com.modderg.tameablebeasts.server.entity.ScarecrowAllayEntity;
import com.modderg.tameablebeasts.server.entity.ShinyBeetleEntity;
import com.modderg.tameablebeasts.server.projectiles.BirdBaitTameArrow;
import com.modderg.tameablebeasts.server.projectiles.PteraMealTameArrow;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TBEntityRegistry {
  public static Map<String, RegistryObject<EntityType<?>>> beastsMap;
  public static DeferredRegister<EntityType<?>> ENTITY_TYPES =
      DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "tameablebeasts");
  public static final RegistryObject<EntityType<RacoonEntity>> RACOON =
      ENTITY_TYPES.register(
          "tameable_racoon",
          () ->
              Builder.of(RacoonEntity::new, MobCategory.CREATURE)
                  .sized(0.75F, 0.75F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "tameable_racoon")
                          .toString()));
  public static final RegistryObject<EntityType<PenguinEntity>> PENGUIN =
      ENTITY_TYPES.register(
          "tameable_penguin",
          () ->
              Builder.of(PenguinEntity::new, MobCategory.CREATURE)
                  .sized(0.5F, 0.95F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "tameable_penguin")
                          .toString()));
  public static final RegistryObject<EntityType<ChikoteEntity>> CHIKOTE =
      ENTITY_TYPES.register(
          "tameable_chikote",
          () ->
              Builder.of(ChikoteEntity::new, MobCategory.CREATURE)
                  .sized(1.0F, 1.5F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "tameable_chikote")
                          .toString()));
  public static final RegistryObject<EntityType<ScarecrowAllayEntity>> SCARECROW_ALLAY =
      ENTITY_TYPES.register(
          "scarecrow_allay",
          () ->
              Builder.of(ScarecrowAllayEntity::new, MobCategory.CREATURE)
                  .sized(0.75F, 1.75F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "scarecrow_allay")
                          .toString()));
  public static final RegistryObject<EntityType<ShinyBeetleEntity>> FLYING_BEETLE =
      ENTITY_TYPES.register(
          "tameable_beetle",
          () ->
              Builder.of(ShinyBeetleEntity::new, MobCategory.CREATURE)
                  .sized(0.75F, 0.75F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "tameable_beetle")
                          .toString()));
  public static final RegistryObject<EntityType<BeetleDrone>> BEETLE_DRONE =
      ENTITY_TYPES.register(
          "beetle_drone",
          () ->
              Builder.of(BeetleDrone::new, MobCategory.CREATURE)
                  .sized(0.3F, 0.3F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "beetle_drone")
                          .toString()));
  public static final RegistryObject<EntityType<QuetzalcoatlusEntity>> QUETZALCOATLUS =
      ENTITY_TYPES.register(
          "quetzalcoatlus",
          () ->
              Builder.of(QuetzalcoatlusEntity::new, MobCategory.CREATURE)
                  .sized(1.0F, 1.6F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "quetzalcoatlus")
                          .toString()));
  public static final RegistryObject<EntityType<GrasshopperEntity>> GIANT_GRASSHOPPER =
      ENTITY_TYPES.register(
          "giant_grasshopper",
          () ->
              Builder.of(GrasshopperEntity::new, MobCategory.CREATURE)
                  .sized(1.0F, 1.0F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "giant_grasshopper")
                          .toString()));
  public static final RegistryObject<EntityType<GroundBeetleEntity>> GROUND_BEETLE =
      ENTITY_TYPES.register(
          "ground_beetle",
          () ->
              Builder.of(GroundBeetleEntity::new, MobCategory.CREATURE)
                  .sized(0.75F, 0.75F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "ground_beetle")
                          .toString()));
  public static final RegistryObject<EntityType<RolyPolyEntity>> GIANT_ROLY_POLY =
      ENTITY_TYPES.register(
          "giant_roly_poly",
          () ->
              Builder.of(RolyPolyEntity::new, MobCategory.CREATURE)
                  .sized(1.0F, 1.0F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "giant_roly_poly")
                          .toString()));
  public static final RegistryObject<EntityType<FurGolemEntity>> FUR_GOLEM =
      ENTITY_TYPES.register(
          "fur_golem",
          () ->
              Builder.of(FurGolemEntity::new, MobCategory.CREATURE)
                  .sized(0.9F, 1.65F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "fur_golem")
                          .toString()));
  public static final RegistryObject<EntityType<CrestedGeckoEntity>> CRESTED_GECKO =
      ENTITY_TYPES.register(
          "crested_gecko",
          () ->
              Builder.of(CrestedGeckoEntity::new, MobCategory.CREATURE)
                  .sized(1.5F, 0.75F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "crested_gecko")
                          .toString()));
  public static final RegistryObject<EntityType<ArgentavisEntity>> ARGENTAVIS =
      ENTITY_TYPES.register(
          "argentavis",
          () ->
              Builder.of(ArgentavisEntity::new, MobCategory.CREATURE)
                  .sized(1.0F, 1.3F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "argentavis")
                          .toString()));
  public static final RegistryObject<EntityType<GrapteranodonEntity>> GRAPTERANODON =
      ENTITY_TYPES.register(
          "graptera",
          () ->
              Builder.of(GrapteranodonEntity::new, MobCategory.CREATURE)
                  .sized(1.0F, 1.3F)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "graptera")
                          .toString()));
  public static final RegistryObject<EntityType<BirdBaitTameArrow>> BIRD_BAIT_ARROW =
      ENTITY_TYPES.register(
          "bird_bait_arrow",
          () ->
              Builder.<BirdBaitTameArrow>of(
                      (type, level) -> new BirdBaitTameArrow(type, level), MobCategory.MISC)
                  .sized(0.5F, 0.5F)
                  .clientTrackingRange(4)
                  .updateInterval(20)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "bird_bait_arrow")
                          .toString()));
  public static final RegistryObject<EntityType<PteraMealTameArrow>> PTERA_MEAL_ARROW =
      ENTITY_TYPES.register(
          "ptera_meal_arrow",
          () ->
              Builder.<PteraMealTameArrow>of(
                      (type, level) -> new PteraMealTameArrow(type, level), MobCategory.MISC)
                  .sized(0.5F, 0.5F)
                  .clientTrackingRange(4)
                  .updateInterval(20)
                  .build(
                      ResourceLocation.fromNamespaceAndPath("tameablebeasts", "ptera_meal_arrow")
                          .toString()));

  public static void init() {
    List<RegistryObject<EntityType<?>>> types = ENTITY_TYPES.getEntries().stream().toList();
    List<String> names = ENTITY_TYPES.getEntries().stream().map(e -> e.getId().getPath()).toList();
    beastsMap =
        IntStream.range(0, names.size()).boxed().collect(Collectors.toMap(names::get, types::get));
  }
}
