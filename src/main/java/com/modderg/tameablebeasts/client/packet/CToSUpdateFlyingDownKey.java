package com.modderg.tameablebeasts.client.packet;

import com.modderg.tameablebeasts.server.entity.abstracts.FlyingRideableTBAnimal;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class CToSUpdateFlyingDownKey {
  private final int uuid;
  private final boolean value;

  public CToSUpdateFlyingDownKey(int uuid, boolean value) {
    this.uuid = uuid;
    this.value = value;
  }

  public CToSUpdateFlyingDownKey(FriendlyByteBuf buffer) {
    this(buffer.readInt(), buffer.readBoolean());
  }

  public void encode(FriendlyByteBuf buffer) {
    buffer.writeInt(this.uuid);
    buffer.writeBoolean(this.value);
  }

  public void handle(Supplier<Context> context) {
    context
        .get()
        .enqueueWork(
            () -> {
              if (context.get().getSender().level().getEntity(this.uuid)
                  instanceof FlyingRideableTBAnimal animal) {
                animal.downInput = this.value;
              }
            });
  }
}
