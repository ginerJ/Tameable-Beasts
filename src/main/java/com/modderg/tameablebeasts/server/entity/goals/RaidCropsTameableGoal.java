package com.modderg.tameablebeasts.server.entity.goals;

import com.modderg.tameablebeasts.registry.TBPOITypesRegistry;
import com.modderg.tameablebeasts.server.entity.ScarecrowAllayEntity;
import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;

public class RaidCropsTameableGoal extends Goal {
  TBAnimal mob;
  int radius;
  BlockPos targetPos;
  int checkTimer;
  int raidTimer = 60;
  private static final TargetingConditions TARGETING_CONDITIONS =
      TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight();

  public RaidCropsTameableGoal(TBAnimal mob, int radius) {
    this.mob = mob;
    this.radius = radius;
    this.checkTimer = mob.getRandom().nextInt(40);
    this.setFlags(EnumSet.of(Flag.MOVE));
  }

  public boolean canUse() {
    if (this.checkTimer++ % 40 != 0) {
      return false;
    } else if (this.mob.isTame()) {
      return false;
    } else {
      return !ForgeEventFactory.getMobGriefingEvent(this.mob.level(), this.mob)
          ? false
          : !this.mob.isTame()
              && this.hasCropsToRaid()
              && this.areNotScarecrowBlocksNearBy()
              && this.areNotScareCrowsNearby();
    }
  }

  public boolean canContinueToUse() {
    return this.checkTimer++ % 40 != 0
        ? true
        : this.targetPos != null
            && this.mob.level().getBlockState(this.targetPos).getBlock() instanceof CropBlock
            && this.areNotScarecrowBlocksNearBy()
            && this.areNotScareCrowsNearby();
  }

  public void stop() {
    this.targetPos = null;
  }

  public void tick() {
    if (--this.raidTimer < 0) {
      this.mob
          .getNavigation()
          .moveTo(
              (double) this.targetPos.getX(),
              (double) this.targetPos.getY(),
              (double) this.targetPos.getZ(),
              1.0);
    }

    if (this.targetPos != null && this.mob.distanceToSqr(this.targetPos.getCenter()) <= 2.5) {
      this.mob.triggerAnim("movement", "eat_crop");
      this.mob.level().destroyBlock(this.targetPos, false);
      this.mob.playSound(SoundEvents.GENERIC_EAT);
      this.targetPos = null;
      this.raidTimer = 60;
    }
  }

  private boolean areNotScareCrowsNearby() {
    List<? extends ScarecrowAllayEntity> list =
        this.mob
            .level()
            .getNearbyEntities(
                ScarecrowAllayEntity.class,
                TARGETING_CONDITIONS,
                this.mob,
                this.mob.getBoundingBox().inflate(10.0));
    return list.isEmpty();
  }

  private boolean areNotScarecrowBlocksNearBy() {
    if (this.mob.level() instanceof ServerLevel serverLevel) {
      PoiManager poiManager = serverLevel.getPoiManager();
      Optional<BlockPos> poiPos =
          poiManager.find(
              p_217376_ -> p_217376_.is(TBPOITypesRegistry.SCARECROW_POI.getId()),
              pos -> true,
              this.mob.blockPosition(),
              48,
              Occupancy.ANY);
      return poiPos.isEmpty();
    } else {
      return false;
    }
  }

  private boolean hasCropsToRaid() {
    BlockPos entityPos = this.mob.blockPosition();

    for (int x = -this.radius; x <= this.radius; x++) {
      for (int y = -this.radius; y <= this.radius; y++) {
        for (int z = -this.radius; z <= this.radius; z++) {
          BlockPos currentPos = entityPos.offset(x, y, z);
          BlockState state = this.mob.level().getBlockState(currentPos);
          if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
            this.targetPos = currentPos;
            return true;
          }
        }
      }
    }

    return false;
  }
}
