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
  Item waterStone=item("water_stone",Item::new,new Item.Properties().rarity(Rarity.UNCOMMON));
  Item compass=item("echo_compass",EchoCompassItem::new,new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
  Item tonic=item("deepwater_tonic",Item::new,new Item.Properties().stacksTo(16).component(DataComponents.CONSUMABLE,
   Consumables.defaultDrink()
    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,1800,0),1.0F))
    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER,600,0),1.0F))
    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,600,0),1.0F)).build()));
  Item helmet=item("diving_helmet",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Item chest=item("diving_chestplate",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Item legs=item("diving_leggings",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Item boots=item("diving_boots",Item::new,new Item.Properties().humanoidArmor(AbyssalArmorMaterial.INSTANCE,ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(AbyssalArmorMaterial.BASE_DURABILITY)));
  Block stone=block("abyssal_stone",BlockBehaviour.Properties.of().strength(3F,6F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
  Block ore=block("abyssal_crystal_ore",BlockBehaviour.Properties.of().strength(4F,6F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST));
  Block waterStoneOre=block("water_stone_ore",BlockBehaviour.Properties.of().strength(4.5F,6F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
  Block prismarine=block("luminous_prismarine",BlockBehaviour.Properties.of().strength(2F,6F).lightLevel(s->9).sound(SoundType.AMETHYST));
  Block vent=block("pressure_vent",BlockBehaviour.Properties.of().strength(3.5F,6F).requiresCorrectToolForDrops().sound(SoundType.BASALT));
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(e->{e.accept(shard);e.accept(pearl);e.accept(gel);e.accept(crystal);e.accept(waterStone);e.accept(compass);e.accept(tonic);});
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(e->{e.accept(stone);e.accept(ore);e.accept(waterStoneOre);e.accept(prismarine);e.accept(vent);});
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e->{e.accept(helmet);e.accept(chest);e.accept(legs);e.accept(boots);});
  ServerTickEvents.END_WORLD_TICK.register(world->{for(ServerPlayer player:world.players()){
   boolean fullSet=player.getItemBySlot(EquipmentSlot.HEAD).is(helmet)
    &&player.getItemBySlot(EquipmentSlot.CHEST).is(chest)
    &&player.getItemBySlot(EquipmentSlot.LEGS).is(legs)
    &&player.getItemBySlot(EquipmentSlot.FEET).is(boots);
   if(player.isInWater()&&fullSet){
    refresh(player,MobEffects.WATER_BREATHING);
    refresh(player,MobEffects.CONDUIT_POWER);
    refresh(player,MobEffects.DOLPHINS_GRACE);
   }else if(player.isInWater()&&player.getY()<-40){
    refresh(player,MobEffects.MINING_FATIGUE);
    refresh(player,MobEffects.SLOWNESS);
   }
  }});
  addOceanFeature("abyssal_island_core");
  addOceanFeature("luminous_island_patches");
  addOceanFeature("water_stone_ore");
  addOceanFeature("abyssal_crystal_ore");
  addOceanFeature("abyssal_stone");
  addOceanFeature("luminous_prismarine");
  addOceanFeature("pressure_vent");
  LOGGER.info("ABYSSAL content registered. The deep ocean is calling...");
 }
 private static void addOceanFeature(String name){
  ResourceKey<PlacedFeature> key=ResourceKey.create(Registries.PLACED_FEATURE,Identifier.fromNamespaceAndPath(MOD_ID,name));
  BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN),GenerationStep.Decoration.UNDERGROUND_ORES,key);
 }
 private static void refresh(ServerPlayer player,net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect){
  MobEffectInstance current=player.getEffect(effect);
  if(current==null||current.getDuration()<100)player.addEffect(new MobEffectInstance(effect,220,0));
 }
}