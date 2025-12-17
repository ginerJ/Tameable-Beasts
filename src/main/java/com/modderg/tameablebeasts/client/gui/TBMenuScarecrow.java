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
import oshi.util.tuples.Pair;

public class TBMenuScarecrow extends TBMenu {
  public TBMenuScarecrow(int container_id, Inventory playerInventory, Entity tbAnimal) {
    super(
        (MenuType<?>) TBMenuRegistry.SCARECROW_MENU_CONTAINER.get(),
        container_id,
        playerInventory,
        tbAnimal);
  }

  public TBMenuScarecrow(int container_id, Inventory playerInventory, FriendlyByteBuf extraData) {
    this(
        container_id,
        playerInventory,
        Objects.requireNonNull(playerInventory.player.level().getEntity(extraData.readInt())));
  }

  @Override
  protected void setupSlots() {
    int a =
        this.addSpecialSlot(
            TBMenu.FIRST_SLOT_POS,
            TBMenu.SCYTHE_SLOT_TEXTURE,
            SoundEvents.ARMOR_EQUIP_IRON,
            (Item) TBItemRegistry.IRON_BIG_HOE.get());
    this.advancementsInfo.add(new Pair(new Pair(a, a), TBAdvancementRegistry.BIG_IRON_HOE));
  }
}
