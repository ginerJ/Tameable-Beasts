package com.modderg.tameablebeasts.client.gui;

import com.modderg.tameablebeasts.registry.TBAdvancementRegistry;
import com.modderg.tameablebeasts.registry.TBItemRegistry;
import com.modderg.tameablebeasts.registry.TBMenuRegistry;
import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import oshi.util.tuples.Pair;

public class TBMenuQuetzal extends TBMenu {
  public TBMenuQuetzal(int container_id, Inventory playerInventory, Entity tbAnimal) {
    super(
        (MenuType<?>) TBMenuRegistry.QUETZAL_MENU_CONTAINER.get(),
        container_id,
        playerInventory,
        tbAnimal);
  }

  public TBMenuQuetzal(int container_id, Inventory playerInventory, FriendlyByteBuf extraData) {
    this(
        container_id,
        playerInventory,
        Objects.requireNonNull(playerInventory.player.level().getEntity(extraData.readInt())));
  }

  @Override
  protected void setupSlots() {
    this.addSpecialSlot(
        TBMenu.FIRST_SLOT_POS, TBMenu.SADDLE_SLOT_TEXTURE, SoundEvents.HORSE_SADDLE, Items.SADDLE);
    int a =
        this.addSpecialSlot(
            TBMenu.SECOND_SLOT_POS,
            TBMenu.STAND_SLOT_TEXTURE,
            SoundEvents.CAMEL_SADDLE,
            (Item) TBItemRegistry.QUETZAL_STAND.get());
    this.addSpecialSlot(
        TBMenu.THIRD_SLOT_POS, TBMenu.CHEST_SLOT_TEXTURE, SoundEvents.CHEST_CLOSE, Items.CHEST);
    this.advancementsInfo.add(new Pair(new Pair(a, a), TBAdvancementRegistry.QUETZAL_STAND));
    this.setupChestSlots();
  }
}
