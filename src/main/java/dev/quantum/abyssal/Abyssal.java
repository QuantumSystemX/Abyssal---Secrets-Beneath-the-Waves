package dev.quantum.abyssal;
import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.ArmorType;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Abyssal implements ModInitializer {
 public static final String MOD_ID="abyssal";
 public static final Logger LOGGER=LoggerFactory.getLogger(MOD_ID);
 private static <T extends Item> T item(String name,Function<Item.Properties,T> factory,Item.Properties props){
  ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,Identifier.fromNamespaceAndPath(MOD_ID,name));
  T value=factory.apply(props.setId(key)); Registry.register(BuiltInRegistries.ITEM,key,value); return value;
 }
 private static Block block(String name,BlockBehaviour.Properties props){
  Identifier id=Identifier.fromNamespaceAndPath(MOD_ID,name);
  ResourceKey<Block> bk=ResourceKey.create(Registries.BLOCK,id);
  Block b=new Block(props.setId(bk)); Registry.register(BuiltInRegistries.BLOCK,bk,b);
  ResourceKey<Item> ik=ResourceKey.create(Registries.ITEM,id);
  Registry.register(BuiltInRegistries.ITEM,ik,new BlockItem(b,new Item.Properties().useBlockDescriptionPrefix().setId(ik)));
  return b;
 }
 @Override public void onInitialize(){
  Item shard=item("abyssal_shard",Item::new,new Item.Properties());
  Item pearl=item("abyssal_pearl",Item::new,new Item.Properties().rarity(Rarity.UNCOMMON));
  Item gel=item("biolume_gel",Item::new,new Item.Properties());
  Item crystal=item("pressure_crystal",Item::new,new Item.Properties().rarity(Rarity.RARE));
  Item compass=item("echo_compass",Item::new,new Item.Properties().stacksTo(1));
  Item tonic=item("deepwater_tonic",Item::new,new Item.Properties().stacksTo(16).component(DataComponents.CONSUMABLE,
   Consumables.defaultDrink().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,1800,0),1.0F)).build()));
  Item divingHelmet=item("diving_helmet",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Item divingChestplate=item("diving_chestplate",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Item divingLeggings=item("diving_leggings",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Item divingBoots=item("diving_boots",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Block stone=block("abyssal_stone",BlockBehaviour.Properties.of().strength(3F,6F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
  Block ore=block("abyssal_crystal_ore",BlockBehaviour.Properties.of().strength(4F,6F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST));
  Block prismarine=block("luminous_prismarine",BlockBehaviour.Properties.of().strength(2F,6F).lightLevel(s->9).sound(SoundType.AMETHYST));
  Block vent=block("pressure_vent",BlockBehaviour.Properties.of().strength(3.5F,6F).requiresCorrectToolForDrops().sound(SoundType.BASALT));
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(e->{e.accept(shard);e.accept(pearl);e.accept(gel);e.accept(crystal);e.accept(compass);e.accept(tonic);});
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(e->{e.accept(stone);e.accept(ore);e.accept(prismarine);e.accept(vent);});
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e->{e.accept(divingHelmet);e.accept(divingChestplate);e.accept(divingLeggings);e.accept(divingBoots);});
  ServerTickEvents.END_WORLD_TICK.register(world -> {
   for(ServerPlayer player:world.players()){
    if(player.isInWater() && player.getItemBySlot(EquipmentSlot.HEAD).is(divingHelmet)
      && player.getItemBySlot(EquipmentSlot.CHEST).is(divingChestplate)
      && player.getItemBySlot(EquipmentSlot.LEGS).is(divingLeggings)
      && player.getItemBySlot(EquipmentSlot.FEET).is(divingBoots)){
     MobEffectInstance breathing=player.getEffect(MobEffects.WATER_BREATHING);
     if(breathing==null || breathing.getDuration()<100) player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,220,0));
    }
   }
  });
  ResourceKey<PlacedFeature> key=ResourceKey.create(Registries.PLACED_FEATURE,Identifier.fromNamespaceAndPath(MOD_ID,"abyssal_crystal_ore"));
  BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN),GenerationStep.Decoration.UNDERGROUND_ORES,key);
  LOGGER.info("ABYSSAL content registered. The deep ocean is calling...");
 }
}