package com.modderg.tameablebeasts.registry;

import com.modderg.tameablebeasts.server.block.EggBlockEntity;
import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TBBlockEntityRegistry {
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "tameablebeasts");
  public static final RegistryObject<BlockEntityType<EggBlockEntity<TBAnimal>>> EGG_BLOCK_ENTITY =
      BLOCK_ENTITIES.register(
          "egg_block_entity",
          () ->
              Builder.of(
                      EggBlockEntity::new,
                      new Block[] {
                        (Block) TBBlockRegistry.QUETZAL_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.CHIKOTE_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.ROLY_POLY_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.FLYING_BEETLE_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.GROUND_BEETLE_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.GRASSHOPPER_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.PENGUIN_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.CRESTED_GECKO_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.ARGENTAVIS_EGG_BLOCK.get(),
                        (Block) TBBlockRegistry.GRAPTERANODON_EGG_BLOCK.get()
                      })
                  .build(null));

  public static void register(IEventBus eventBus) {
    BLOCK_ENTITIES.register(eventBus);
  }
}
