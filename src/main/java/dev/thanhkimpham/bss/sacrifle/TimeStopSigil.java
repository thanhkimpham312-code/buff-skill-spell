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
/** Test item, not worldgen loot; Sacrifle acquisition will be designed separately. */
public final class TimeStopSigil extends Item {
 private TimeStopSigil(Properties props){super(props);}
 private static final Item INSTANCE;
 static {
  Identifier id=Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"time_stop_sigil");
  ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,id);
  INSTANCE=Registry.register(BuiltInRegistries.ITEM,key,new TimeStopSigil(
     new Item.Properties().setId(key).stacksTo(1)));
 }
 public static void register(){INSTANCE.toString();}
 @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
  if(level.isClientSide())return InteractionResult.SUCCESS;
  if(!(player instanceof ServerPlayer p))return InteractionResult.PASS;
  if(TimeStopManager.owns(p)){
   p.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.already_known"),true);
   return InteractionResult.FAIL;
  }
  p.setAttached(SacrifleData.OWNED,true);
  TimeStopManager.applyPenalty(p);
  if(!p.isCreative())player.getItemInHand(hand).shrink(1);
  p.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.learned"),false);
  return InteractionResult.SUCCESS;
 }
}
