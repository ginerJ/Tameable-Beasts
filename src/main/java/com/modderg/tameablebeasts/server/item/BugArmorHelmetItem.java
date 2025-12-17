package com.modderg.tameablebeasts.server.item;

import com.modderg.tameablebeasts.client.item.BugArmorHelmetRenderer;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;

public class BugArmorHelmetItem extends ArmorItem implements GeoItem {
  private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

  public BugArmorHelmetItem(ArmorMaterial p_40386_, Type p_266831_, Properties p_40388_) {
    super(p_40386_, p_266831_, p_40388_);
  }

  public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
    consumer.accept(
        new IClientItemExtensions() {
          private BugArmorHelmetRenderer renderer;

          @NotNull
          public HumanoidModel<?> getHumanoidArmorModel(
              LivingEntity livingEntity,
              ItemStack itemStack,
              EquipmentSlot equipmentSlot,
              HumanoidModel<?> original) {
            if (this.renderer == null) {
              this.renderer = new BugArmorHelmetRenderer();
            }

            this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
            return this.renderer;
          }
        });
  }

  public void registerControllers(ControllerRegistrar controllers) {}

  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return this.cache;
  }
}
