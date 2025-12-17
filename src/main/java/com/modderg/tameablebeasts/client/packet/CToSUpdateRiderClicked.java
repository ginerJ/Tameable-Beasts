package com.modderg.tameablebeasts.client.packet;

import com.modderg.tameablebeasts.server.entity.GrapteranodonEntity;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class CToSUpdateRiderClicked {
  private final int uuid;

  public CToSUpdateRiderClicked(int uuid) {
    this.uuid = uuid;
  }

  public CToSUpdateRiderClicked(FriendlyByteBuf buffer) {
    this(buffer.readInt());
  }

  public void encode(FriendlyByteBuf buffer) {
    buffer.writeInt(this.uuid);
  }

  public void handle(Supplier<Context> context) {
    context
        .get()
        .enqueueWork(
            () -> {
              if (context.get().getSender().level().getEntity(this.uuid)
                  instanceof GrapteranodonEntity graptera) {
                graptera.tryGrabbing();
              }
            });
  }
}
