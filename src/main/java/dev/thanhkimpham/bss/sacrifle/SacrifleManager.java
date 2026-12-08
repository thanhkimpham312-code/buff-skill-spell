package dev.thanhkimpham.bss.sacrifle;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import dev.thanhkimpham.bss.network.SacrifleStateS2CPayload;

/**
 * Learned is distinct from equipped. One equipped Sacrifle maximum.
 * Legacy Time Stop ownership stays readable across upgrades from 0.5.0.
 */
public final class SacrifleManager {
 private SacrifleManager(){}
 public static final int SHARED_COOLDOWN_TICKS=600; // 30s, all Sacrifles.

 /** All five share one server-authoritative, persistent cooldown. */
 public static long sharedRemainingTicks(ServerPlayer p){
  long now=p.level().getGameTime();
  long last=p.getAttachedOrElse(SacrifleData.GLOBAL_LAST,-600L);
  return Math.max(0L, SHARED_COOLDOWN_TICKS-(now-last));
 }
 public static boolean checkSharedCooldown(ServerPlayer p){
  long remaining=sharedRemainingTicks(p);
  if(remaining<=0)return true;
  p.displayClientMessage(Component.translatable(
    "sacrifle.buff_skill_spell.shared_cooldown",(remaining+19)/20),true);
  return false;
 }
 public static void markSharedCast(ServerPlayer p){
  p.setAttached(SacrifleData.GLOBAL_LAST,p.level().getGameTime());
 }

 public static boolean owns(ServerPlayer p,SacrifleType type){
  if(type==SacrifleType.TIME_STOP){
   return Boolean.TRUE.equals(p.getAttachedOrElse(SacrifleData.OWNED,false));
  }
  return Boolean.TRUE.equals(p.getAttachedOrElse(SacrifleData.NEW_OWNED,Map.of()).get(type.key()));
 }
 public static SacrifleType selected(ServerPlayer p){
  String key=p.getAttachedOrElse(SacrifleData.EQUIPPED,"");
  // Upgrade 0.5.0 saves: original Time Stop automatically remains equipped.
  if(key.isEmpty()&&owns(p,SacrifleType.TIME_STOP)){
   p.setAttached(SacrifleData.EQUIPPED,SacrifleType.TIME_STOP.key());
   key=SacrifleType.TIME_STOP.key();
  }
  for(SacrifleType s:SacrifleType.values())
   if(key.equals(s.key())&&owns(p,s))return s;
  return null;
 }
 public static boolean equipped(ServerPlayer p,SacrifleType type){
  return selected(p)==type;
 }
 public static boolean learn(ServerPlayer p,SacrifleType type){
  if(owns(p,type))return false;
  if(type==SacrifleType.TIME_STOP)p.setAttached(SacrifleData.OWNED,true);
  else{
   Map<String,Boolean> updated=new HashMap<>(p.getAttachedOrElse(SacrifleData.NEW_OWNED,Map.of()));
   updated.put(type.key(),true);
   p.setAttached(SacrifleData.NEW_OWNED,Map.copyOf(updated));
  }
  if(selected(p)==null)p.setAttached(SacrifleData.EQUIPPED,type.key());
  TimeStopManager.applyPenalty(p);
  sync(p);return true;
 }
 public static boolean toggle(ServerPlayer p,int index){
  SacrifleType target=SacrifleType.fromIndex(index);
  if(target==null||!owns(p,target))return false;
  if(TimeStopManager.casting(p)||TimeStopManager.activeCaster(p)||SacrifleEngine.busy(p)||
     TimeStopManager.frozen((net.minecraft.server.level.ServerLevel)p.level(),p)){
   p.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.busy"),true);
   return false;
  }
  p.setAttached(SacrifleData.EQUIPPED,equipped(p,target)?"none":target.key());
  TimeStopManager.applyPenalty(p);
  sync(p);return true;
 }
 public static void cast(ServerPlayer p){
  // Stunned opponents cannot bypass immobilization using Sacrifile packets.
  if(dev.thanhkimpham.bss.skill.StunManager.stunned(p))return;
  SacrifleType chosen=selected(p);
  if(chosen==null){
   p.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.none"),true);
   return;
  }
  if(chosen==SacrifleType.TIME_STOP)TimeStopManager.request(p);
  else SacrifleEngine.cast(p,chosen);
 }
 public static boolean healingBlocked(ServerPlayer p){return false;}
 public static float healingMultiplier(ServerPlayer p){return 1f;}
 public static void sync(ServerPlayer p){
  StringBuilder bits=new StringBuilder();
  for(SacrifleType s:SacrifleType.values())bits.append(owns(p,s)?'1':'0');
  SacrifleType selected=selected(p);
  ServerPlayNetworking.send(p,new SacrifleStateS2CPayload(
   bits.toString(),selected==null?-1:selected.ordinal()));
 }
}
