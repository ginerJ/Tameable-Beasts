package com.modderg.tameablebeasts.server.events;

import com.modderg.tameablebeasts.registry.TBAdvancementRegistry;
import com.modderg.tameablebeasts.registry.TBBlockRegistry;
import com.modderg.tameablebeasts.registry.TBEnchantmentRegistry;
import com.modderg.tameablebeasts.registry.TBEntityRegistry;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBPacketRegistry;
import com.modderg.tameablebeasts.server.config.ModCommonConfigs;
import com.modderg.tameablebeasts.server.entity.BeetleDrone;
import com.modderg.tameablebeasts.server.entity.FurGolemEntity;
import com.modderg.tameablebeasts.server.entity.ShinyBeetleEntity;
import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import com.modderg.tameablebeasts.server.packet.StoCEntityInvSyncPacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "tameablebeasts"
)
public class ServerForgeEvents {
   @SubscribeEvent
   public static void onEntityJoin(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof TBAnimal tbAnimal && tbAnimal.isTame()) {
         event.getLevel().getServer().execute(() -> {
            List<ItemStack> copy = new ArrayList<>();

            for (int i = 0; i < tbAnimal.getInventory().getSlots(); i++) {
               ItemStack stack = tbAnimal.getInventory().getStackInSlot(i);
               if (!stack.isEmpty()) {
                  copy.add(stack.copy());
               }
            }

            TBPacketRegistry.sendToAll(new StoCEntityInvSyncPacket(tbAnimal.getId(), copy));
         });
      }
   }

   @SubscribeEvent
   public static void onLivingHurt(LivingHurtEvent event) {
      LivingEntity player = event.getEntity();
      if (player != null && event.getSource().getEntity() instanceof LivingEntity attacker) {
         int var8 = 0;

         for (ItemStack weapon : player.getHandSlots()) {
            Item var7 = weapon.getItem();
            if (var7 instanceof ShieldItem) {
               ShieldItem shield = (ShieldItem)var7;
               if (player.getUseItem().is(shield)) {
                  var8 += EnchantmentHelper.getTagEnchantmentLevel((Enchantment)TBEnchantmentRegistry.SWARM_ENCHANTMENT.get(), weapon);
               }
            }
         }

         if (var8 == 0) {
            for (ItemStack armor : player.getArmorSlots()) {
               var8 += EnchantmentHelper.getTagEnchantmentLevel((Enchantment)TBEnchantmentRegistry.SWARM_ENCHANTMENT.get(), armor);
            }
         }

         for (int i = 0; i < var8; i++) {
            if (player.getRandom().nextInt(3) != 1) {
               ShinyBeetleEntity.spawnDroneWithTarget(player, attacker);
               ShinyBeetleEntity.spawnDroneWithTarget(player, attacker);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof AbstractIllager illager && event.getEntity().getRandom().nextInt(100) <= 5) {
         illager.spawnAtLocation((ItemLike)TBItemRegistry.PURPLE_ALLAY.get());
      }

      if (event.getEntity().getMobType().equals(MobType.ARTHROPOD)
         && !(event.getEntity() instanceof BeetleDrone)) {
         try {
            int dropChance = ModCommonConfigs.ARTHROPOD_TRIM_DROP_CHANCE.get();
            if (event.getEntity().getRandom().nextInt(100) <= dropChance) {
               event.getEntity().spawnAtLocation((ItemLike)TBItemRegistry.ARTHROPOD_SMITHING_TEMPLATE.get());
            }
         } catch (Exception e) {
            // Config not ready, use default drop chance of 5%
            if (event.getEntity().getRandom().nextInt(100) <= 5) {
               event.getEntity().spawnAtLocation((ItemLike)TBItemRegistry.ARTHROPOD_SMITHING_TEMPLATE.get());
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlace(EntityPlaceEvent event) {
      if (event.getEntity() != null) {
         Level level = event.getEntity().level();
         BlockState blockState = event.getPlacedBlock();
         BlockPos pos = event.getPos();
         if (blockState.is((Block)TBBlockRegistry.FUR_BLOCK.get())) {
            if (level.getBlockState(pos.below()).is((Block)TBBlockRegistry.FUR_BLOCK.get()) && level.getBlockState(pos.above()).is(Blocks.CARVED_PUMPKIN)) {
               level.destroyBlock(pos, false);
               level.destroyBlock(pos.above(), false);
               level.destroyBlock(pos.below(), false);
               summonGolem(level, event.getPos().below(), event);
            }

            if (level.getBlockState(pos.above()).is((Block)TBBlockRegistry.FUR_BLOCK.get())
               && level.getBlockState(pos.above().above()).is(Blocks.CARVED_PUMPKIN)) {
               level.destroyBlock(pos, false);
               level.destroyBlock(pos.above(2), false);
               level.destroyBlock(pos.above(), false);
               summonGolem(level, event.getPos(), event);
            }
         }

         if (blockState.is(Blocks.CARVED_PUMPKIN)
            && level.getBlockState(pos.below()).is((Block)TBBlockRegistry.FUR_BLOCK.get())
            && level.getBlockState(pos.below().below()).is((Block)TBBlockRegistry.FUR_BLOCK.get())) {
            level.destroyBlock(pos, false);
            level.destroyBlock(pos.below(), false);
            level.destroyBlock(pos.below(2), false);
            summonGolem(level, event.getPos().below(2), event);
         }
      }
   }

   public static void summonGolem(Level level, BlockPos pos, EntityPlaceEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         TBAdvancementRegistry.grantAdvancement(player, TBAdvancementRegistry.FUR_GOLEM);
      }

      FurGolemEntity golem = new FurGolemEntity((EntityType<? extends Animal>)TBEntityRegistry.FUR_GOLEM.get(), level);
      golem.setPos((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
      level.addFreshEntity(golem);
   }
}
