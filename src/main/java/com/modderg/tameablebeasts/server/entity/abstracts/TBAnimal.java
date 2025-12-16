package com.modderg.tameablebeasts.server.entity.abstracts;

import com.modderg.tameablebeasts.client.gui.TBItemStackHandler;
import com.modderg.tameablebeasts.client.gui.TBMenu;
import com.modderg.tameablebeasts.registry.TBPacketRegistry;
import com.modderg.tameablebeasts.server.entity.navigation.TBGroundPathNavigation;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import com.modderg.tameablebeasts.server.packet.StoCEntityInvSyncPacket;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TBAnimal extends TamableAnimal implements GeoEntity, HasCustomInventoryScreen {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Integer> TEXTURE_ID = SynchedEntityData.defineId(TBAnimal.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> WANDERING = SynchedEntityData.defineId(TBAnimal.class, EntityDataSerializers.BOOLEAN);
   protected static final EntityDataAccessor<Integer> HAPPINESS = SynchedEntityData.defineId(TBAnimal.class, EntityDataSerializers.INT);
   protected static final EntityDataAccessor<Boolean> GOALS_WANT_RUNNING = SynchedEntityData.defineId(TBAnimal.class, EntityDataSerializers.BOOLEAN);
   protected ItemStackHandler inventory = new TBItemStackHandler(this, 0);
   protected final LazyOptional<ItemStackHandler> invCapability = LazyOptional.of(() -> this.inventory);
   public int stillDuringInteractAnim = -1;
   protected List<String> attackAnims = new ArrayList<>();
   protected boolean warmVariants = false;
   protected ParticleOptions extraTameParticles = ParticleTypes.CLOUD;
   protected int textureIdSize = 0;
   public float cachedHeadYaw = 0.0F;
   public float cachedHeadPitch = 0.0F;

   protected void hasWarmthVariants() {
      this.warmVariants = true;
   }

   public TBAnimal(EntityType<? extends TamableAnimal> p_21803_, Level p_21804_) {
      super(p_21803_, p_21804_);
      this.moveControl = this.createMoveControl();
   }

   public void updateAttributes() {
   }

   protected void addGoals(Goal... goals) {
      int i = 0;

      for (Goal goal : goals) {
         this.goalSelector.addGoal(++i, goal);
      }
   }

   protected void addTargetGoals(Goal... goals) {
      int i = 0;

      for (Goal goal : goals) {
         this.targetSelector.addGoal(++i, goal);
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(TEXTURE_ID, 0);
      this.entityData.define(WANDERING, false);
      this.entityData.define(GOALS_WANT_RUNNING, false);
      this.entityData.define(HAPPINESS, 0);
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("TEXTURE_ID", this.getTextureID());
      compound.putBoolean("WANDERING", this.isWandering());
      compound.putBoolean("GOALS_WANT_RUNNING", this.isRunning());
      compound.putInt("HAPPINESS", this.getHappiness());
      compound.put("Inventory", this.inventory.serializeNBT());
   }

   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("TEXTURE_ID")) {
         this.setTextureId(compound.getInt("TEXTURE_ID"));
      }

      if (compound.contains("WANDERING")) {
         this.setWandering(compound.getBoolean("WANDERING"));
      }

      if (compound.contains("GOALS_WANT_RUNNING")) {
         this.setWandering(compound.getBoolean("GOALS_WANT_RUNNING"));
      }

      if (compound.contains("HAPPINESS")) {
         this.setHappiness(compound.getInt("HAPPINESS"));
      }

      if (compound.contains("Inventory")) {
         this.inventory.deserializeNBT(compound.getCompound("Inventory"));
      }

      this.updateAttributes();
   }

   protected void spawnTamingParticles(boolean p_21835_) {
      int pAmount = 18;
      ParticleOptions[] particles = new ParticleOptions[]{ParticleTypes.HEART, this.extraTameParticles};
      if (!p_21835_) {
         particles = new ParticleOptions[]{ParticleTypes.SMOKE};
         pAmount = 7;
      }

      for (int i = 0; i < pAmount; i++) {
         double d0 = this.random.nextGaussian() * 0.02;
         double d1 = this.random.nextGaussian() * 0.02;
         double d2 = this.random.nextGaussian() * 0.02;
         this.level()
            .addParticle(particles[this.getRandom().nextInt(particles.length)], this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), d0, d1, d2);
      }
   }

   public void setTextureId(int i) {
      if (i > 2 && this.warmVariants) {
         i = this.random.nextInt(3);
      }

      this.getEntityData().set(TEXTURE_ID, i);
   }

   public int getTextureID() {
      return (Integer)this.getEntityData().get(TEXTURE_ID);
   }

   public void setWandering(boolean i) {
      this.getEntityData().set(WANDERING, i);
   }

   public boolean isWandering() {
      return (Boolean)this.getEntityData().get(WANDERING);
   }

   public boolean isRunning() {
      return (Boolean)this.getEntityData().get(GOALS_WANT_RUNNING);
   }

   public void setRunning(boolean i) {
      this.getEntityData().set(GOALS_WANT_RUNNING, i);
      this.updateAttributes();
   }

   public void setHappiness(int i) {
      this.getEntityData().set(HAPPINESS, i);
   }

   public int getHappiness() {
      return (Integer)this.getEntityData().get(HAPPINESS);
   }

   public Item[] getBrushDrops() {
      return null;
   }

   public boolean canAttack(@NotNull LivingEntity target) {
      return (!(target instanceof TBAnimal tg) || !(this.getOwner() instanceof Player p) || !tg.isOwnedBy(p)) && super.canAttack(target);
   }

   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor levelAccessor,
      @NotNull DifficultyInstance p_146747_,
      @NotNull MobSpawnType p_146748_,
      @Nullable SpawnGroupData p_146749_,
      @Nullable CompoundTag p_146750_
   ) {
      if (this.warmVariants) {
         Holder<Biome> biome = this.level().getBiome(this.blockPosition());
         float temperature = ((Biome)biome.value()).getBaseTemperature();
         int variant = 1;
         if (temperature < 0.3F) {
            variant = 0;
         } else if (temperature > 0.9F) {
            variant = 2;
         }

         this.setTextureId(variant);
      } else if (this.textureIdSize > 0) {
         this.setTextureId(this.random.nextInt(this.textureIdSize));
      }

      return super.finalizeSpawn(levelAccessor, p_146747_, p_146748_, p_146749_, p_146750_);
   }

   public void aiStep() {
      if (this.isTame()) {
         if (!this.level().isClientSide && this.isAlive() && this.tickCount % (int)Math.exp((double)(-(this.getHappiness() - 165)) * 0.045) == 0) {
            this.heal(1.0F);
         }

         if (this.isAlive() && this.tickCount % 25 == 0) {
            this.setHappiness(Math.max(this.getHappiness() - 1, 0));
         }
      }

      super.aiStep();
      if (this.stillDuringInteractAnim-- > 0) {
         this.getNavigation().stop();
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
      }
   }

   @NotNull
   public <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction facing) {
      return capability == ForgeCapabilities.ITEM_HANDLER ? this.invCapability.cast() : super.getCapability(capability, facing);
   }

   public void invalidateCaps() {
      super.invalidateCaps();
      this.invCapability.invalidate();
   }

   public void openCustomInventoryScreen(@NotNull Player player) {
      if (player instanceof ServerPlayer sPlayer) {
         Component baseName = this.hasCustomName() ? this.getCustomName() : this.getName();
         Component fullTitle = baseName.copy();
         String trimmed = fullTitle.getString();
         int charLimit = 20;
         if (trimmed.length() > charLimit) {
            trimmed = trimmed.substring(0, charLimit - 3) + "...";
         }

         Component safeTitle = Component.literal(trimmed);
         safeTitle = safeTitle.copy().append(" ").append(Component.translatable("key.categories.inventory"));
         NetworkHooks.openScreen(
            sPlayer,
            new SimpleMenuProvider((id, playerInventory, playerEntity) -> this.createMenu(id, playerInventory), safeTitle),
            buffer -> buffer.writeInt(this.getId())
         );
      }
   }

   protected TBMenu createMenu(int containerId, Inventory playerInventory) {
      return new TBMenu(containerId, playerInventory, this);
   }

   public void die(@NotNull DamageSource p_21809_) {
      if (this.isTame()) {
         IntStream.range(0, this.inventory.getSlots()).forEach(i -> {
            int amount = this.inventory.getStackInSlot(i).getCount();
            ItemStack stack = this.inventory.extractItem(i, amount, false);
            if (!stack.isEmpty()) {
               this.spawnAtLocation(stack);
            }
         });
      }

      super.die(p_21809_);
   }

   public void startSeenByPlayer(@NotNull ServerPlayer player) {
      super.startSeenByPlayer(player);
      if (this.isTame()) {
         player.server.execute(() -> {
            List<ItemStack> copy = new ArrayList<>();

            for (int i = 0; i < this.getInventory().getSlots(); i++) {
               ItemStack stack = this.getInventory().getStackInSlot(i);
               if (!stack.isEmpty()) {
                  copy.add(stack.copy());
               }
            }

            TBPacketRegistry.sendToClient(new StoCEntityInvSyncPacket(this.getId(), copy), player);
         });
      }
   }

   public ItemStackHandler getInventory() {
      return this.inventory;
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      boolean client = this.level().isClientSide;
      this.playSound(this.getInteractSound(), 0.45F, 1.0F);
      if (this.isOwnedBy(player)) {
         ItemStack stack = player.getItemInHand(hand);
         if (this.getBrushDrops() != null && stack.is(Items.BRUSH)) {
            player.startUsingItem(hand);
            return InteractionResult.SUCCESS;
         }

         if (this.isFood(player.getItemInHand(hand))) {
            this.playSound(SoundEvents.GENERIC_EAT);
            this.setHappiness(Math.min(this.getHappiness() + 35, 100));
            this.handleInteract();
            if (!this.canFallInLove()) {
               this.usePlayerItem(player, hand, stack);
               return InteractionResult.SUCCESS;
            }

            return super.mobInteract(player, hand);
         }

         if (this.isTameFood(player.getItemInHand(hand))) {
            this.playSound(SoundEvents.GENERIC_EAT);
         }

         if (player.isShiftKeyDown()) {
            if (!this.isInSittingPose() && !this.isWandering()) {
               this.setWandering(true);
               if (client) {
                  this.messageState("wandering", player);
               }

               return InteractionResult.sidedSuccess(client);
            }

            this.setWandering(false);
            if (client) {
               this.messageState(this.isInSittingPose() ? "following" : "sitting", player);
            }

            this.setInSittingPose(!this.isInSittingPose());
            this.setOrderedToSit(!this.isOrderedToSit());
            this.jumping = false;
            this.navigation.stop();
            this.setTarget(null);
            this.setDeltaMovement(Vec3.ZERO);
            if (this.isInSittingPose()) {
               this.playStepSound(this.getOnPos(), this.level().getBlockState(this.getOnPos()));
            }

            return InteractionResult.sidedSuccess(client);
         }

         this.openCustomInventoryScreen(player);
      }

      if (!this.level().isClientSide() && !this.isInSittingPose()) {
         this.handleInteract();
      }

      return super.mobInteract(player, hand);
   }

   public void handleInteract() {
      if (this instanceof FlyingTBAnimal flyAnimal && !flyAnimal.isServerFlying()) {
         this.triggerAnim("movement", "interact");
      }

      this.stillDuringInteractAnim = 20;
   }

   public boolean isOrderedToSit() {
      return !this.isVehicle() && super.isOrderedToSit();
   }

   public boolean isInSittingPose() {
      return !this.isVehicle() && super.isInSittingPose();
   }

   public boolean isTameFood(ItemStack itemStack) {
      return false;
   }

   public void tameTBAnimal(Player player, ItemStack itemStack, int chance) {
      if (!player.getAbilities().instabuild && itemStack != null) {
         itemStack.shrink(1);
      }

      if (this.random.nextInt(100) < chance && !ForgeEventFactory.onAnimalTame(this, player)) {
         this.tame(player);
         this.level().broadcastEntityEvent(this, (byte)7);
         this.playSound(this.getTameSound(), 0.15F, 1.0F);
      } else {
         this.level().broadcastEntityEvent(this, (byte)6);
      }
   }

   public void setTame(boolean flag) {
      super.setTame(flag);
      this.updateAttributes();
   }

   public EggBlockItem getEgg() {
      return null;
   }

   public boolean breedDropsEgg() {
      return this.getEgg() != null && this.isTame();
   }

   public int genChildTextId(AgeableMob parent) {
      return parent instanceof TBAnimal animal ? animal.getTextureID() : 0;
   }

   public void spawnChildFromBreeding(@NotNull ServerLevel level, @NotNull Animal mob) {
      if (!this.breedDropsEgg()) {
         super.spawnChildFromBreeding(level, mob);
      } else {
         ItemStack item = new ItemStack(this.getEgg());
         this.spawnAtLocation(EggBlockItem.setTextureId(item, this.getTextureID()));
         super.finalizeSpawnChildFromBreeding(level, mob, null);
      }
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel p_146743_, @NotNull AgeableMob parent) {
      if (this.isTame()) {
         return null;
      } else {
         TBAnimal animal = (TBAnimal)this.getType().create(this.level());
         animal.setTextureId(this.genChildTextId(parent));
         return animal;
      }
   }

   public LivingEntity getControllingPassenger() {
      return !this.getPassengers().isEmpty() && this.getPassengers().get(0) instanceof LivingEntity passenger && this.isOwnedBy(passenger) ? passenger : null;
   }

   @NotNull
   public MoveControl createMoveControl() {
      return new MoveControl(this);
   }

   @NotNull
   public PathNavigation createNavigation(@NotNull Level p_21480_) {
      return new TBGroundPathNavigation(this, this.level());
   }

   public void setMoveControl(MoveControl control) {
      this.moveControl = control;
   }

   public void setPathNavigation(PathNavigation navigation) {
      this.navigation = navigation;
   }

   public SoundEvent getTameSound() {
      return null;
   }

   public SoundEvent getInteractSound() {
      return null;
   }

   public void messageState(String txt, Player player) {
      // Only execute on client side
      if (player.level().isClientSide) {
         setClientOverlayMessage(txt);
      }
   }

   @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
   private static void setClientOverlayMessage(String message) {
      Minecraft.getInstance().gui.setOverlayMessage(Component.literal(message), false);
   }

   public void spawnItemParticles(ItemStack p_21061_, int p_21062_, Entity animal) {
      for (int i = 0; i < p_21062_; i++) {
         Vec3 vec3 = new Vec3(((double)this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
         vec3 = vec3.xRot(-animal.getXRot() * (float) (Math.PI / 180.0));
         vec3 = vec3.yRot(-animal.getYRot() * (float) (Math.PI / 180.0));
         double d0 = (double)(-this.random.nextFloat()) * 0.6 - 0.3;
         Vec3 vec31 = new Vec3(((double)this.random.nextFloat() - 0.5) * 0.3, d0, 0.6);
         vec31 = vec31.xRot(-animal.getXRot() * (float) (Math.PI / 180.0));
         vec31 = vec31.yRot(-animal.getYRot() * (float) (Math.PI / 180.0));
         vec31 = vec31.add(animal.getX(), animal.getEyeY(), animal.getZ());
         if (animal.level() instanceof ServerLevel) {
            ((ServerLevel)animal.level())
               .sendParticles(new ItemParticleOption(ParticleTypes.ITEM, p_21061_), vec31.x, vec31.y, vec31.z, 1, vec3.x, vec3.y + 0.05, vec3.z, 0.0);
         } else {
            animal.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, p_21061_), vec31.x, vec31.y, vec31.z, vec3.x, vec3.y + 0.05, vec3.z);
         }
      }
   }

   @NotNull
   public Component getName() {
      if (!this.warmVariants) {
         return super.getName();
      } else if (this.hasCustomName()) {
         return Objects.requireNonNull(this.getCustomName());
      } else {
         ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(this.getType());
         String base = "entity." + key.getNamespace() + "." + key.getPath();

         return switch (this.getTextureID()) {
            case 0 -> Component.translatable(base + ".cold");
            case 1 -> Component.translatable(base + ".temperate");
            default -> Component.translatable(base + ".warm");
         };
      }
   }

   public boolean doHurtTarget(@NotNull Entity p_21372_) {
      if (!this.attackAnims.isEmpty()) {
         this.playAttackAnim();
      }

      return super.doHurtTarget(p_21372_);
   }

   public void playAttackAnim() {
      this.triggerAnim("movement", "attack");
   }

   public AnimationController<?> addAnimationTriggers(AnimationController<?> controller) {
      for (String attack : this.attackAnims) {
         controller.triggerableAnim(attack, RawAnimation.begin().then(attack, LoopType.PLAY_ONCE));
      }

      controller.triggerableAnim("interact", RawAnimation.begin().then("interact", LoopType.PLAY_ONCE));
      return controller;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
