package com.modderg.tameablebeasts.server.entity.abstracts;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface TBRideable {
   default boolean hasSaddle() {
      return false;
   }

   default boolean hatBoostItem(Player player) {
      return false;
   }

   default float getRidingSpeedMultiplier() {
      if (this.getControllingPassenger() instanceof Player p && this.hatBoostItem(p)) {
         return 1.6F;
      }

      return 1.0F;
   }

   default void messageRiding(Player player) {
      // Only execute on client side
      if (player.level().isClientSide) {
         setClientOverlayMessage(this.getRidingMessage());
      }
   }

   @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
   private static void setClientOverlayMessage(String message) {
      Minecraft.getInstance().gui.setOverlayMessage(Component.literal(message), false);
   }

   default String getShiftKeyName() {
      KeyMapping key = Minecraft.getInstance().options.keyShift;
      return key.getTranslatedKeyMessage().getString();
   }

   default String getJumpKeyName() {
      KeyMapping key = Minecraft.getInstance().options.keyJump;
      return key.getTranslatedKeyMessage().getString();
   }

   default String getCrouchKeyName() {
      KeyMapping key = Minecraft.getInstance().options.keySprint;
      return key.getTranslatedKeyMessage().getString();
   }

   default String getRidingMessage() {
      return "Press " + this.getShiftKeyName() + " to Dismount";
   }

   default float applyPotionEffectsToSpeed(double speed) {
      double baseSpeed = speed;
      if (this.hasEffect(MobEffects.MOVEMENT_SPEED)) {
         int amplifier = this.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier();
         baseSpeed = speed * (1.0 + 0.2 * (double)(amplifier + 1));
      }

      if (this.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
         int amplifier = this.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier();
         baseSpeed *= 1.0 - 0.15 * (double)(amplifier + 1);
      }

      return (float)baseSpeed;
   }

   boolean hasEffect(MobEffect var1);

   MobEffectInstance getEffect(MobEffect var1);

   LivingEntity getControllingPassenger();

   Level level();

   double getX();

   double getY();

   double getZ();
}
