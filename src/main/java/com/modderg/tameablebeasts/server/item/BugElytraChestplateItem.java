package com.modderg.tameablebeasts.server.item;

import com.modderg.tameablebeasts.client.item.BugElytraChestplateRenderer;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class BugElytraChestplateItem extends ArmorItem implements GeoItem {
  private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
  boolean isFlying = false;

  public BugElytraChestplateItem(ArmorMaterial p_40386_, Type p_266831_, Properties p_40388_) {
    super(p_40386_, p_266831_, p_40388_);
  }

  public static boolean isFlyEnabled(ItemStack p_41141_) {
    return p_41141_.getDamageValue() < p_41141_.getMaxDamage() - 1;
  }

  @Override
  @SuppressWarnings("removal")
  public void onArmorTick(ItemStack stack, Level level, Player player) {
    this.isFlying = player.isFallFlying();
  }

  public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
    return isFlyEnabled(stack);
  }

  public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
    consumer.accept(
        new IClientItemExtensions() {
          private BugElytraChestplateRenderer renderer;

          @NotNull
          public HumanoidModel<?> getHumanoidArmorModel(
              LivingEntity livingEntity,
              ItemStack itemStack,
              EquipmentSlot equipmentSlot,
              HumanoidModel<?> original) {
            if (this.renderer == null) {
              this.renderer = new BugElytraChestplateRenderer();
            }

            this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
            return this.renderer;
          }
        });
  }

  public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
    if (!entity.level().isClientSide) {
      int nextFlightTick = flightTicks + 1;
      if (nextFlightTick % 10 == 0) {
        if (nextFlightTick % 20 == 0) {
          stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(EquipmentSlot.CHEST));
        }

        entity.gameEvent(GameEvent.ELYTRA_GLIDE);
      }
    } else {
      entity
          .level()
          .addParticle(
              ParticleTypes.GLOW,
              entity.getRandomX(0.6),
              entity.getRandomY(),
              entity.getRandomZ(0.6),
              0.0,
              0.0,
              0.0);
    }

    return true;
  }

  public void registerControllers(ControllerRegistrar controllers) {
    controllers.add(new AnimationController[] {this.elytraController(this)});
  }

  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return this.cache;
  }

  public AnimationController<BugElytraChestplateItem> elytraController(
      BugElytraChestplateItem item) {
    return new AnimationController(
        item,
        "movement",
        15,
        event -> {
          if (item.isFlying) {
            event.getController().setAnimation(RawAnimation.begin().then("flying", LoopType.LOOP));
          } else {
            event.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
          }

          return PlayState.CONTINUE;
        });
  }
}
