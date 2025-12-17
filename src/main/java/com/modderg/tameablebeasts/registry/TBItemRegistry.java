package com.modderg.tameablebeasts.registry;

import com.modderg.tameablebeasts.server.item.AsphaltItem;
import com.modderg.tameablebeasts.server.item.BugArmorHelmetItem;
import com.modderg.tameablebeasts.server.item.BugElytraChestplateItem;
import com.modderg.tameablebeasts.server.item.PurpleAllay;
import com.modderg.tameablebeasts.server.item.TBShieldItem;
import com.modderg.tameablebeasts.server.item.block.EggBlockItem;
import com.modderg.tameablebeasts.server.item.block.HatItem;
import com.modderg.tameablebeasts.server.projectiles.BirdBaitTameArrow;
import com.modderg.tameablebeasts.server.projectiles.PteraMealTameArrow;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.GlowInkSacItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public class TBItemRegistry {
  public static final DeferredRegister<Item> TB_ITEMS =
      DeferredRegister.create(ForgeRegistries.ITEMS, "tameablebeasts");
  public static final RegistryObject<Item> FROZEN_FISH =
      TB_ITEMS.register("frozen_fish", () -> new Item(new Properties().food(Foods.SWEET_BERRIES)));
  public static final RegistryObject<Item> ICEPOP =
      TB_ITEMS.register("icepop", () -> new Item(new Properties().food(Foods.SWEET_BERRIES)));
  public static final RegistryObject<Item> ICE_HELMET =
      TB_ITEMS.register("ice_helmet", () -> new Item(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> ICE_CHESTPLATE =
      TB_ITEMS.register("ice_chestplate", () -> new Item(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> PURPLE_ALLAY =
      TB_ITEMS.register("purple_allay", () -> new PurpleAllay(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> LEAF =
      TB_ITEMS.register("leaf", () -> new Item(new Properties()));
  public static final RegistryObject<Item> GRASSHOPPER_LEG =
      TB_ITEMS.register("grasshopper_leg", () -> new Item(new Properties()));
  public static final RegistryObject<Item> BEETLE_DUST =
      TB_ITEMS.register("beetle_dust", () -> new GlowInkSacItem(new Properties()));
  public static final RegistryObject<Item> FUR =
      TB_ITEMS.register("racoon_fur", () -> new Item(new Properties()));
  public static final RegistryObject<Item> ROLY_POLY_PLAQUE =
      TB_ITEMS.register("roly_plaque", () -> new Item(new Properties()));
  public static final RegistryObject<Item> BEETLE_ARMOR_PIECE =
      TB_ITEMS.register("beetle_armor_piece", () -> new Item(new Properties()));
  public static final RegistryObject<Item> ASPHALT =
      TB_ITEMS.register("asphalt", () -> new AsphaltItem(new Properties()));
  public static final RegistryObject<Item> EGG_RESTS =
      TB_ITEMS.register("egg_rests", () -> new Item(new Properties()));
  public static final RegistryObject<Item> QUETZAL_MEAT =
      TB_ITEMS.register("quetzal_meat", () -> new Item(new Properties().food(Foods.BEEF)));
  public static final RegistryObject<Item> COOKED_QUETZAL_MEAT =
      TB_ITEMS.register(
          "cooked_quetzal_meat", () -> new Item(new Properties().food(Foods.COOKED_BEEF)));
  public static final RegistryObject<Item> BIG_BIRD_MEAT =
      TB_ITEMS.register("big_bird_meat", () -> new Item(new Properties().food(Foods.BEEF)));
  public static final RegistryObject<Item> COOKED_BIG_BIRD_MEAT =
      TB_ITEMS.register(
          "cooked_big_bird_meat", () -> new Item(new Properties().food(Foods.COOKED_BEEF)));
  public static final RegistryObject<Item> BIG_BIRD_BAIT =
      TB_ITEMS.register("big_bird_bait", () -> new Item(new Properties().food(Foods.COOKED_BEEF)));
  public static final RegistryObject<Item> PTERANODON_MEAL =
      TB_ITEMS.register(
          "pteranodon_meal", () -> new Item(new Properties().food(Foods.COOKED_CHICKEN)));
  public static final RegistryObject<Item> BUG_SALAD =
      TB_ITEMS.register("bug_salad", () -> new Item(new Properties().food(Foods.BEETROOT_SOUP)));
  public static final RegistryObject<Item> QUETZAL_STAND =
      TB_ITEMS.register("quetzal_stand", () -> new Item(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> IRON_BIG_HOE =
      TB_ITEMS.register("iron_big_hoe", () -> new HoeItem(Tiers.IRON, -1, -1.0F, new Properties()));
  public static final RegistryObject<Item> BUG_SWORD =
      TB_ITEMS.register(
          "bug_sword", () -> new SwordItem(Tiers.DIAMOND, 2, -2.0F, new Properties()));
  public static final RegistryObject<Item> IRON_SHIELD =
      TB_ITEMS.register(
          "metal_shield", () -> new TBShieldItem(new Properties().durability(448), Items.RAW_IRON));
  public static final RegistryObject<Item> BEETLE_GEM =
      TB_ITEMS.register("beetle_gem", () -> new Item(new Properties()));
  public static final RegistryObject<Item> ARTHROPOD_SMITHING_TEMPLATE =
      TB_ITEMS.register("arthropod_upgrade_smithing_template", () -> new Item(new Properties()));
  public static final RegistryObject<Item> BUG_ARMOR_HELMET =
      TB_ITEMS.register(
          "bug_armor_helmet",
          () ->
              new BugArmorHelmetItem(
                  TBArmorMaterialsRegistry.BUG_ARMOR, Type.HELMET, new Properties()));
  public static final RegistryObject<Item> BUG_ARMOR_CHESTPLATE =
      TB_ITEMS.register(
          "bug_armor_chestplate",
          () ->
              new ArmorItem(TBArmorMaterialsRegistry.BUG_ARMOR, Type.CHESTPLATE, new Properties()));
  public static final RegistryObject<Item> BUG_ARMOR_LEGGINGS =
      TB_ITEMS.register(
          "bug_armor_leggings",
          () -> new ArmorItem(TBArmorMaterialsRegistry.BUG_ARMOR, Type.LEGGINGS, new Properties()));
  public static final RegistryObject<Item> BUG_ARMOR_BOOTS =
      TB_ITEMS.register(
          "bug_armor_boots",
          () -> new ArmorItem(TBArmorMaterialsRegistry.BUG_ARMOR, Type.BOOTS, new Properties()));
  public static final RegistryObject<Item> BEETLE_SHIELD =
      TB_ITEMS.register(
          "beetle_shield",
          () ->
              new TBShieldItem(
                  new Properties().durability(512),
                  TBArmorMaterialsRegistry.BUG_ARMOR.getRepairIngredient().getItems()));
  public static final RegistryObject<Item> BEETLE_SWORD =
      TB_ITEMS.register(
          "beetle_sword",
          () -> new SwordItem(TBTierRegistry.BEETLE_GEM, 2, -1.8F, new Properties()));
  public static final RegistryObject<Item> BUG_ELYTRA =
      TB_ITEMS.register(
          "bug_elytra",
          () ->
              new BugElytraChestplateItem(
                  TBArmorMaterialsRegistry.BUG_ARMOR, Type.CHESTPLATE, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> RACOON_SPAWN_EGG =
      TB_ITEMS.register(
          "racoon_spawn_egg",
          () ->
              new ForgeSpawnEggItem(TBEntityRegistry.RACOON, 12103067, 7694944, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> PENGUIN_SPAWN_EGG =
      TB_ITEMS.register(
          "penguin_spawn_egg",
          () ->
              new ForgeSpawnEggItem(TBEntityRegistry.PENGUIN, 526887, 15527414, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> CHIKOTE_SPAWN_EGG =
      TB_ITEMS.register(
          "chikote_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.CHIKOTE, 16774030, 14465076, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> SHINY_BEETLE_SPAWN_EGG =
      TB_ITEMS.register(
          "beetle_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.FLYING_BEETLE, 4996192, 7989154, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> QUETZAL_SPAWN_EGG =
      TB_ITEMS.register(
          "quetzal_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.QUETZALCOATLUS, 8143917, 5204871, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> GIANT_GRASSHOPPER_SPAWN_EGG =
      TB_ITEMS.register(
          "giant_grasshopper_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.GIANT_GRASSHOPPER, 12968274, 8305447, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> GROUND_BEETLE_SPAWN_EGG =
      TB_ITEMS.register(
          "ground_beetle_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.GROUND_BEETLE, 2764097, 3887715, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> GROUND_ROLY_POLY_SPAWN_EGG =
      TB_ITEMS.register(
          "giant_roly_poly_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.GIANT_ROLY_POLY, 5002125, 8489147, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> SCARECROW_SPAWN_EGG =
      TB_ITEMS.register(
          "scarecrow_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.SCARECROW_ALLAY, 16761671, 6970061, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> CRESTED_GECKO_SPAWN_EGG =
      TB_ITEMS.register(
          "crested_gecko_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.CRESTED_GECKO, 9674864, 13621136, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> ARGENTAVIS_SPAWN_EGG =
      TB_ITEMS.register(
          "argentavis_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.ARGENTAVIS, 15775126, 5919073, new Properties()));
  public static final RegistryObject<ForgeSpawnEggItem> GRAPTERA_SPAWN_EGG =
      TB_ITEMS.register(
          "graptera_spawn_egg",
          () ->
              new ForgeSpawnEggItem(
                  TBEntityRegistry.GRAPTERANODON, 7700097, 12889985, new Properties()));
  public static final RegistryObject<Item> SCARECROW_STRAW_HAT =
      TB_ITEMS.register("scarecrow_straw_hat", () -> new HatItem(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> FLYING_HELMET =
      TB_ITEMS.register("flying_helmet", () -> new HatItem(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> BIKER_HELMET =
      TB_ITEMS.register("biker_helmet", () -> new HatItem(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> RACOON_HAT =
      TB_ITEMS.register("racoon_hat", () -> new HatItem(new Properties().stacksTo(1)));
  public static final RegistryObject<Item> QUETZAL_EGG_ITEM =
      TB_ITEMS.register(
          "quetzalcoatlus_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.QUETZAL_EGG_BLOCK.get(), new Properties().stacksTo(1)));
  public static final RegistryObject<Item> CHIKOTE_EGG_ITEM =
      TB_ITEMS.register(
          "chikote_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.CHIKOTE_EGG_BLOCK.get(), new Properties().stacksTo(1)));
  public static final RegistryObject<Item> ROLY_POLY_EGG_ITEM =
      TB_ITEMS.register(
          "roly_poly_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.ROLY_POLY_EGG_BLOCK.get(), new Properties().stacksTo(1)));
  public static final RegistryObject<Item> FLYING_BEETLE_EGG_ITEM =
      TB_ITEMS.register(
          "beetle_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.FLYING_BEETLE_EGG_BLOCK.get(),
                  new Properties().stacksTo(1)));
  public static final RegistryObject<Item> GROUND_BEETLE_EGG_ITEM =
      TB_ITEMS.register(
          "ground_beetle_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.GROUND_BEETLE_EGG_BLOCK.get(),
                  new Properties().stacksTo(1)));
  public static final RegistryObject<Item> GRASSHOPPER_EGG_ITEM =
      TB_ITEMS.register(
          "grasshopper_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.GRASSHOPPER_EGG_BLOCK.get(),
                  new Properties().stacksTo(1)));
  public static final RegistryObject<Item> PENGUIN_EGG_ITEM =
      TB_ITEMS.register(
          "penguin_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.PENGUIN_EGG_BLOCK.get(), new Properties().stacksTo(1)));
  public static final RegistryObject<Item> CRESTED_GECKO_EGG_ITEM =
      TB_ITEMS.register(
          "crested_gecko_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.CRESTED_GECKO_EGG_BLOCK.get(),
                  new Properties().stacksTo(1)));
  public static final RegistryObject<Item> ARGENTAVIS_EGG_ITEM =
      TB_ITEMS.register(
          "argentavis_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.ARGENTAVIS_EGG_BLOCK.get(),
                  new Properties().stacksTo(1)));
  public static final RegistryObject<Item> GRAPTERANODON_EGG_ITEM =
      TB_ITEMS.register(
          "grapterandon_egg",
          () ->
              new EggBlockItem(
                  (Block) TBBlockRegistry.GRAPTERANODON_EGG_BLOCK.get(),
                  new Properties().stacksTo(1)));
  public static final RegistryObject<Item> BIRD_BAIT_ARROW =
      TB_ITEMS.register(
          "bird_bait_arrow",
          () ->
              new ArrowItem(new Properties()) {
                @NotNull
                public AbstractArrow createArrow(
                    @NotNull Level p_40513_,
                    @NotNull ItemStack p_40514_,
                    @NotNull LivingEntity p_40515_) {
                  return new BirdBaitTameArrow(p_40513_, p_40515_);
                }
              });
  public static final RegistryObject<Item> PTERA_MEAL_ARROW =
      TB_ITEMS.register(
          "ptera_meal_arrow",
          () ->
              new ArrowItem(new Properties()) {
                @NotNull
                public AbstractArrow createArrow(
                    @NotNull Level p_40513_,
                    @NotNull ItemStack p_40514_,
                    @NotNull LivingEntity p_40515_) {
                  return new PteraMealTameArrow(p_40513_, p_40515_);
                }
              });
}
