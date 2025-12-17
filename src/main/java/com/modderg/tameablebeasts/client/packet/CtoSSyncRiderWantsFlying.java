package com.modderg.tameablebeasts.client.packet;

import com.modderg.tameablebeasts.server.entity.abstracts.FlyingRideableTBAnimal;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class CtoSSyncRiderWantsFlying {
  private final int id;
  private final boolean flying;

  public CtoSSyncRiderWantsFlying(int id, boolean flying) {
    this.id = id;
    this.flying = flying;
  }

  public CtoSSyncRiderWantsFlying(FriendlyByteBuf buffer) {
    this(buffer.readInt(), buffer.readBoolean());
  }

  public void encode(FriendlyByteBuf buffer) {
    buffer.writeInt(this.id);
    buffer.writeBoolean(this.flying);
  }

  public void handle(Supplier<Context> context) {
    context
        .get()
        .enqueueWork(
            () ->
                ((FlyingRideableTBAnimal) context.get().getSender().level().getEntity(this.id))
                    .setRiderWantsFlying(this.flying));
  }
}
