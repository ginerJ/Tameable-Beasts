package com.modderg.tameablebeasts.client.gui;

import com.modderg.tameablebeasts.registry.TBAdvancementRegistry;
import com.modderg.tameablebeasts.registry.TBMenuRegistry;
import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import org.jetbrains.annotations.NotNull;
import oshi.util.tuples.Pair;

public class TBMenu extends AbstractContainerMenu {
  protected final TBAnimal tbAnimal;
  protected int chestSlot = -1;
  boolean hadChest = false;
  protected List<Pair<Pair<Integer, Integer>, ResourceLocation>> advancementsInfo =
      new ArrayList<>();
  public List<Pair<Pair<Integer, Integer>, Pair<Integer, Integer>>> specialSlots =
      new ArrayList<>();
  protected static final Pair<Integer, Integer> FIRST_SLOT_POS = new Pair(7, 17);
  protected static final Pair<Integer, Integer> SECOND_SLOT_POS = new Pair(7, 35);
  protected static final Pair<Integer, Integer> THIRD_SLOT_POS = new Pair(7, 53);
  protected static final Pair<Integer, Integer> FOURTH_SLOT_POS = new Pair(79, 17);
  protected static final Pair<Integer, Integer> FIFTH_SLOT_POS = new Pair(79, 35);
  protected static final Pair<Integer, Integer> SIXTH_SLOT_POS = new Pair(79, 53);
  protected static final Pair<Integer, Integer> CHEST_SLOT_TEXTURE = new Pair(0, 220);
  protected static final Pair<Integer, Integer> SADDLE_SLOT_TEXTURE = new Pair(18, 220);
  protected static final Pair<Integer, Integer> STAND_SLOT_TEXTURE = new Pair(36, 220);
  protected static final Pair<Integer, Integer> ICE_HELMET_SLOT_TEXTURE = new Pair(54, 220);
  protected static final Pair<Integer, Integer> ICE_CHESTPLATE_SLOT_TEXTURE = new Pair(72, 220);
  protected static final Pair<Integer, Integer> POPSICLE_SLOT_TEXTURE = new Pair(90, 220);
  protected static final Pair<Integer, Integer> SCYTHE_SLOT_TEXTURE = new Pair(108, 220);

  public TBMenu(
      MenuType<?> menuType, int container_id, Inventory playerInventory, Entity tbAnimal) {
    super(menuType, container_id);
    this.tbAnimal = (TBAnimal) tbAnimal;
    this.setupSlots();
    this.createPlayerHotBar(playerInventory);
    this.createPlayerInventory(playerInventory);
    this.checkAdvancementsAndChests();
  }

  public TBMenu(int container_id, Inventory playerInventory, FriendlyByteBuf extraData) {
    this(
        (MenuType<?>) TBMenuRegistry.TBMOB_MENU_CONTAINER.get(),
        container_id,
        playerInventory,
        Objects.requireNonNull(playerInventory.player.level().getEntity(extraData.readInt())));
  }

  public TBMenu(int container_id, Inventory playerInventory, Entity tbAnimal) {
    this(
        (MenuType<?>) TBMenuRegistry.TBMOB_MENU_CONTAINER.get(),
        container_id,
        playerInventory,
        tbAnimal);
  }

  protected void setupSlots() {}

  protected void setupChestSlots() {
    this.tbAnimal
        .getCapability(ForgeCapabilities.ITEM_HANDLER)
        .ifPresent(
            inventory -> {
              for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 5; column++) {
                  this.addSlot(
                      new ToggeableSlot(
                          inventory, this.slots.size(), 80 + column * 18, 18 + row * 18));
                }
              }
            });
  }

  public void checkAdvancementsAndChests() {
    this.shouldToggleSlotsCheck();
    this.shouldTriggerAdvancementCheck();
  }

  public void shouldToggleSlotsCheck() {
    if (this.chestSlot != -1) {
      if (((Slot) this.slots.get(this.chestSlot)).getItem().is(Items.CHEST)) {
        if (!this.hadChest) {
          this.toggleChestSlots(true);
        }
      } else if (this.hadChest) {
        this.toggleChestSlots(false);
        this.dropChestContents();
      }
    }
  }

  public void shouldTriggerAdvancementCheck() {
    for (Pair<Pair<Integer, Integer>, ResourceLocation> advancementInfo : this.advancementsInfo) {
      Pair<Integer, Integer> range = (Pair<Integer, Integer>) advancementInfo.getA();
      ResourceLocation advancement = (ResourceLocation) advancementInfo.getB();
      boolean shouldGrant =
          IntStream.rangeClosed((Integer) range.getA(), (Integer) range.getB())
              .allMatch(
                  i -> {
                    if (this.getSlot(i) instanceof SpecialSlot slot
                        && slot.getItem().is(slot.matchingItem)) {
                      return true;
                    }

                    return false;
                  });
      if (shouldGrant && this.tbAnimal.getOwner() instanceof ServerPlayer sp) {
        TBAdvancementRegistry.grantAdvancement(sp, advancement);
      }
    }
  }

  protected void toggleChestSlots(boolean b) {
    for (int i = this.slots.size() - 15 - 36; i < this.slots.size(); i++) {
      if (this.slots.get(i) instanceof ToggeableSlot slot) {
        slot.toggle(b);
      }
    }

    this.hadChest = b;
  }

  public int addSpecialSlot(
      Pair<Integer, Integer> slotPos,
      Pair<Integer, Integer> slotType,
      SoundEvent soundEvent,
      Item matchingItem) {
    if (slotType == CHEST_SLOT_TEXTURE) {
      this.chestSlot = this.slots.size();
    }

    this.specialSlots.add(new Pair(slotPos, slotType));
    this.tbAnimal
        .getCapability(ForgeCapabilities.ITEM_HANDLER)
        .ifPresent(
            inventory ->
                this.addSlot(
                    new SpecialSlot(
                        inventory,
                        this.slots.size(),
                        (Integer) slotPos.getA() + 1,
                        (Integer) slotPos.getB() + 1,
                        this.tbAnimal,
                        soundEvent,
                        matchingItem)));
    return this.slots.size() - 1;
  }

  private void createPlayerHotBar(Inventory playerInventory) {
    for (int column = 0; column < 9; column++) {
      this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
    }
  }

  private void createPlayerInventory(Inventory playerInventory) {
    for (int row = 0; row < 3; row++) {
      for (int column = 0; column < 9; column++) {
        this.addSlot(
            new Slot(playerInventory, 9 + column + row * 9, 8 + column * 18, 84 + row * 18));
      }
    }
  }

  public TBAnimal getMob() {
    return this.tbAnimal;
  }

  private void dropChestContents() {
    for (int i = this.slots.size() - 15 - 36; i < this.slots.size(); i++) {
      if (this.slots.get(i) instanceof ToggeableSlot slot) {
        ItemEntity itemEntity =
            new ItemEntity(
                this.tbAnimal.level(),
                this.tbAnimal.getX(),
                this.tbAnimal.getY(),
                this.tbAnimal.getZ(),
                slot.remove(slot.getItem().getCount()));
        this.tbAnimal.level().addFreshEntity(itemEntity);
      }
    }
  }

  protected boolean moveItemStackTo(
      @NotNull ItemStack p_38904_, int p_38905_, int p_38906_, boolean p_38907_) {
    boolean toReturn = super.moveItemStackTo(p_38904_, p_38905_, p_38906_, p_38907_);
    this.checkAdvancementsAndChests();
    return toReturn;
  }

  public void clicked(
      int p_150400_, int p_150401_, @NotNull ClickType p_150402_, @NotNull Player p_150403_) {
    super.clicked(p_150400_, p_150401_, p_150402_, p_150403_);
    this.checkAdvancementsAndChests();
  }

  public boolean stillValid(@NotNull Player playerIn) {
    return this.tbAnimal.isAlive();
  }

  @NotNull
  public ItemStack quickMoveStack(@NotNull Player player, int index) {
    Slot slot = (Slot) this.slots.get(index);
    if (slot != null && slot.hasItem()) {
      ItemStack stack = slot.getItem();
      ItemStack copy = stack.copy();
      SpecialSlot special = slot instanceof SpecialSlot s ? s : null;
      boolean wasSpecialMatch = special != null && stack.is(special.matchingItem);
      int containerEnd = this.slots.size() - 36;
      int invEnd = containerEnd + 27;
      int hotEnd = invEnd + 9;
      boolean moved;
      if (index < containerEnd) {
        moved =
            this.moveItemStackTo(stack, containerEnd, invEnd, false)
                || this.moveItemStackTo(stack, invEnd, hotEnd, false);
      } else if (index < invEnd) {
        moved =
            this.moveItemStackTo(stack, 0, containerEnd, false)
                || this.moveItemStackTo(stack, invEnd, hotEnd, false);
      } else {
        moved =
            this.moveItemStackTo(stack, 0, containerEnd, false)
                || this.moveItemStackTo(stack, containerEnd, invEnd, false);
      }

      if (!moved) {
        return ItemStack.EMPTY;
      } else {
        if (stack.isEmpty()) {
          slot.set(ItemStack.EMPTY);
        } else {
          slot.setChanged();
        }

        slot.onTake(player, stack);
        if (wasSpecialMatch && stack.isEmpty()) {
          this.tbAnimal.playSound(special.soundEvent);
        }

        return copy;
      }
    } else {
      return ItemStack.EMPTY;
    }
  }
}
