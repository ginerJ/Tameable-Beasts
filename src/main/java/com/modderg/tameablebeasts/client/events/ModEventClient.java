package com.modderg.tameablebeasts.client.events;

import com.modderg.tameablebeasts.client.block.EggBlockRender;
import com.modderg.tameablebeasts.client.entity.renderer.ArgentavisRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.BeetleDroneRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.ChikoteRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.CrestedGeckoRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.FurGolemRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.GiantGrasshopperRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.GrapteraRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.GroundBeetleRender;
import com.modderg.tameablebeasts.client.entity.renderer.PenguinRendererer;
import com.modderg.tameablebeasts.client.entity.renderer.QuetzalcoatlusRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.RacoonRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.RolyPolyRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.ScarecrowAllayRenderer;
import com.modderg.tameablebeasts.client.entity.renderer.ShinyBeetleRenderer;
import com.modderg.tameablebeasts.client.gui.TBInventoryScreen;
import com.modderg.tameablebeasts.client.particles.TameableParticles;
import com.modderg.tameablebeasts.client.particles.custom.CitrineParticles;
import com.modderg.tameablebeasts.client.projectile.TameArrowRenderer;
import com.modderg.tameablebeasts.registry.TBBlockEntityRegistry;
import com.modderg.tameablebeasts.registry.TBEntityRegistry;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBMenuRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(
    modid = "tameablebeasts",
    bus = Bus.MOD,
    value = {Dist.CLIENT})
public class ModEventClient {
  @SubscribeEvent
  public static void registerEntityRenders(RegisterRenderers event) {
    event.registerEntityRenderer((EntityType) TBEntityRegistry.RACOON.get(), RacoonRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.PENGUIN.get(), PenguinRendererer::new);
    event.registerEntityRenderer((EntityType) TBEntityRegistry.CHIKOTE.get(), ChikoteRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.SCARECROW_ALLAY.get(), ScarecrowAllayRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.FLYING_BEETLE.get(), ShinyBeetleRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.BEETLE_DRONE.get(), BeetleDroneRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.QUETZALCOATLUS.get(), QuetzalcoatlusRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.GIANT_GRASSHOPPER.get(), GiantGrasshopperRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.GROUND_BEETLE.get(), GroundBeetleRender::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.GIANT_ROLY_POLY.get(), RolyPolyRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.FUR_GOLEM.get(), FurGolemRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.CRESTED_GECKO.get(), CrestedGeckoRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.ARGENTAVIS.get(), ArgentavisRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.GRAPTERANODON.get(), GrapteraRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.BIRD_BAIT_ARROW.get(), TameArrowRenderer::new);
    event.registerEntityRenderer(
        (EntityType) TBEntityRegistry.PTERA_MEAL_ARROW.get(), TameArrowRenderer::new);
    event.registerBlockEntityRenderer(
        (BlockEntityType) TBBlockEntityRegistry.EGG_BLOCK_ENTITY.get(), EggBlockRender::new);
  }

  @SubscribeEvent
  public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
    Minecraft.getInstance()
        .particleEngine
        .register(
            (ParticleType) TameableParticles.SHINE_PARTICLES.get(), CitrineParticles.Provider::new);
  }

  @SubscribeEvent
  public static void registerEntityRenders(FMLClientSetupEvent event) {
    event.enqueueWork(
        () -> {
          MenuScreens.register(
              (MenuType) TBMenuRegistry.TBMOB_MENU_CONTAINER.get(), TBInventoryScreen::new);
          MenuScreens.register(
              (MenuType) TBMenuRegistry.PENGUIN_MENU_CONTAINER.get(), TBInventoryScreen::new);
          MenuScreens.register(
              (MenuType) TBMenuRegistry.JUST_SADDLE_MENU_CONTAINER.get(), TBInventoryScreen::new);
          MenuScreens.register(
              (MenuType) TBMenuRegistry.SCARECROW_MENU_CONTAINER.get(), TBInventoryScreen::new);
          MenuScreens.register(
              (MenuType) TBMenuRegistry.QUETZAL_MENU_CONTAINER.get(), TBInventoryScreen::new);
          MenuScreens.register(
              (MenuType) TBMenuRegistry.GRASSHOPPER_MENU_CONTAINER.get(), TBInventoryScreen::new);
          ItemProperties.register(
              (Item) TBItemRegistry.IRON_SHIELD.get(),
              ResourceLocation.withDefaultNamespace("blocking"),
              (stack, level, entity, seed) ->
                  entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                      ? 1.0F
                      : 0.0F);
          ItemProperties.register(
              (Item) TBItemRegistry.BEETLE_SHIELD.get(),
              ResourceLocation.withDefaultNamespace("blocking"),
              (stack, level, entity, seed) ->
                  entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                      ? 1.0F
                      : 0.0F);
        });
  }
}
