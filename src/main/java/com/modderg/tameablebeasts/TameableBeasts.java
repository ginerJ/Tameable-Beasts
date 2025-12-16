package com.modderg.tameablebeasts;

import com.modderg.tameablebeasts.client.ModClientConfigs;
import com.modderg.tameablebeasts.client.gui.TBAdvancementUtils;
import com.modderg.tameablebeasts.client.particles.TameableParticles;
import com.modderg.tameablebeasts.registry.TBBlockEntityRegistry;
import com.modderg.tameablebeasts.registry.TBBlockRegistry;
import com.modderg.tameablebeasts.registry.TBEnchantmentRegistry;
import com.modderg.tameablebeasts.registry.TBEntityRegistry;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBMenuRegistry;
import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBPacketRegistry;
import com.modderg.tameablebeasts.registry.TBSoundRegistry;
import com.modderg.tameablebeasts.server.config.ModCommonConfigs;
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
import com.modderg.tameablebeasts.server.item.TBCreativeTab;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;
import software.bernie.geckolib.GeckoLib;
import software.bernie.geckolib.core.molang.LazyVariable;
import software.bernie.geckolib.core.molang.MolangParser;

@Mod("tameablebeasts")
public class TameableBeasts {
   public static final String MOD_ID = "tameablebeasts";

   public TameableBeasts(FMLJavaModLoadingContext context) {
      IEventBus bus = context.getModEventBus();
      bus.addListener(this::setup);
      bus.addListener(this::setAttributes);
      TBItemRegistry.TB_ITEMS.register(bus);
      TBAdvancementUtils.TB_ADVANCEMENT_SPRITES.register(bus);
      TBMenuRegistry.MENUS.register(bus);
      TBEnchantmentRegistry.ENCHANTMENTS.register(bus);
      bus.addListener(this::addCreativeTab);
      TBCreativeTab.TAMEABLE_TABS.register(bus);
      TBBlockRegistry.TB_BLOCKS.register(bus);
      TBBlockEntityRegistry.register(bus);
      TBPOITypesRegistry.POI_TYPES.register(bus);
      GeckoLib.initialize();
      TBEntityRegistry.ENTITY_TYPES.register(bus);
      TBEntityRegistry.init();
      TBSoundRegistry.SOUNDS.register(bus);
      TameableParticles.PARTICLE_TYPES.register(bus);
      this.registerConfigs();
      MolangParser.INSTANCE.register(new LazyVariable("query.head_x", 0.0));
      MolangParser.INSTANCE.register(new LazyVariable("query.head_y", 0.0));
      MinecraftForge.EVENT_BUS.register(this);
   }

   @SuppressWarnings("removal")
   private void registerConfigs() {
      ModLoadingContext.get().registerConfig(Type.CLIENT, ModClientConfigs.SPEC, "tameable-beasts-client.toml");
      ModLoadingContext.get().registerConfig(Type.COMMON, ModCommonConfigs.SPEC, "tameable-beasts-common.toml");
   }

   private void setup(FMLCommonSetupEvent event) {
      event.enqueueWork(TBPacketRegistry::register);
      event.enqueueWork(
         () -> {
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.RACOON.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING,
               RacoonEntity::checkRacoonSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.PENGUIN.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               PenguinEntity::checkPenguinSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.CHIKOTE.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               ChikoteEntity::checkChikoteSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.SCARECROW_ALLAY.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               Animal::checkAnimalSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.FLYING_BEETLE.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               ShinyBeetleEntity::checkFlyingBeetleSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.BEETLE_DRONE.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               Animal::checkAnimalSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.QUETZALCOATLUS.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               QuetzalcoatlusEntity::checkQuetzalSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.GIANT_GRASSHOPPER.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               GrasshopperEntity::checkGrasshopperSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.GROUND_BEETLE.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               GroundBeetleEntity::checkGroundBeetleSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.GIANT_ROLY_POLY.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               RolyPolyEntity::checkRolyPolySpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.CRESTED_GECKO.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               CrestedGeckoEntity::checkCrestedGeckoSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.FUR_GOLEM.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               Animal::checkAnimalSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.ARGENTAVIS.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               ArgentavisEntity::checkArgentavisSpawnRules
            );
            SpawnPlacements.register(
               (EntityType)TBEntityRegistry.GRAPTERANODON.get(),
               net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
               Types.MOTION_BLOCKING_NO_LEAVES,
               GrapteranodonEntity::checkGrapteraSpawnRules
            );
         }
      );
   }

   private void setAttributes(EntityAttributeCreationEvent event) {
      event.put((EntityType)TBEntityRegistry.RACOON.get(), RacoonEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.PENGUIN.get(), PenguinEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.CHIKOTE.get(), ChikoteEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.SCARECROW_ALLAY.get(), ScarecrowAllayEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.FLYING_BEETLE.get(), ShinyBeetleEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.BEETLE_DRONE.get(), BeetleDrone.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.QUETZALCOATLUS.get(), QuetzalcoatlusEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.GIANT_GRASSHOPPER.get(), GrasshopperEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.GROUND_BEETLE.get(), GroundBeetleEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.GIANT_ROLY_POLY.get(), RolyPolyEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.FUR_GOLEM.get(), FurGolemEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.CRESTED_GECKO.get(), CrestedGeckoEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.ARGENTAVIS.get(), ArgentavisEntity.setCustomAttributes().build());
      event.put((EntityType)TBEntityRegistry.GRAPTERANODON.get(), GrapteranodonEntity.setCustomAttributes().build());
   }

   private void addCreativeTab(BuildCreativeModeTabContentsEvent event) {
      if (event.getTab() == TBCreativeTab.TAMEABLE_TAB.get()) {
         for (RegistryObject<Item> registryItem : TBItemRegistry.TB_ITEMS.getEntries()) {
            event.accept(registryItem);
         }
      }
   }
}
