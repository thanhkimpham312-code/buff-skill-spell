package dev.thanhkimpham.bss.sacrifle;

import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Legacy sigil IDs are retained: these items are Sacrifle books in loot. */
public final class SacrifleSigils {
 private SacrifleSigils(){}
 private static Item register(SacrifleType type){
  Identifier id=Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,type.key()+"_sigil");
  ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,id);
  return Registry.register(BuiltInRegistries.ITEM,key,new Sigil(type,
   new Item.Properties().setId(key).stacksTo(1)));
 }
 private static final Item WORLD=register(SacrifleType.WORLD_SPLITTER);
 private static final Item MIRROR=register(SacrifleType.MIRROR_WORLD);
 private static final Item FATE=register(SacrifleType.FATE_REVERSAL);
 private static final Item HOLLOW=register(SacrifleType.HOLLOW_CROWN);
 public static void register(){WORLD.toString();MIRROR.toString();FATE.toString();HOLLOW.toString();}
 public static Item book(SacrifleType type){
  return switch(type){
   case TIME_STOP -> TimeStopSigil.book();
   case WORLD_SPLITTER -> WORLD;
   case MIRROR_WORLD -> MIRROR;
   case FATE_REVERSAL -> FATE;
   case HOLLOW_CROWN -> HOLLOW;
  };
 }
 private static final class Sigil extends Item {
  private final SacrifleType type;
  private Sigil(SacrifleType type,Properties properties){super(properties);this.type=type;}
  @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
   if(level.isClientSide())return InteractionResult.SUCCESS;
   if(!(player instanceof ServerPlayer server))return InteractionResult.PASS;
   if(!SacrifleManager.learn(server,type)){
    server.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.already_known"),true);
    return InteractionResult.FAIL;
   }
   if(!server.isCreative())player.getItemInHand(hand).shrink(1);
   server.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.learned_other",
    Component.translatable(type.title())),false);
   return InteractionResult.SUCCESS;
  }
 }
}
