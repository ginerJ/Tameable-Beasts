package com.modderg.tameablebeasts.registry;

import com.modderg.tameablebeasts.server.enchantment.StingEnchantment;
import com.modderg.tameablebeasts.server.enchantment.SwarmEnchantment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantment.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TBEnchantmentRegistry {
  public static final DeferredRegister<Enchantment> ENCHANTMENTS =
      DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, "tameablebeasts");
  public static RegistryObject<Enchantment> SWARM_ENCHANTMENT =
      ENCHANTMENTS.register(
          "swarm",
          () ->
              new SwarmEnchantment(
                  Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.MAINHAND));
  public static RegistryObject<Enchantment> STING_ENCHANTMENT =
      ENCHANTMENTS.register(
          "sting",
          () ->
              new StingEnchantment(
                  Rarity.RARE, EnchantmentCategory.WEAPON, EquipmentSlot.MAINHAND));

  public static void register(IEventBus eventBus) {
    ENCHANTMENTS.register(eventBus);
  }
}
