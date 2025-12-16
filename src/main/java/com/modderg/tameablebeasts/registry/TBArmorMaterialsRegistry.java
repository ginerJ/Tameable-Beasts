package com.modderg.tameablebeasts.registry;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public enum TBArmorMaterialsRegistry implements ArmorMaterial {
   BUG_ARMOR(
      "bug_armor",
      37,
      new int[]{3, 8, 6, 3},
      15,
      SoundEvents.ARMOR_EQUIP_DIAMOND,
      3.0F,
      0.1F,
      () -> Ingredient.of(new ItemLike[]{(ItemLike)TBItemRegistry.BEETLE_GEM.get()})
   );

   private final String name;
   private final int durabilityMultiplier;
   private final int[] protectionAmounts;
   private final int enchanmentValue;
   private final SoundEvent equipSound;
   private final float toughness;
   private final float knockbackResistance;
   private final Supplier<Ingredient> repairIngredient;
   private static final int[] BASE_DURABILITY = new int[]{13, 15, 16, 11};

   private TBArmorMaterialsRegistry(
      String name,
      int durabilityMultiplier,
      int[] protectionAmounts,
      int enchanmentValue,
      SoundEvent equipSound,
      float toughness,
      float knockbackResistance,
      Supplier<Ingredient> repairIngredient
   ) {
      this.name = name;
      this.durabilityMultiplier = durabilityMultiplier;
      this.protectionAmounts = protectionAmounts;
      this.enchanmentValue = enchanmentValue;
      this.equipSound = equipSound;
      this.toughness = toughness;
      this.knockbackResistance = knockbackResistance;
      this.repairIngredient = repairIngredient;
   }

   public int getDurabilityForType(Type pType) {
      return BASE_DURABILITY[pType.ordinal()] * this.durabilityMultiplier;
   }

   public int getDefenseForType(Type pType) {
      return this.protectionAmounts[pType.ordinal()];
   }

   public int getEnchantmentValue() {
      return this.enchanmentValue;
   }

   @NotNull
   public SoundEvent getEquipSound() {
      return this.equipSound;
   }

   @NotNull
   public Ingredient getRepairIngredient() {
      return this.repairIngredient.get();
   }

   @NotNull
   public String getName() {
      return "tameablebeasts:" + this.name;
   }

   public float getToughness() {
      return this.toughness;
   }

   public float getKnockbackResistance() {
      return this.knockbackResistance;
   }
}
