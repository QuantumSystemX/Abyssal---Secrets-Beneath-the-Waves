package dev.quantum.abyssal;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
public final class AbyssalArmorMaterial {
 public static final int BASE_DURABILITY=28;
 public static final ResourceKey<EquipmentAsset> ASSET_KEY=ResourceKey.create(EquipmentAssets.ROOT_ID,Identifier.fromNamespaceAndPath(Abyssal.MOD_ID,"deep_diver"));
 public static final TagKey<Item> REPAIR_TAG=TagKey.create(BuiltInRegistries.ITEM.key(),Identifier.fromNamespaceAndPath(Abyssal.MOD_ID,"repairs_deep_diver"));
 public static final ArmorMaterial INSTANCE=new ArmorMaterial(BASE_DURABILITY,
  Map.of(ArmorType.HELMET,2,ArmorType.CHESTPLATE,6,ArmorType.LEGGINGS,5,ArmorType.BOOTS,2),
  18,SoundEvents.ARMOR_EQUIP_IRON,0.0F,0.0F,REPAIR_TAG,ASSET_KEY);
 private AbyssalArmorMaterial(){}
}