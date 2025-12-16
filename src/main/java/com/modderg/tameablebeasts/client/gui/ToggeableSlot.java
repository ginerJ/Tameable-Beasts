package com.modderg.tameablebeasts.client.gui;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

class ToggeableSlot extends SlotItemHandler {
   boolean isToggled = false;

   public ToggeableSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
      super(itemHandler, index, xPosition, yPosition);
   }

   public void toggle(boolean b) {
      this.isToggled = b;
   }

   public boolean isActive() {
      return this.isToggled;
   }
}
