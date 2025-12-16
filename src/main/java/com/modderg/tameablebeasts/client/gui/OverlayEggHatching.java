package com.modderg.tameablebeasts.client.gui;

import com.modderg.tameablebeasts.server.block.EggBlockEntity;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "tameablebeasts",
   bus = Bus.MOD,
   value = {Dist.CLIENT}
)
public class OverlayEggHatching {
   private static final ResourceLocation HATCH_MENU = ResourceLocation.fromNamespaceAndPath("tameablebeasts", "textures/gui/hatch_gui.png");
   public static IGuiOverlay HATCH_OVERLAY = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
      if (Minecraft.getInstance().screen == null
         && Minecraft.getInstance().cameraEntity instanceof Player player
         && Minecraft.getInstance().hitResult instanceof BlockHitResult blockHitResult
         && player.level().getBlockEntity(blockHitResult.getBlockPos()) instanceof EggBlockEntity eggBlockEntity) {
         renderHatchingData(guiGraphics, eggBlockEntity);
      }
   };

   @SubscribeEvent
   public static void registerEntityRenders(RegisterGuiOverlaysEvent event) {
      event.registerAboveAll("hatch", HATCH_OVERLAY);
   }

   private static void renderHatchingData(GuiGraphics guiGraphics, EggBlockEntity eggBlockEntity) {
      Minecraft minecraft = Minecraft.getInstance();
      Window window = minecraft.getWindow();

      // Get owner name from the egg block entity (synced from server)
      String ownerName = "Owned by: ";
      String ownerNameFromServer = eggBlockEntity.getOwnerName();

      if (ownerNameFromServer != null && !ownerNameFromServer.isEmpty()) {
         // Use the name synced from the server
         ownerName += ownerNameFromServer;
      } else {
         ownerName += "None";
      }

      int x = window.getGuiScaledWidth() / 2 + 20;
      int y = window.getGuiScaledHeight() / 2 - 34;
      boolean isWarm = eggBlockEntity.isWarm();
      boolean goneBad = eggBlockEntity.goBadTimer <= 0;
      guiGraphics.blit(HATCH_MENU, x, y, 0.0F, 0.0F, 121, 68, 121, 68);
      guiGraphics.drawString(Minecraft.getInstance().font, eggBlockEntity.getCleanSpecies().replace("_", " "), x + 5, y + 5, 0, false);
      guiGraphics.drawString(Minecraft.getInstance().font, ownerName, x + 5, y + 15, 0, false);
      guiGraphics.drawString(Minecraft.getInstance().font, "Status: ", x + 5, y + 25, 0, false);
      guiGraphics.drawString(
         Minecraft.getInstance().font,
         goneBad ? "Gone Bad" : (isWarm ? "Warm" : "Cold"),
         x + 40,
         y + 25,
         goneBad ? 10009379 : (isWarm ? 15957538 : 3592956),
         false
      );

      // Draw hatch progress bar
      int hatchTimer = eggBlockEntity.hatchTimer;
      int maxHatchTime = 6000; // Default max hatch time (5 minutes at 20 ticks/sec)

      // Calculate progress (0.0 to 1.0)
      float progress = 1.0f - Math.max(0, Math.min(hatchTimer, maxHatchTime)) / (float)maxHatchTime;

      // Draw progress bar background
      int barX = x + 5;
      int barY = y + 38;
      int barWidth = 110;
      int barHeight = 8;

      // Background (dark gray)
      guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF333333);

      // Progress fill (color changes based on progress)
      int fillWidth = (int)(barWidth * progress);
      int barColor;
      if (progress < 0.33f) {
         barColor = 0xFF5555FF; // Blue for early stage
      } else if (progress < 0.66f) {
         barColor = 0xFFFFAA00; // Orange for mid stage
      } else {
         barColor = 0xFF55FF55; // Green for almost ready
      }
      guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, barColor);

      // Draw border
      guiGraphics.fill(barX, barY, barX + barWidth, barY + 1, 0xFF000000); // Top
      guiGraphics.fill(barX, barY + barHeight - 1, barX + barWidth, barY + barHeight, 0xFF000000); // Bottom
      guiGraphics.fill(barX, barY, barX + 1, barY + barHeight, 0xFF000000); // Left
      guiGraphics.fill(barX + barWidth - 1, barY, barX + barWidth, barY + barHeight, 0xFF000000); // Right

      // Draw time remaining text
      int secondsRemaining = Math.max(0, hatchTimer / 20);
      int minutes = secondsRemaining / 60;
      int seconds = secondsRemaining % 60;
      String timeText = String.format("Hatching: %d:%02d", minutes, seconds);
      guiGraphics.drawString(Minecraft.getInstance().font, timeText, x + 5, y + 50, 0xFFFFFFFF, false);
   }
}
