package com.modderg.tameablebeasts.client.gui;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TBAdvancementUtils {
  public static final DeferredRegister<Item> TB_ADVANCEMENT_SPRITES =
      DeferredRegister.create(ForgeRegistries.ITEMS, "tameablebeasts");
  public static final RegistryObject<Item> TAMEABLEBEASTS =
      TB_ADVANCEMENT_SPRITES.register("tameablebeasts", () -> new Item(new Properties()));
}
