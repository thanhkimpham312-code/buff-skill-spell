package dev.thanhkimpham.bss.spell;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import dev.thanhkimpham.bss.network.SpellStateS2CPayload;
import dev.thanhkimpham.bss.sacrifle.SacrifleManager;
import dev.thanhkimpham.bss.sacrifle.SacrifleType;

/**
 * All Spell equipment validation is server-authoritative.
 * Learned spells can be unlimited; EQUIPPED is capped at 3, INCLUDING passives.
 */
public final class ManaManager {
 private ManaManager(){}
 public static final int MAX_SLOTS=3;
 private static final Map<UUID,Integer> SELECTED=new HashMap<>();

 public static boolean knows(ServerPlayer p,SpellType s){
  return Boolean.TRUE.equals(p.getAttachedOrElse(SpellData.UNLOCKED,Map.of()).get(s.key()));
 }
 public static List<String> slots(ServerPlayer p){
  List<String> raw=p.getAttachedOrElse(SpellData.EQUIPPED,List.of());
  List<String> safe=new ArrayList<>(MAX_SLOTS);
  for(String name:raw){
   if(safe.size()>=MAX_SLOTS)break;
   for(SpellType type:SpellType.values()){
    if(type.key().equals(name)&&knows(p,type)&&!safe.contains(name))safe.add(name);
   }
  }
  return List.copyOf(safe);
 }
 public static boolean equipped(ServerPlayer p,SpellType s){
  return knows(p,s)&&slots(p).contains(s.key());
 }
 public static SpellType spellInSlot(ServerPlayer p,int index){
  if(index<0||index>=MAX_SLOTS)return null;
  List<String> names=slots(p);
  if(index>=names.size())return null;
  for(SpellType spell:SpellType.values())
   if(spell.key().equals(names.get(index))&&equipped(p,spell))return spell;
  return null;
 }
 public static boolean toggle(ServerPlayer p,int index){
  SpellType type=SpellType.fromIndex(index);
  if(type==null||!knows(p,type))return false;
  List<String> current=new ArrayList<>(slots(p));
  if(current.contains(type.key())){
   current.remove(type.key());
  }else{
   if(current.size()>=MAX_SLOTS){
    p.displayClientMessage(Component.translatable("spell.buff_skill_spell.slots_full"),true);
    return false;
   }
   current.add(type.key());
  }
  p.setAttached(SpellData.EQUIPPED,List.copyOf(current));
  selected(p);
  sync(p);return true;
 }
 public static int count(ServerPlayer p){
  int n=0;for(SpellType s:SpellType.values())if(knows(p,s))n++;return n;
 }
 public static float maximum(ServerPlayer p){
  // 2x per learned spell, capped before Sacrifle penalties.
  float base=(float)Math.min(1000d,100d*Math.pow(2d,count(p)));
  // Sacrifles are rare, but none imposes a mana/stat debt anymore.
  return base;
 }
 public static float mana(ServerPlayer p){
  return Math.max(0f,Math.min(maximum(p),p.getAttachedOrElse(SpellData.MANA,100f)));
 }
 public static boolean unlock(ServerPlayer p,SpellType s){
  if(knows(p,s))return false;
  float before=mana(p);
  Map<String,Boolean> map=new HashMap<>(p.getAttachedOrElse(SpellData.UNLOCKED,Map.of()));
  map.put(s.key(),true);p.setAttached(SpellData.UNLOCKED,Map.copyOf(map));
  p.setAttached(SpellData.MANA,Math.min(maximum(p),before*2f));
  sync(p);return true;
 }
 public static void clear(ServerPlayer p){SELECTED.remove(p.getUUID());}
 public static SpellType selected(ServerPlayer p){
  SpellType s=SpellType.fromIndex(SELECTED.getOrDefault(p.getUUID(),-1));
  if(s!=null&&!s.passive()&&equipped(p,s))return s;
  for(SpellType candidate:SpellType.values())if(!candidate.passive()&&equipped(p,candidate)){
   SELECTED.put(p.getUUID(),candidate.ordinal());return candidate;
  }
  SELECTED.remove(p.getUUID());return null;
 }
 public static void next(ServerPlayer p){
  SpellType current=selected(p);int start=current==null?-1:current.ordinal();
  SpellType[] all=SpellType.values();
  for(int i=1;i<=all.length;i++){
   SpellType s=all[(start+i+all.length)%all.length];
   if(!s.passive()&&equipped(p,s)){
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
 /** Movement-powered spells can charge fractional mana, without HUD spam. */
 public static boolean spendFraction(ServerPlayer p,float amount){
  if(amount<0f||!Float.isFinite(amount)||mana(p)+0.0001f<amount)return false;
  p.setAttached(SpellData.MANA,Math.max(0f,mana(p)-amount));
  return true;
 }
 public static void tick(ServerPlayer p){
  if(!p.isAlive())return;
  float max=maximum(p),now=mana(p);
  if(now<max){
   float regen=(float)(Math.min(20d,5.0d*Math.pow(1.5d,count(p)))/20d);
   p.setAttached(SpellData.MANA,Math.min(max,now+regen));
  }
  if(p.tickCount%10==0)sync(p);
 }
 public static void sync(ServerPlayer p){
  StringBuilder known=new StringBuilder();
  for(SpellType s:SpellType.values())known.append(knows(p,s)?'1':'0');
  String equipped=String.join(",",slots(p));
  SpellType selected=selected(p);
  ServerPlayNetworking.send(p,new SpellStateS2CPayload(
   known.toString(),equipped,mana(p),maximum(p),
   selected==null?-1:selected.ordinal(),SpellEngine.cooldowns(p)));
 }
}
