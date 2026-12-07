package dev.thanhkimpham.bss.sacrifle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.thanhkimpham.bss.spell.ManaManager;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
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
 * Five approved Sacrifles. Mirror World has an isolated, flat custom dimension
 * with separate duel arenas for multiple players and persistent return points.
 */
public final class SacrifleEngine {
 private SacrifleEngine(){}

 private static final int SPLIT_CHANNEL=100; // 5s
 private static final int MIRROR_CHANNEL=140; // 7s
 private static final int FATE_CHANNEL=120; // 6s
 private static final int HOLLOW_CHANNEL=200; // 10s
 private static final int SPLIT_COOLDOWN=30000; // 25m
 private static final int MIRROR_COOLDOWN=24000; // 20m
 private static final int FATE_COOLDOWN=24000; // 20m
 private static final int HOLLOW_COOLDOWN=30000; // 25m
 private static final int FATE_DURATION=160; // 8s
 private static final int HOLLOW_DURATION=300; // 15s
 private static final int FATE_DEBT=1800; // 90s
 private static final int FATE_XP_LEVELS=5;
 private static final int SPLIT_XP_COST=250;
 private static final int MIRROR_DURATION=400; // 20s
 private static final ResourceKey<Level> MIRROR_REALM=ResourceKey.create(
   Registries.DIMENSION,Identifier.fromNamespaceAndPath("buff_skill_spell","mirror_realm"));

 private record Channel(SacrifleType type,ResourceKey<Level> world,Vec3 origin,
                       float yaw,float pitch,long finishes,UUID target){}
 private static final class Duel {
  final UUID caster,target;
  final ResourceKey<Level> world,casterWorld,targetWorld;
  final Vec3 center,casterOrigin,targetOrigin;
  final float casterYaw,casterPitch,targetYaw,targetPitch;
  final long end;
  Duel(ServerPlayer p,LivingEntity enemy,ServerLevel mirror,Vec3 center,long end){
   this.caster=p.getUUID();this.target=enemy.getUUID();
   this.world=mirror.dimension();this.center=center;
   this.casterWorld=p.level().dimension();
   this.targetWorld=enemy.level().dimension();
   this.casterOrigin=p.position();this.targetOrigin=enemy.position();
   this.casterYaw=p.getYRot();this.casterPitch=p.getXRot();
   this.targetYaw=enemy.getYRot();this.targetPitch=enemy.getXRot();
   this.end=end;
  }
 }
 private static final Map<UUID,Channel> CHANNELS=new HashMap<>();
 private static final Map<UUID,Duel> DUELS=new HashMap<>();
 private record Fate(ResourceKey<Level> world,long until){}
 private record Crown(ResourceKey<Level> world,long until){}
 private static final Map<UUID,Fate> FATES=new HashMap<>();
 private static final Map<UUID,Crown> CROWNS=new HashMap<>();
 private static boolean reflecting;
 private static boolean weaponReady(ServerPlayer p){
  ItemStack weapon=p.getMainHandItem();
  return !weapon.isEmpty()&&(weapon.is(ItemTags.SWORDS)||weapon.is(ItemTags.AXES));
 }
 private static int cooldown(SacrifleType type){
  return switch(type){
   case WORLD_SPLITTER->SPLIT_COOLDOWN;
   case MIRROR_WORLD->MIRROR_COOLDOWN;
   case FATE_REVERSAL->FATE_COOLDOWN;
   case HOLLOW_CROWN->HOLLOW_COOLDOWN;
   default->0;
  };
 }
 private static int channelTicks(SacrifleType type){
  return switch(type){
   case WORLD_SPLITTER->SPLIT_CHANNEL;
   case MIRROR_WORLD->MIRROR_CHANNEL;
   case FATE_REVERSAL->FATE_CHANNEL;
   case HOLLOW_CROWN->HOLLOW_CHANNEL;
   default->0;
  };
 }
 private static AttachmentType<Long> cooldownAttachment(SacrifleType type){
  return switch(type){
   case WORLD_SPLITTER->SacrifleData.WORLD_LAST;
   case MIRROR_WORLD->SacrifleData.MIRROR_LAST;
   case FATE_REVERSAL->SacrifleData.FATE_LAST;
   case HOLLOW_CROWN->SacrifleData.HOLLOW_LAST;
   default->throw new IllegalArgumentException("Not an active Sacrifle");
  };
 }
 private static int manaCost(ServerPlayer p,SacrifleType type){
  double multiplier=switch(type){
   case WORLD_SPLITTER->0.60;
   case MIRROR_WORLD->0.70;
   case FATE_REVERSAL->0.75;
   case HOLLOW_CROWN->0.80;
   default->1.0;
  };
  return (int)Math.ceil(ManaManager.maximum(p)*multiplier);
 }

 public static boolean channeling(ServerPlayer p){
  return CHANNELS.containsKey(p.getUUID());
 }

 public static boolean busy(ServerPlayer p){
  if(CHANNELS.containsKey(p.getUUID()))return true;
  for(Duel duel:DUELS.values())
   if(duel.caster.equals(p.getUUID())||duel.target.equals(p.getUUID()))return true;
  return FATES.containsKey(p.getUUID())||CROWNS.containsKey(p.getUUID());
 }

 public static void cast(ServerPlayer p,SacrifleType type){
  if(type==SacrifleType.TIME_STOP)return;
  if(!SacrifleManager.equipped(p,type)||!p.isAlive()||p.isSpectator()
    ||TimeStopManager.casting(p)||busy(p))return;
  if(!(p.level() instanceof ServerLevel level))return;
  if(TimeStopManager.frozen(level,p))return;

  long now=level.getGameTime();
  int cool=cooldown(type);
  long last=p.getAttachedOrElse(cooldownAttachment(type),-(long)cool);
  if(now-last<cool){
   p.displayClientMessage(Component.translatable("sacrifle.buff_skill_spell.cooldown",
       (cool-(now-last)+1199)/1200),true);
   return;
  }
  if(type==SacrifleType.WORLD_SPLITTER&&p.totalExperience<SPLIT_XP_COST){
   tell(p,"sacrifle.buff_skill_spell.needs_xp");
   return;
  }
  if(type==SacrifleType.FATE_REVERSAL&&p.experienceLevel<FATE_XP_LEVELS){
   tell(p,"sacrifle.buff_skill_spell.needs_levels");return;
  }
  if(type==SacrifleType.HOLLOW_CROWN&&!weaponReady(p)){
   tell(p,"sacrifle.buff_skill_spell.needs_weapon");return;
  }
  int manaCost=manaCost(p,type);
  if(ManaManager.mana(p)<manaCost){
   tell(p,"sacrifle.buff_skill_spell.not_enough_mana");return;
  }

  LivingEntity enemy=type==SacrifleType.MIRROR_WORLD?lookingAt(p,8):null;
  if(type==SacrifleType.MIRROR_WORLD&&(enemy==null||inDuel(enemy))){
   tell(p,"sacrifle.buff_skill_spell.no_target");return;
  }
  CHANNELS.put(p.getUUID(),new Channel(type,level.dimension(),p.position(),
    p.getYRot(),p.getXRot(),now+channelTicks(type),
        enemy==null?null:enemy.getUUID()));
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
 private static Vec3 arenaCenter(ServerPlayer p){
  int cell=Math.floorMod(p.getUUID().hashCode(),10000);
  return new Vec3((cell%100)*64.0+0.5,83.0,(cell/100)*64.0+0.5);
 }
 private static void buildArena(ServerLevel level,Vec3 center){
  BlockPos base=BlockPos.containing(center).below();
  for(int x=-10;x<=10;x++){
   for(int z=-10;z<=10;z++){
    BlockPos b=base.offset(x,0,z);
    level.setBlock(b,Blocks.OBSIDIAN.defaultBlockState(),3);
    int dist=x*x+z*z;
    if(dist>=81){
     for(int y=1;y<=5;y++)
      level.setBlock(b.above(y),Blocks.PURPLE_STAINED_GLASS.defaultBlockState(),3);
    }else{
     for(int y=1;y<=5;y++)level.setBlock(b.above(y),Blocks.AIR.defaultBlockState(),3);
    }
   }
  }
  level.sendParticles(ParticleTypes.PORTAL,center.x,center.y+1,center.z,
   100,4,1,4,0.12);
 }
 private static String saveReturn(ServerPlayer p){
  Vec3 v=p.position();
  return p.level().dimension().identifier()+"|"+v.x+"|"+v.y+"|"+v.z
     +"|"+p.getYRot()+"|"+p.getXRot();
 }
 private static void returnPlayer(ServerPlayer p,ServerLevel target,Vec3 pos,
                                 float yaw,float pitch){
  if(target!=null&&p.isAlive()){
   p.teleportTo(target,pos.x,pos.y,pos.z,Set.of(),yaw,pitch,false);
  }
  p.setAttached(SacrifleData.MIRROR_RETURN,"");
 }
 /** Recover safely from a server restart, timeout or disconnect during a duel. */
 public static void recoverPlayer(ServerPlayer p){
  if(p.level().dimension()!=MIRROR_REALM)return;
  if(busy(p))return;
  String saved=p.getAttachedOrElse(SacrifleData.MIRROR_RETURN,"");
  try{
   String[] a=saved.split("\\|");
   if(a.length==6){
    ResourceKey<Level> world=ResourceKey.create(Registries.DIMENSION,Identifier.parse(a[0]));
    ServerLevel destination=((ServerLevel)p.level()).getServer().getLevel(world);
    if(destination!=null){
     returnPlayer(p,destination,new Vec3(Double.parseDouble(a[1]),
       Double.parseDouble(a[2]),Double.parseDouble(a[3])),
       Float.parseFloat(a[4]),Float.parseFloat(a[5]));
     return;
    }
   }
  }catch(RuntimeException ignored){}
  // No usable return marker: avoid permanently trapping a player in a void realm.
  ServerLevel home=((ServerLevel)p.level()).getServer().overworld();
  BlockPos spawn=home.getRespawnData().pos();
  returnPlayer(p,home,Vec3.atBottomCenterOf(spawn.above()),p.getYRot(),p.getXRot());
 }
 private static boolean inDuel(Entity e){
  for(Duel d:DUELS.values())if(e.getUUID().equals(d.caster)
     ||e.getUUID().equals(d.target))return true;
  return false;
 }

 public static void onDisconnect(ServerPlayer p){
  CHANNELS.remove(p.getUUID());
  FATES.remove(p.getUUID());
  CROWNS.remove(p.getUUID());
  Iterator<Duel> duelIt=DUELS.values().iterator();
  while(duelIt.hasNext()){
   Duel d=duelIt.next();
   if(!d.caster.equals(p.getUUID())&&!d.target.equals(p.getUUID()))continue;
   MinecraftServer server=((ServerLevel)p.level()).getServer();
   finishDuel(server,d);
   duelIt.remove();
  }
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
   int manaCost=manaCost(p,ch.type);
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
   }else if(ch.type==SacrifleType.FATE_REVERSAL){
    if(p.experienceLevel<FATE_XP_LEVELS){
     tell(p,"sacrifle.buff_skill_spell.needs_levels");continue;
    }
    if(!ManaManager.spend(p,manaCost))continue;
    p.giveExperienceLevels(-FATE_XP_LEVELS);
    p.setAttached(SacrifleData.FATE_LAST,now);
    p.setAttached(SacrifleData.FATE_HEAL_LOCK,now+FATE_DEBT);
    p.setAttached(SacrifleData.FATE_MANA_LOCK,now+FATE_DEBT);
    FATES.put(p.getUUID(),new Fate(level.dimension(),now+FATE_DURATION));
    effect(level,p.position(),ParticleTypes.ENCHANT,60);
   }else if(ch.type==SacrifleType.HOLLOW_CROWN){
    if(!weaponReady(p)){
     tell(p,"sacrifle.buff_skill_spell.needs_weapon");continue;
    }
    if(!ManaManager.spend(p,manaCost))continue;
    // Sacrifice NOW rather than after 15 seconds, avoiding item duplication
    // on death, hotbar swaps, logout or relog. Sacrifices ONE held weapon.
    p.getMainHandItem().shrink(1);
    p.setAttached(SacrifleData.HOLLOW_LAST,now);
    CROWNS.put(p.getUUID(),new Crown(level.dimension(),now+HOLLOW_DURATION));
    effect(level,p.position(),ParticleTypes.END_ROD,70);
   }else if(ch.type==SacrifleType.MIRROR_WORLD){
    Entity target=ch.target==null?null:level.getEntity(ch.target);
    if(!(target instanceof LivingEntity living)||!living.isAlive()
        ||living.distanceToSqr(p)>64||inDuel(living)){
     tell(p,"sacrifle.buff_skill_spell.cancelled");continue;
    }
    ServerLevel arena=server.getLevel(MIRROR_REALM);
    if(arena==null){
     tell(p,"sacrifle.buff_skill_spell.mirror_missing");continue;
    }
    Vec3 center=arenaCenter(p);
    buildArena(arena,center);
    Duel duel=new Duel(p,living,arena,center,arena.getGameTime()+MIRROR_DURATION);
    if(living instanceof ServerPlayer targetPlayer)
      targetPlayer.setAttached(SacrifleData.MIRROR_RETURN,saveReturn(targetPlayer));
    p.setAttached(SacrifleData.MIRROR_RETURN,saveReturn(p));
    teleport(p,arena,center.add(-2,0,0));
    teleport(living,arena,center.add(2,0,0));
    if(p.level()!=arena||arena.getEntity(living.getUUID())==null){
     finishDuel(server,duel);
     tell(p,"sacrifle.buff_skill_spell.cancelled");continue;
    }
    if(!ManaManager.spend(p,manaCost)){finishDuel(server,duel);continue;}
    p.setAttached(SacrifleData.MIRROR_LAST,now);
    DUELS.put(p.getUUID(),duel);
    effect(arena,center,ParticleTypes.PORTAL,70);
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
    finishDuel(server,d);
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
  Iterator<Map.Entry<UUID,Fate>> fateIterator=FATES.entrySet().iterator();
  while(fateIterator.hasNext()){
   Map.Entry<UUID,Fate> item=fateIterator.next();
   Fate fate=item.getValue();
   ServerPlayer p=server.getPlayerList().getPlayer(item.getKey());
   ServerLevel world=server.getLevel(fate.world);
   if(p==null||world==null||p.level()!=world||!p.isAlive()
       ||world.getGameTime()>=fate.until){fateIterator.remove();continue;}
   if(world.getGameTime()%6==0)effect(world,p.position(),ParticleTypes.ENCHANT,12);
  }
  Iterator<Map.Entry<UUID,Crown>> crownIterator=CROWNS.entrySet().iterator();
  while(crownIterator.hasNext()){
   Map.Entry<UUID,Crown> item=crownIterator.next();
   Crown crown=item.getValue();
   ServerPlayer p=server.getPlayerList().getPlayer(item.getKey());
   ServerLevel world=server.getLevel(crown.world);
   if(p==null||world==null||p.level()!=world||!p.isAlive()
       ||world.getGameTime()>=crown.until){crownIterator.remove();continue;}
   long now=world.getGameTime();
   if(now%4==0){
    for(int blade=0;blade<6;blade++){
     double a=now*0.13+blade*(Math.PI/3);
     Vec3 pos=p.position().add(Math.cos(a)*2.2,1.1+Math.sin(a*1.3)*0.45,Math.sin(a)*2.2);
     world.sendParticles(ParticleTypes.END_ROD,pos.x,pos.y,pos.z,6,0.1,0.3,0.1,0.05);
     world.sendParticles(ParticleTypes.CRIT,pos.x,pos.y,pos.z,3,0.1,0.3,0.1,0.08);
    }
   }
   if(now%12==0){
    List<LivingEntity> targets=new ArrayList<>(world.getEntitiesOfClass(
       LivingEntity.class,p.getBoundingBox().inflate(8),
       e->e!=p&&e.isAlive()&&!inDuel(e)));
    targets.sort((a,b)->Double.compare(a.distanceToSqr(p),b.distanceToSqr(p)));
    int attacks=0;
    for(LivingEntity target:targets){
     if(attacks++>=2)break;
     target.hurtServer(world,p.damageSources().magic(),3.5f);
     world.sendParticles(ParticleTypes.CRIT,target.getX(),target.getY()+1,target.getZ(),
       12,0.28,0.5,0.28,0.12);
    }
   }
  }
 }

 /** Reflect actual damage received, not estimated raw incoming damage. */
 public static void afterDamage(LivingEntity victim,DamageSource source,float taken){
  if(reflecting||taken<=0||!(victim instanceof ServerPlayer player))return;
  Fate fate=FATES.get(player.getUUID());
  if(fate==null||player.level().dimension()!=fate.world
      ||player.level().getGameTime()>=fate.until)return;
  Entity origin=source.getEntity();
  if(!(origin instanceof LivingEntity enemy)||enemy==player
      ||!enemy.isAlive()||enemy.level()!=player.level())return;
  if(player.level() instanceof ServerLevel level){
   reflecting=true;
   try{
    enemy.hurtServer(level,player.damageSources().magic(),taken);
    level.sendParticles(ParticleTypes.ENCHANT,enemy.getX(),enemy.getY()+1,
       enemy.getZ(),15,0.3,0.6,0.3,0.10);
   }finally{reflecting=false;}
  }
 }

 private static void finishDuel(MinecraftServer server,Duel d){
  ServerLevel home=server.getLevel(d.casterWorld);
  ServerLevel otherHome=server.getLevel(d.targetWorld);
  ServerPlayer p=server.getPlayerList().getPlayer(d.caster);
  ServerLevel arena=server.getLevel(d.world);
  Entity target=arena==null?null:arena.getEntity(d.target);
  if(p!=null){
   p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,600,1));
   p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,600,1));
   returnPlayer(p,home,d.casterOrigin,d.casterYaw,d.casterPitch);
  }
  if(target instanceof ServerPlayer other){
   returnPlayer(other,otherHome,d.targetOrigin,d.targetYaw,d.targetPitch);
  }else if(target!=null&&target.isAlive()&&otherHome!=null){
   teleport(target,otherHome,d.targetOrigin);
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
