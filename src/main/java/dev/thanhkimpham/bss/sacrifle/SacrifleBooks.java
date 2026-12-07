package dev.thanhkimpham.bss.sacrifle;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/** Independent 50% chance for one random Sacrifle book in eligible structure chests. */
public final class SacrifleBooks {
 private SacrifleBooks(){}
 public static void register(){
  LootTableEvents.MODIFY.register((key,builder,source,registries)->{
   if(!source.isBuiltin()||!key.identifier().getPath().startsWith("chests/"))return;
   LootPool.Builder pool=LootPool.lootPool()
      .when(LootItemRandomChanceCondition.randomChance(0.50f));
   for(SacrifleType type:SacrifleType.values()){
    Item book=SacrifleSigils.book(type);
    pool.add(LootItem.lootTableItem(book).setWeight(1));
   }
   builder.withPool(pool);
  });
 }
}
