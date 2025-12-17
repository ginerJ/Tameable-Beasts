package com.modderg.tameablebeasts.mixin;

import com.modderg.tameablebeasts.server.entity.ScarecrowAllayEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.Rabbit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Rabbit.class)
public abstract class RabbitScaredScarecrowMixin extends Mob {

  private RabbitScaredScarecrowMixin() {
    super(null, null);
  }

  @Inject(method = "registerGoals", at = @At("TAIL"))
  protected void addScarecrowAvoidGoal(CallbackInfo ci) {
    Rabbit rabbit = (Rabbit) (Object) this;
    this.goalSelector.addGoal(
        4,
        new AvoidEntityGoal<ScarecrowAllayEntity>(
            rabbit, ScarecrowAllayEntity.class, 8.0F, 2.2, 2.2));
  }
}
