package dev.thanhkimpham.bss.sacrifle;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import dev.thanhkimpham.bss.spell.ManaManager;
import dev.thanhkimpham.bss.spell.SpellData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Time Stop, the first Sacrifle. No other proposed Sacrifles are enabled. */
public final class TimeStopManager {
 private TimeStopManager(){}
 public static final int CAST_TICKS=160;  // 8 seconds, immobilized
 public static final int STOP_TICKS=200;  // 10 seconds
 public static final int COOLDOWN_TICKS=36000; // 30 minutes
 private static final Identifier HP_MODIFIER=Identifier.fromNamespaceAndPath(
  BuffSkillSpellMod.MOD_ID,"sacrifle/time_stop_health");
 private record Cast(ResourceKey<Level> world,Vec3 position,float yaw,float pitch,long finish){}
 private record Pose(ResourceKey<Level> world,Vec3 position,float yaw,float pitch){}
 private static final class Stop {
  final UUID caster;
  volatile int remainingTicks;
  final Map<UUID,Pose> frozenPlayers=new HashMap<>();
  Stop(ServerPlayer p){caster=p.getUUID();remainingTicks=STOP_TICKS+1;}
 }
 private static final Map<UUID,Cast> CASTS=new HashMap<>();
 private static final Map<ResourceKey<Level>,Stop> STOPS=new ConcurrentHashMap<>();

 public static boolean owns(ServerPlayer p){
  return Boolean.TRUE.equals(p.getAttachedOrElse(SacrifleData.OWNED,false));
 }
 public static boolean casting(ServerPlayer p){return CASTS.containsKey(p.getUUID());}
 public static boolean activeCaster(ServerPlayer p){
  if(!(p.level() instanceof ServerLevel level))return false;
  for(Stop stop:STOPS.values())
   if(stop.caster.equals(p.getUUID())&&stop.remainingTicks>0)return true;
  return false;
 }
 public static void applyPenalty(ServerPlayer p){
  AttributeInstance hp=p.getAttribute(Attributes.MAX_HEALTH);
  if(hp==null)return;
  AttributeModifier previous=hp.getModifier(HP_MODIFIER);
  if(!SacrifleManager.equipped(p,SacrifleType.TIME_STOP)){
   if(previous!=null)hp.removeModifier(HP_MODIFIER);
   return;
  }
  if(previous==null||previous.amount()!=-8d){
   if(previous!=null)hp.removeModifier(HP_MODIFIER);
   hp.addTransientModifier(new AttributeModifier(HP_MODIFIER,-8d,AttributeModifier.Operation.ADD_VALUE));
  }
  if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
 }

 public static void request(ServerPlayer p){
  if(!SacrifleManager.equipped(p,SacrifleType.TIME_STOP)){
   tell(p,"sacrifle.buff_skill_spell.not_owned");return;
  }
  if(!p.isAlive()||p.isSpectator()||casting(p)||SacrifleEngine.busy(p)
     ||frozen((ServerLevel)p.level(),p))return;
  ServerLevel level=(ServerLevel)p.level();
  if(!STOPS.isEmpty()){
   tell(p,"sacrifle.buff_skill_spell.already_stopped");return;
  }
  long remaining=COOLDOWN_TICKS-(level.getGameTime()-p.getAttachedOrElse(SacrifleData.LAST_CAST,-36000L));
  if(remaining>0){
   p.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.cooldown",
     (remaining+1199)/1200),true);return;
  }
  if(ManaManager.mana(p)+0.01f<ManaManager.maximum(p)){
   tell(p,"sacrifle.buff_skill_spell.full_mana");return;
  }
  CASTS.put(p.getUUID(),new Cast(level.dimension(),p.position(),p.getYRot(),
      p.getXRot(),level.getGameTime()+CAST_TICKS));
  broadcast(p,"sacrifle.buff_skill_spell.warning");
 }

 public static void onDisconnect(ServerPlayer p){
  CASTS.remove(p.getUUID());
  STOPS.values().removeIf(s->s.caster.equals(p.getUUID()));
 }

 /** Time is stopped globally across dimensions, not just near the caster. */
 public static boolean stopped(ServerLevel level){
  return STOPS.values().stream().anyMatch(s->s.remainingTicks>0);
 }
 public static boolean anyTimeStopped(){return !STOPS.isEmpty();}
 public static ServerPlayer caster(ServerLevel level){
  if(STOPS.isEmpty())return null;
  Stop current=STOPS.values().iterator().next();
  ServerPlayer p=level.getServer().getPlayerList().getPlayer(current.caster);
  return p!=null&&p.level()==level?p:null;
 }
 public static boolean frozen(ServerLevel level,Entity entity){
  for(Stop stop:STOPS.values())
   if(stop.remainingTicks>0&&!stop.caster.equals(entity.getUUID()))return true;
  return false;
 }

 public static boolean allowDamage(LivingEntity victim,DamageSource source){
  // Channeling is risky: the caster can be hit and interrupted.
  // A channeling/frozen attacker cannot cause damage.
  if(source.getEntity() instanceof ServerPlayer caster&&casting(caster))return false;
  Entity attacker=source.getEntity();
  if(attacker!=null&&attacker.level() instanceof ServerLevel lv&&frozen(lv,attacker))return false;
  if(victim.level() instanceof ServerLevel world&&frozen(world,victim)){
   Stop state=STOPS.get(world.dimension());
   // Only the time caster can damage entities while they are frozen.
   return state!=null&&attacker!=null&&state.caster.equals(attacker.getUUID());
  }
  return true;
 }

 public static void tick(MinecraftServer server){
  CASTS.entrySet().removeIf(entry->{
   ServerPlayer p=server.getPlayerList().getPlayer(entry.getKey());
   Cast cast=entry.getValue();
   if(p==null||!p.isAlive()||p.level().dimension()!=cast.world)return true;
   ServerLevel world=(ServerLevel)p.level();
   if(world.getGameTime()<cast.finish){
    // Server-enforced channeling position. No dashes or movement allowed.
    p.teleportTo(world,cast.position.x,cast.position.y,cast.position.z,
      Set.of(),cast.yaw,cast.pitch,false);
    p.setDeltaMovement(Vec3.ZERO);
    p.fallDistance=0;
    if(world.getGameTime()%10==0){
     aura(world,cast.position,20);
     if(world.getGameTime()%20==0)broadcast(p,"sacrifle.buff_skill_spell.warning");
    }
    return false;
   }
   if(!STOPS.isEmpty()||ManaManager.mana(p)+0.01f<ManaManager.maximum(p)){
    tell(p,"sacrifle.buff_skill_spell.cancelled");return true;
   }
   p.setAttached(SpellData.MANA,0f);ManaManager.sync(p);
   p.setAttached(SacrifleData.LAST_CAST,world.getGameTime());
   Stop stop=new Stop(p);
   for(ServerPlayer other:server.getPlayerList().getPlayers()){
    if(other!=p)
     stop.frozenPlayers.put(other.getUUID(),new Pose(other.level().dimension(),
        other.position(),other.getYRot(),other.getXRot()));
   }
   STOPS.put(world.dimension(),stop);
   broadcast(p,"sacrifle.buff_skill_spell.activated");
   aura(world,p.position(),70);
   return true;
  });
  STOPS.entrySet().removeIf(entry->{
   ServerLevel level=server.getLevel(entry.getKey());
   Stop stop=entry.getValue();
   ServerPlayer caster=server.getPlayerList().getPlayer(stop.caster);
   if(level==null||caster==null||!caster.isAlive()||caster.level()!=level
       ||--stop.remainingTicks<=0){
    if(caster!=null&&caster.isAlive())
     caster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,400,1));
    if(caster!=null)tell(caster,"sacrifle.buff_skill_spell.finished");
    return true;
   }
   for(ServerPlayer other:server.getPlayerList().getPlayers()){
    if(other==caster)continue;
    Pose pose=stop.frozenPlayers.computeIfAbsent(other.getUUID(),
       u->new Pose(other.level().dimension(),other.position(),
         other.getYRot(),other.getXRot()));
    ServerLevel frozenWorld=server.getLevel(pose.world);
    if(frozenWorld==null)continue;
    other.teleportTo(frozenWorld,pose.position.x,pose.position.y,pose.position.z,
       Set.of(),pose.yaw,pose.pitch,false);
    other.setDeltaMovement(Vec3.ZERO);
   }
   if(level.getGameTime()%20==0)aura(level,caster.position(),26);
   return false;
  });
 }
 private static void tell(ServerPlayer p,String key){
  p.displayClientMessage(Component.translatable(key),true);
 }
 private static void broadcast(ServerPlayer caster,String key){
  for(ServerPlayer other:((ServerLevel)caster.level()).getServer().getPlayerList().getPlayers()){
   if(other.level()==caster.level()&&other.distanceToSqr(caster)<=48*48)
    other.displayClientMessage(Component.translatable(key, caster.getName()),true);
  }
 }
 private static void aura(ServerLevel level,Vec3 p,int count){
  level.sendParticles(ParticleTypes.END_ROD,p.x,p.y+1.2,p.z,count,2.0,1.8,2.0,0.025);
  level.sendParticles(ParticleTypes.REVERSE_PORTAL,p.x,p.y+1.2,p.z,count/2,2.4,1.1,2.4,0.1);
 }
}
