package com.modderg.tameablebeasts.server.block;

import com.modderg.tameablebeasts.registry.TBBlockEntityRegistry;
import com.modderg.tameablebeasts.server.config.ModCommonConfigs;
import com.modderg.tameablebeasts.server.entity.abstracts.TBAnimal;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;

public class EggBlockEntity<T extends TBAnimal> extends BlockEntity implements GeoBlockEntity {
  private static final Logger LOGGER = LoggerFactory.getLogger(EggBlockEntity.class);
  public int goBadTimer;
  public int hatchTimer;
  public int textureID = 0;
  private String ownerUUID = "";
  private String ownerName = "";
  private RegistryObject<EntityType<T>> babyType;
  private final String species;
  private AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

  private void initTimers() {
    try {
      this.goBadTimer = 20 * ModCommonConfigs.GO_BAD_TIMER.get();
      this.hatchTimer = 20 * ModCommonConfigs.HATCH_TIMER.get();
    } catch (Exception e) {
      // If config is not ready, use default values
      this.goBadTimer = 20 * 150; // Default 150 seconds
      this.hatchTimer = 20 * 300; // Default 300 seconds
    }
  }

  public UUID getOwnerUUID() {
    return this.ownerUUID.isEmpty() ? null : UUID.fromString(this.ownerUUID);
  }

  public void setOwnerUUID(String value) {
    this.ownerUUID = value;
    this.setChanged();
  }

  public String getOwnerName() {
    return this.ownerName;
  }

  public void setOwnerName(String value) {
    this.ownerName = value;
    this.setChanged();
  }

  public String getCleanSpecies() {
    return this.getSpecies().replace("tameable_", "").replace("giant_", "");
  }

  public String getSpecies() {
    return this.species;
  }

  public void setTextureId(int id) {
    this.textureID = id;
  }

  public boolean isWarm() {
    int blockLight =
        Objects.requireNonNull(this.getLevel())
            .getLightEngine()
            .getLayerListener(LightLayer.BLOCK)
            .getLightValue(this.getBlockPos());
    return blockLight > 11;
  }

  @SuppressWarnings("unchecked")
  public EggBlockEntity(BlockPos p_155229_, BlockState block) {
    super((BlockEntityType) TBBlockEntityRegistry.EGG_BLOCK_ENTITY.get(), p_155229_, block);
    EggBlock<T> eggBlock = (EggBlock<T>) block.getBlock();
    this.species = eggBlock.getSpecies();
    this.babyType = eggBlock.getBabyType();
    initTimers();
  }

  public EggBlockEntity(
      BlockPos p_155229_,
      BlockState p_155230_,
      String species,
      RegistryObject<EntityType<T>> babyType) {
    super((BlockEntityType) TBBlockEntityRegistry.EGG_BLOCK_ENTITY.get(), p_155229_, p_155230_);
    this.babyType = babyType;
    this.species = species;
    initTimers();
  }

  protected void saveAdditional(CompoundTag compound) {
    super.saveAdditional(compound);
    compound.putString("ownerUUID", this.ownerUUID);
    compound.putString("ownerName", this.ownerName);
    compound.putInt("hatchTimer", this.hatchTimer);
    compound.putInt("goBadTimer", this.goBadTimer);
    compound.putInt("textureID", this.textureID);
  }

  public void load(CompoundTag compound) {
    super.load(compound);
    this.textureID = compound.getInt("textureID");
    this.hatchTimer = compound.getInt("hatchTimer");
    this.goBadTimer = compound.getInt("goBadTimer");
    this.ownerUUID = compound.getString("ownerUUID");
    this.ownerName = compound.getString("ownerName");

    // Initialize timers if they are not set (old eggs or first load)
    if (this.hatchTimer == 0 || this.goBadTimer == 0) {
      initTimers();
    }

    // For old eggs: if we have UUID but no name, try to fetch the name
    if (!this.ownerUUID.isEmpty() && this.ownerName.isEmpty()) {
      // This will be resolved on the server side during the first tick
      // We can't access the server here, so we'll handle it in tick()
    }
  }

  public CompoundTag getUpdateTag() {
    CompoundTag tag = this.saveWithoutMetadata();
    tag.putInt("hatchTimer", this.hatchTimer);
    tag.putInt("goBadTimer", this.goBadTimer);
    tag.putInt("textureID", this.textureID);
    tag.putString("ownerUUID", this.ownerUUID);
    tag.putString("ownerName", this.ownerName);
    return tag;
  }

  public void handleUpdateTag(CompoundTag tag) {
    this.load(tag);
    this.hatchTimer = tag.getInt("hatchTimer");
    this.goBadTimer = tag.getInt("goBadTimer");
    this.textureID = tag.getInt("textureID");
    this.ownerUUID = tag.getString("ownerUUID");
    this.ownerName = tag.getString("ownerName");
  }

  public void tick(Level level, BlockPos pos, BlockState state) {
    if (!level.isClientSide) {
      // For old eggs: if we have UUID but no name, fetch and save it
      if (!this.ownerUUID.isEmpty() && this.ownerName.isEmpty()) {
        try {
          UUID uuid = UUID.fromString(this.ownerUUID);
          Player player = level.getPlayerByUUID(uuid);

          if (player != null) {
            this.ownerName = player.getName().getString();
            this.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
          } else {
            var gameProfile = level.getServer().getProfileCache().get(uuid);
            if (gameProfile.isPresent()) {
              this.ownerName = gameProfile.get().getName();
              this.setChanged();
              level.sendBlockUpdated(pos, state, state, 3);
            }
          }
        } catch (IllegalArgumentException e) {
          // Invalid UUID, ignore
        }
      }

      if (this.goBadTimer-- >= 0 && this.isWarm()) {
        this.goBadTimer = 3000;
      }

      if (this.hatchTimer-- <= 0 && this.babyType != null) {
        TBAnimal animal = (TBAnimal) ((EntityType) this.babyType.get()).create(level);
        animal.setPos(this.getBlockPos().getCenter());
        animal.setBaby(true);

        // Add entity to world FIRST
        level.addFreshEntity(animal);

        // Call finalizeSpawn AFTER adding to world to determine variant based on biome
        // This ensures babies adapt to the biome where they hatch
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
          animal.finalizeSpawn(
              serverLevel,
              serverLevel.getCurrentDifficultyAt(pos),
              net.minecraft.world.entity.MobSpawnType.BREEDING,
              null,
              null);
        }

        // Set owner AFTER adding to world
        if (!this.ownerUUID.isEmpty()) {
          try {
            UUID ownerUuid = UUID.fromString(this.ownerUUID);
            Player owner = level.getPlayerByUUID(ownerUuid);

            if (owner != null) {
              animal.tame(owner);
            } else {
              animal.setTame(true);
              animal.setOwnerUUID(ownerUuid);
            }

            // Force entity data sync to all tracking players
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
              serverLevel
                  .getChunkSource()
                  .broadcastAndSend(
                      animal,
                      new net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket(
                          animal.getId(), animal.getEntityData().getNonDefaultValues()));
            }
          } catch (IllegalArgumentException e) {
            // Invalid UUID, spawn as wild animal
          }
        }

        // Update attributes after setting ownership
        animal.updateAttributes();
        animal.playSound(SoundEvents.TURTLE_EGG_HATCH);

        LOGGER.info("[EggBlock] Successfully hatched {} at {}", this.species, pos);

        level.destroyBlock(this.getBlockPos(), false);
        this.setRemoved();
      }

      this.setChanged();
      level.sendBlockUpdated(pos, state, state, 3);
    }
  }

  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) {
    CompoundTag tag = packet.getTag();
    if (tag != null) {
      this.handleUpdateTag(tag);
      BlockState state = this.level.getBlockState(this.worldPosition);
      this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
    }
  }

  public void registerControllers(ControllerRegistrar controllerRegistrar) {}

  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return this.factory;
  }
}
