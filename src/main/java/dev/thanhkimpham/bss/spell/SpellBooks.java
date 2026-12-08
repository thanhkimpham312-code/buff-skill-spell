package dev.thanhkimpham.bss.spell;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
public final class SpellBooks {
 private SpellBooks(){}
 private static final Map<SpellType,Item> BOOKS=new EnumMap<>(SpellType.class);
 public static java.util.Collection<Item> all(){return java.util.List.copyOf(BOOKS.values());}
 public static Item book(SpellType type){return BOOKS.get(type);}
 public static void register(){
  for(SpellType spell:SpellType.values()){
   Identifier id=Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,spell.key()+"_spellbook");
   ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,id);
   BOOKS.put(spell,Registry.register(BuiltInRegistries.ITEM,key,
    new SpellBookItem(spell,new Item.Properties().setId(key).stacksTo(1))));
  }
  LootTableEvents.MODIFY.register((key,builder,source,registries)->{
   if(!source.isBuiltin()||!key.identifier().getPath().startsWith("chests/"))return;
   LootPool.Builder pool=LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(0.70f));
   for(Item book:BOOKS.values())pool.add(LootItem.lootTableItem(book).setWeight(1));
   builder.withPool(pool);
  });
 }
}
