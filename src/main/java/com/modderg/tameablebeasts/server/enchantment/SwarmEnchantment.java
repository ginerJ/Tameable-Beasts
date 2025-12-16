package com.modderg.tameablebeasts.server.enchantment;

import com.modderg.tameablebeasts.registry.TBTagRegistry;
import com.modderg.tameablebeasts.server.entity.ShinyBeetleEntity;
import java.util.stream.IntStream;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment.Rarity;
import org.jetbrains.annotations.NotNull;

public class SwarmEnchantment extends Enchantment {
   public SwarmEnchantment(Rarity p_44676_, EnchantmentCategory p_44677_, EquipmentSlot... p_44678_) {
      super(p_44676_, p_44677_, p_44678_);
   }

   public void doPostAttack(@NotNull LivingEntity attacker, @NotNull Entity target, int level) {
      if (target instanceof LivingEntity livingTarget && attacker instanceof Player player) {
         ItemStack weapon = player.getMainHandItem();
         int enchantmentLevel = EnchantmentHelper.getTagEnchantmentLevel(this, weapon);
         if (enchantmentLevel > 0 && player.getAttackStrengthScale(0.5F) >= 1.0F) {
            IntStream.range(0, enchantmentLevel).forEach(i -> ShinyBeetleEntity.spawnDroneWithTarget(attacker, livingTarget));
         }

         super.doPostAttack(attacker, target, level);
         return;
      }
   }

   public boolean canApplyAtEnchantingTable(ItemStack item) {
      return item.is(TBTagRegistry.Items.ENCHANTABLE_SWARM);
   }

   public boolean canEnchant(@NotNull ItemStack item) {
      return item.is(TBTagRegistry.Items.ENCHANTABLE_SWARM);
   }

   public int getMaxLevel() {
      return 2;
   }
}
