package dev.thanhkimpham.bss.spell;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import dev.thanhkimpham.bss.network.SpellStateS2CPayload;
public final class ManaManager {
 private ManaManager(){}
 private static final Map<UUID,Integer> SELECTED=new HashMap<>();
 public static boolean knows(ServerPlayer p,SpellType s){
  return Boolean.TRUE.equals(p.getAttachedOrElse(SpellData.UNLOCKED,Map.of()).get(s.key()));
 }
 public static int count(ServerPlayer p){
  int n=0;for(SpellType s:SpellType.values())if(knows(p,s))n++;return n;
 }
 public static float maximum(ServerPlayer p){return 100f+12f*count(p);}
 public static float mana(ServerPlayer p){return Math.max(0f,Math.min(maximum(p),p.getAttachedOrElse(SpellData.MANA,100f)));}
 public static boolean unlock(ServerPlayer p,SpellType s){
  if(knows(p,s))return false;
  float before=mana(p);
  Map<String,Boolean> map=new HashMap<>(p.getAttachedOrElse(SpellData.UNLOCKED,Map.of()));
  map.put(s.key(),true);p.setAttached(SpellData.UNLOCKED,Map.copyOf(map));
  p.setAttached(SpellData.MANA,Math.min(maximum(p),before+12f));
  if(!s.passive()&&selected(p)==null)SELECTED.put(p.getUUID(),s.ordinal());
  sync(p);return true;
 }
 public static void clear(ServerPlayer p){SELECTED.remove(p.getUUID());}
 public static SpellType selected(ServerPlayer p){
  SpellType s=SpellType.fromIndex(SELECTED.getOrDefault(p.getUUID(),-1));
  if(s!=null&&!s.passive()&&knows(p,s))return s;
  for(SpellType choice:SpellType.values())if(!choice.passive()&&knows(p,choice)){
   SELECTED.put(p.getUUID(),choice.ordinal());return choice;
  }
  return null;
 }
 public static void next(ServerPlayer p){
  SpellType current=selected(p);int start=current==null?-1:current.ordinal();
  SpellType[] all=SpellType.values();
  for(int i=1;i<=all.length;i++){
   SpellType s=all[(start+i+all.length)%all.length];
   if(!s.passive()&&knows(p,s)){
    SELECTED.put(p.getUUID(),s.ordinal());
    p.displayClientMessage(Component.translatable("spell.buff_skill_spell.selected",
      Component.translatable(s.nameKey())),true);
    sync(p);return;
   }
  }
  p.displayClientMessage(Component.translatable("spell.buff_skill_spell.no_spell"),true);
 }
 public static boolean spend(ServerPlayer p,int cost){
  if(cost<0||mana(p)<cost)return false;
  p.setAttached(SpellData.MANA,mana(p)-cost);
  sync(p);return true;
 }
 public static void tick(ServerPlayer p){
  if(!p.isAlive())return;
  float max=maximum(p),now=mana(p);
  if(now<max)p.setAttached(SpellData.MANA,Math.min(max,now+0.08f+0.025f*count(p)));
  if(p.tickCount%10==0)sync(p);
 }
 public static void sync(ServerPlayer p){
  StringBuilder flags=new StringBuilder();
  for(SpellType s:SpellType.values())flags.append(knows(p,s)?'1':'0');
  SpellType selected=selected(p);
  ServerPlayNetworking.send(p,new SpellStateS2CPayload(
   flags.toString(),mana(p),maximum(p),selected==null?-1:selected.ordinal()));
 }
}
