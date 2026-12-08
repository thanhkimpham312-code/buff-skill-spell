package dev.thanhkimpham.bss.creative;

import dev.thanhkimpham.bss.BuffSkillSpellMod;
import dev.thanhkimpham.bss.spell.SpellBooks;
import dev.thanhkimpham.bss.sacrifle.SacrifleSigils;
import dev.thanhkimpham.bss.sacrifle.SacrifleType;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

/** One dedicated Creative tab plus discoverability in Ingredients/Search. */
public final class CreativeBooks {
 private CreativeBooks(){}
 private static final ResourceKey<CreativeModeTab> TAB_KEY=ResourceKey.create(
   BuiltInRegistries.CREATIVE_MODE_TAB.key(),
   Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"arcane_books"));
 private static CreativeModeTab tab(){
  return FabricItemGroup.builder()
    .title(Component.translatable("itemGroup.buff_skill_spell.arcane_books"))
    .icon(()->new ItemStack(SacrifleSigils.book(SacrifleType.TIME_STOP)))
    .displayItems((context,out)->{
        for(var item:SpellBooks.all())out.accept(item);
        for(SacrifleType type:SacrifleType.values())
            out.accept(SacrifleSigils.book(type));
    })
    .build();
 }
 public static void register(){
  Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,TAB_KEY,tab());
  ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries->{
      for(var item:SpellBooks.all())entries.accept(item);
      for(SacrifleType type:SacrifleType.values())
          entries.accept(SacrifleSigils.book(type));
  });
 }
}
