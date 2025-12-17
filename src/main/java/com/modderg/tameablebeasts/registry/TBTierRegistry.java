package com.modderg.tameablebeasts.registry;

import java.util.function.Supplier;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public enum TBTierRegistry implements Tier {
  BEETLE_GEM(
      4,
      2031,
      9.0F,
      3.0F,
      15,
      () -> Ingredient.of(new ItemLike[] {(ItemLike) TBItemRegistry.BEETLE_GEM.get()}));

  private final int level;
  private final int uses;
  private final float speed;
  private final float damage;
  private final int enchantmentValue;
  private final LazyLoadedValue<Ingredient> repairIngredient;

  private TBTierRegistry(
      int p_43332_,
      int p_43333_,
      float p_43334_,
      float p_43335_,
      int p_43336_,
      Supplier<Ingredient> p_43337_) {
    this.level = p_43332_;
    this.uses = p_43333_;
    this.speed = p_43334_;
    this.damage = p_43335_;
    this.enchantmentValue = p_43336_;
    this.repairIngredient = new LazyLoadedValue(p_43337_);
  }

  public int getUses() {
    return this.uses;
  }

  public float getSpeed() {
    return this.speed;
  }

  public float getAttackDamageBonus() {
    return this.damage;
  }

  public int getLevel() {
    return this.level;
  }

  public int getEnchantmentValue() {
    return this.enchantmentValue;
  }

  public Ingredient getRepairIngredient() {
    return (Ingredient) this.repairIngredient.get();
  }
}
