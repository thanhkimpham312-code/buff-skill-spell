package dev.thanhkimpham.bss.sacrifle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.thanhkimpham.bss.spell.ManaManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * First-pass World Splitter and Mirror World implementations.
 * Mirror World is a bounded, damage-isolated IN-WORLD arena, not a new dimension.
 */
public final class SacrifleEngine {
 private SacrifleEngine(){}

 private static final int SPLIT_CHANNEL=100; // 5s
 private static final int MIRROR_CHANNEL=140; // 7s
 private static final int SPLIT_COOLDOWN=30000; // 25m
 private static final int MIRROR_COOLDOWN=24000; // 20m
 private static final int SPLIT_XP_COST=250;
 private static final int MIRROR_DURATION=400; // 20s

 private record Channel(SacrifleType type,ResourceKey<Level> world,Vec3 origin,
                       float yaw,float pitch,long finishes,UUID target){}
 private static final class Duel {
  final UUID caster,target;
  final ResourceKey<Level> world;
  final Vec3 center,casterOrigin,targetOrigin;
  final long end;
  Duel(ServerPlayer p,LivingEntity enemy,long end){
   this.caster=p.getUUID();this.target=enemy.getUUID();
   this.world=p.level().dimension();this.center=p.position();
   this.casterOrigin=p.position();this.targetOrigin=enemy.position();this.end=end;
  }
 }
 private static final Map<UUID,Channel> CHANNELS=new HashMap<>();
 private static final Map<UUID,Duel> DUELS=new HashMap<>();

 public static boolean channeling(ServerPlayer p){
  return CHANNELS.containsKey(p.getUUID());
 }

 public static boolean busy(ServerPlayer p){
  if(CHANNELS.containsKey(p.getUUID()))return true;
  for(Duel duel:DUELS.values())
   if(duel.caster.equals(p.getUUID())||duel.target.equals(p.getUUID()))return true;
  return false;
 }

 public static void cast(ServerPlayer p,SacrifleType type){
  if(type==SacrifleType.TIME_STOP)return;
  if(!SacrifleManager.equipped(p,type)||!p.isAlive()||p.isSpectator()
    ||TimeStopManager.casting(p)||busy(p))return;
  if(!(p.level() instanceof ServerLevel level))return;
  if(TimeStopManager.frozen(level,p))return;

  long now=level.getGameTime();
  long last=p.getAttachedOrElse(type==SacrifleType.WORLD_SPLITTER?
   SacrifleData.WORLD_LAST:SacrifleData.MIRROR_LAST,
   type==SacrifleType.WORLD_SPLITTER?-(long)SPLIT_COOLDOWN:-(long)MIRROR_COOLDOWN);
  int cool=type==SacrifleType.WORLD_SPLITTER?SPLIT_COOLDOWN:MIRROR_COOLDOWN;
  if(now-last<cool){
   p.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.cooldown",
       (cool-(now-last)+1199)/1200),true);
   return;
  }
  if(type==SacrifleType.WORLD_SPLITTER&&p.totalExperience<SPLIT_XP_COST){
   tell(p,"sacrifle.buff_skill_spell.needs_xp");
   return;
  }
  int manaCost=(int)Math.ceil(ManaManager.maximum(p)*
    (type==SacrifleType.WORLD_SPLITTER?0.6:0.7));
  if(ManaManager.mana(p)<manaCost){
   tell(p,"sacrifle.buff_skill_spell.not_enough_mana");return;
  }

  LivingEntity enemy=type==SacrifleType.MIRROR_WORLD?lookingAt(p,8):null;
  if(type==SacrifleType.MIRROR_WORLD&&(enemy==null||inDuel(enemy))){
   tell(p,"sacrifle.buff_skill_spell.no_target");return;
  }
  CHANNELS.put(p.getUUID(),new Channel(type,level.dimension(),p.position(),
    p.getYRot(),p.getXRot(),now+(type==SacrifleType.WORLD_SPLITTER?
        SPLIT_CHANNEL:MIRROR_CHANNEL),enemy==null?null:enemy.getUUID()));
  broadcast(p,"sacrifle.buff_skill_spell.warning_other");
 }

 private static LivingEntity lookingAt(ServerPlayer p,double radius){
  Vec3 eye=p.getEyePosition(),forward=p.getLookAngle();
  List<LivingEntity> list=p.level().getEntitiesOfClass(LivingEntity.class,
    p.getBoundingBox().inflate(radius),
    e->e.isAlive()&&e!=p&&!inDuel(e));
  LivingEntity best=null;
  double bestDistance=Double.POSITIVE_INFINITY;
  for(LivingEntity e:list){
   Vec3 difference=e.getEyePosition().subtract(eye);
   if(difference.lengthSqr()>radius*radius||difference.lengthSqr()<0.01)continue;
   if(difference.normalize().dot(forward)<0.82)continue;
   double distance=e.distanceToSqr(p);
   if(distance<bestDistance){bestDistance=distance;best=e;}
  }
  return best;
 }
 private static boolean inDuel(Entity e){
  for(Duel d:DUELS.values())if(e.getUUID().equals(d.caster)
     ||e.getUUID().equals(d.target))return true;
  return false;
 }

 public static void onDisconnect(ServerPlayer p){
  CHANNELS.remove(p.getUUID());
  DUELS.values().removeIf(d->d.caster.equals(p.getUUID())
      ||d.target.equals(p.getUUID()));
 }

 /** Physical, server-validated duel isolation: outsiders cannot attack or be attacked. */
 public static boolean allowDamage(LivingEntity victim,DamageSource source){
  Entity attacker=source.getEntity();
  if(attacker instanceof ServerPlayer caster&&CHANNELS.containsKey(caster.getUUID()))
   return false;
  for(Duel d:DUELS.values()){
   boolean victimInside=d.caster.equals(victim.getUUID())||d.target.equals(victim.getUUID());
   boolean attackerInside=attacker!=null&&(d.caster.equals(attacker.getUUID())
     ||d.target.equals(attacker.getUUID()));
   if(victimInside||attackerInside){
    // The two duelists alone can damage each other.
    return victimInside&&attackerInside&&attacker!=victim;
   }
  }
  return true;
 }

 public static void tick(MinecraftServer server){
  Iterator<Map.Entry<UUID,Channel>> it=CHANNELS.entrySet().iterator();
  while(it.hasNext()){
   Map.Entry<UUID,Channel> entry=it.next();
   ServerPlayer p=server.getPlayerList().getPlayer(entry.getKey());
   Channel ch=entry.getValue();
   if(p==null||!p.isAlive()||p.level().dimension()!=ch.world){
    it.remove();continue;
   }
   ServerLevel level=(ServerLevel)p.level();
   long now=level.getGameTime();
   if(now<ch.finishes){
    p.teleportTo(level,ch.origin.x,ch.origin.y,ch.origin.z,
      Set.of(),ch.yaw,ch.pitch,false);
    p.setDeltaMovement(Vec3.ZERO);
    p.fallDistance=0;
    if(now%10==0){
     effect(level,ch.origin,ParticleTypes.REVERSE_PORTAL,35);
     if(now%20==0)broadcast(p,"sacrifle.buff_skill_spell.warning_other");
    }
    continue;
   }
   it.remove();
   if(!SacrifleManager.equipped(p,ch.type))continue;
   int manaCost=(int)Math.ceil(ManaManager.maximum(p)*
     (ch.type==SacrifleType.WORLD_SPLITTER?0.6:0.7));
   if(ManaManager.mana(p)<manaCost){
    tell(p,"sacrifle.buff_skill_spell.cancelled");continue;
   }
   if(ch.type==SacrifleType.WORLD_SPLITTER){
    if(p.totalExperience<SPLIT_XP_COST){tell(p,"sacrifle.buff_skill_spell.needs_xp");continue;}
    p.giveExperiencePoints(-SPLIT_XP_COST);
    ManaManager.spend(p,manaCost);
    p.setAttached(SacrifleData.WORLD_LAST,now);
    p.setAttached(SacrifleData.WORLD_HEAL_LOCK,now+600);
    splitter(p,level);
   }else if(ch.type==SacrifleType.MIRROR_WORLD){
    Entity target=ch.target==null?null:level.getEntity(ch.target);
    if(!(target instanceof LivingEntity living)||!living.isAlive()
        ||living.distanceToSqr(p)>64||inDuel(living)){
     tell(p,"sacrifle.buff_skill_spell.cancelled");continue;
    }
    ManaManager.spend(p,manaCost);
    p.setAttached(SacrifleData.MIRROR_LAST,now);
    DUELS.put(p.getUUID(),new Duel(p,living,now+MIRROR_DURATION));
    effect(level,p.position(),ParticleTypes.PORTAL,70);
   }
   broadcast(p,"sacrifle.buff_skill_spell.activated");
  }

  Iterator<Map.Entry<UUID,Duel>> duelIterator=DUELS.entrySet().iterator();
  while(duelIterator.hasNext()){
   Duel d=duelIterator.next().getValue();
   ServerLevel level=server.getLevel(d.world);
   if(level==null){duelIterator.remove();continue;}
   ServerPlayer caster=server.getPlayerList().getPlayer(d.caster);
   Entity e=level.getEntity(d.target);
   LivingEntity target=e instanceof LivingEntity l?l:null;
   if(caster==null||caster.level()!=level||!caster.isAlive()
       ||target==null||!target.isAlive()||level.getGameTime()>=d.end){
    duelIterator.remove();
    if(caster!=null&&caster.level()==level){
     caster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,600,1));
     caster.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,600,1));
     if(caster.isAlive())teleport(caster,level,d.casterOrigin);
    }
    if(target!=null&&target.isAlive())teleport(target,level,d.targetOrigin);
    continue;
   }

   // Spectral boundary is enforced on the server; it is not a separate world.
   if(caster.distanceToSqr(d.center)>64)teleport(caster,level,d.center);
   if(target.distanceToSqr(d.center)>64)
    teleport(target,level,d.center.add(3,0,0));
   if(level.getGameTime()%5==0){
    for(int step=0;step<12;step++){
     double angle=step*Math.PI/6;
     double x=d.center.x+Math.cos(angle)*8;
     double z=d.center.z+Math.sin(angle)*8;
     level.sendParticles(ParticleTypes.PORTAL,x,d.center.y+1,z,6,0.15,1.0,0.15,0.05);
    }
   }
  }
 }

 private static void splitter(ServerPlayer p,ServerLevel level){
  Vec3 forward=p.getLookAngle().normalize();
  Vec3 start=p.getEyePosition();
  for(LivingEntity target:level.getEntitiesOfClass(LivingEntity.class,
      p.getBoundingBox().inflate(34),e->e.isAlive()&&e!=p)){
   Vec3 to=target.getEyePosition().subtract(start);
   double along=to.dot(forward);
   if(along<0||along>30)continue;
   double sideways=to.subtract(forward.scale(along)).length();
   if(sideways>2.4)continue;
   target.hurtServer(level,p.damageSources().playerAttack(p),26f);
   target.push(forward.x*1.8,0.35,forward.z*1.8);
  }
  for(int i=0;i<=30;i+=2){
   Vec3 pos=start.add(forward.scale(i));
   level.sendParticles(ParticleTypes.END_ROD,pos.x,pos.y,pos.z,
     14,0.45,0.6,0.45,0.16);
   level.sendParticles(ParticleTypes.CRIT,pos.x,pos.y,pos.z,
     10,0.7,0.8,0.7,0.09);
  }
 }

 private static void teleport(Entity entity,ServerLevel level,Vec3 pos){
  entity.teleportTo(level,pos.x,pos.y,pos.z,
    Set.of(),entity.getYRot(),entity.getXRot(),false);
 }
 private static void effect(ServerLevel level,Vec3 pos,
    net.minecraft.core.particles.ParticleOptions particle,int count){
  level.sendParticles(particle,pos.x,pos.y+1.2,pos.z,count,2.5,1.6,2.5,0.06);
 }
 private static void tell(ServerPlayer p,String key){
  p.displayClientMessage(Component.translatable(key),true);
 }
 private static void broadcast(ServerPlayer p,String key){
  ServerLevel level=(ServerLevel)p.level();
  for(ServerPlayer other:level.getServer().getPlayerList().getPlayers())
   if(other.level()==level&&other.distanceToSqr(p)<48*48)
    other.displayClientMessage(Component.translatable(key,p.getName()),true);
 }
}
