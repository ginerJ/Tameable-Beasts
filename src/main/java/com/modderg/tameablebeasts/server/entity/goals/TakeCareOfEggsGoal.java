package com.modderg.tameablebeasts.server.entity.goals;

import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.registry.TBPacketRegistry;
import com.modderg.tameablebeasts.server.block.EggBlockEntity;
import com.modderg.tameablebeasts.server.entity.abstracts.FlyingTBAnimal;
import com.modderg.tameablebeasts.server.packet.StoCLoveEggPacket;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

public class TakeCareOfEggsGoal extends Goal {
  Animal mob;
  List<RegistryObject<PoiType>> targetEggs =
      List.of(
          TBPOITypesRegistry.CHIKOTE_POI,
          TBPOITypesRegistry.ARGENTAVIS_POI,
          TBPOITypesRegistry.GRASSHOPPER_POI,
          TBPOITypesRegistry.CRESTED_GECKO_POI,
          TBPOITypesRegistry.PENGUIN_POI,
          TBPOITypesRegistry.GRAPTERANODON_POI,
          TBPOITypesRegistry.FLYING_BEETLE_POI,
          TBPOITypesRegistry.GROUND_BEETLE_POI,
          TBPOITypesRegistry.QUETZAL_POI,
          TBPOITypesRegistry.ROLY_POLY_POI);
  int radius;
  BlockPos targetPos;
  int doScan;

  public TakeCareOfEggsGoal(Animal mob, int radius) {
    this.mob = mob;
    this.radius = radius;
    this.doScan = mob.getRandom().nextInt(40);
  }

  public TakeCareOfEggsGoal(Animal mob, int radius, RegistryObject<PoiType> specificEgg) {
    this(mob, radius);
    this.targetEggs = List.of(specificEgg);
  }

  public boolean canUse() {
    if (this.doScan-- <= 0) {
      this.targetPos = this.hasEggToTakeCareOff();
      this.doScan = this.mob.getRandom().nextInt(80);
    }

    if (this.mob instanceof TamableAnimal tamable && tamable.isOrderedToSit()) {
      return false;
    }

    return !this.mob.isAggressive() && this.targetPos != null;
  }

  public boolean canContinueToUse() {
    return this.targetPos != null
        && this.mob.level().getBlockEntity(this.targetPos) instanceof EggBlockEntity
        && (!(this.mob instanceof TamableAnimal tamable) || !tamable.isOrderedToSit());
  }

  public void stop() {
    this.targetPos = null;
  }

  public void tick() {
    this.mob.setMaxUpStep(1.5F);
    Level level = this.mob.level();
    if (this.mob.distanceToSqr(this.targetPos.getCenter()) < 4.0
        && level.getBlockEntity(this.targetPos) instanceof EggBlockEntity egg) {
      egg.goBadTimer = 3000;
      if (this.mob instanceof FlyingTBAnimal flyingTBAnimal) {
        flyingTBAnimal.setGoalsRequireFlying(false);
      }

      TBPacketRegistry.sendToAll(new StoCLoveEggPacket(this.targetPos));
      this.stop();
    } else {
      Vec3 center = this.targetPos.getCenter();
      double targetY = center.y + 1.5;
      this.mob.getNavigation().moveTo(center.x, targetY, center.z, 1.1F);
    }
  }

  private BlockPos hasEggToTakeCareOff() {
    Level level = this.mob.level();
    if (level instanceof ServerLevel serverLevel) {
      PoiManager poiManager = serverLevel.getPoiManager();

      for (RegistryObject<PoiType> poiT : this.targetEggs) {
        Optional<BlockPos> poiPos =
            poiManager.find(
                poiType -> poiType.is(poiT.getId()),
                pos -> {
                  if (level.getBlockEntity(pos) instanceof EggBlockEntity egg
                      && egg.goBadTimer < 2700
                      && egg.goBadTimer > 0) {
                    return true;
                  }

                  return false;
                },
                this.mob.blockPosition(),
                48,
                Occupancy.ANY);
        if (poiPos.isPresent()) {
          return poiPos.get();
        }
      }
    }

    return null;
  }
}
