package com.modderg.tameablebeasts.server.packet;

import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class StoCLoveEggPacket {
   private final BlockPos targetPos;

   public StoCLoveEggPacket(BlockPos targetPos) {
      this.targetPos = targetPos;
   }

   public StoCLoveEggPacket(FriendlyByteBuf buffer) {
      this(buffer.readBlockPos());
   }

   public void encode(FriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.targetPos);
   }

   public void handle(Supplier<Context> context) {
      context.get()
         .enqueueWork(
            () -> {
               if (this.targetPos != null) {
                  Random random = new Random();

                  for (int i = 0; i < 7; i++) {
                     double d0 = random.nextGaussian() * 0.02;
                     double d1 = random.nextGaussian() * 0.02;
                     double d2 = random.nextGaussian() * 0.02;
                     Minecraft.getInstance()
                        .level
                        .addParticle(
                           ParticleTypes.HEART,
                           (double)this.targetPos.getX() + random.nextDouble(),
                           (double)this.targetPos.getY() + 0.5 + random.nextDouble(),
                           (double)this.targetPos.getZ() + random.nextDouble(),
                           d0,
                           d1,
                           d2
                        );
                  }
               }
            }
         );
   }
}
