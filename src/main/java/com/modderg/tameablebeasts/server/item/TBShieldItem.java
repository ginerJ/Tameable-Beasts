package com.modderg.tameablebeasts.server.item;

import java.util.Arrays;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.Item.Properties;
import org.jetbrains.annotations.NotNull;

public class TBShieldItem extends ShieldItem {
   Item[] repairItems;

   public TBShieldItem(Properties p_43089_, Item... repairTypes) {
      super(p_43089_);
      this.repairItems = repairTypes;
   }

   public TBShieldItem(Properties p_43089_, ItemStack... repairTypes) {
      super(p_43089_);
      this.repairItems = Arrays.stream(repairTypes).map(ItemStack::getItem).toArray(Item[]::new);
   }

   public boolean isValidRepairItem(@NotNull ItemStack shield, @NotNull ItemStack material) {
      return Arrays.stream(this.repairItems).anyMatch(item -> item == material.getItem()) || super.isValidRepairItem(shield, material);
   }
}
