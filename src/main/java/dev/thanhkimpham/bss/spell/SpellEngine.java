package dev.thanhkimpham.bss.spell;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.thanhkimpham.bss.sacrifle.SacrifleEngine;
import dev.thanhkimpham.bss.sacrifle.TimeStopManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Active spell effects, passive combat spells and safe server-side cooldowns.
 * Every effect runs only on a Minecraft logical server.
 */
public final class SpellEngine {
    private SpellEngine(){}
    private static final Map<UUID,State> STATES=new HashMap<>();
    private static final int UNDYING_COOLDOWN=18000; // 15 minutes

    private record StoredHit(LivingEntity target,float damage,long at){}
    private record FrozenShot(Projectile entity,Vec3 velocity,boolean noGravity,long until){}
    private static final class State {
        final long[] cooldowns=new long[SpellType.values().length];
        final ArrayDeque<Vec3> positions=new ArrayDeque<>();
        final List<StoredHit> echoHits=new ArrayList<>();
        final List<StoredHit> delayedHits=new ArrayList<>();
        final List<FrozenShot> frozenShots=new ArrayList<>();
        LivingEntity lastAttacked;
        float lastDamage;
        long lastAttackTick=-9999;
        long frictionUntil,rainUntil,illusionUntil,lineUntil,momentumUntil,delayedUntil,timeDebtEnd;
        boolean wayActive;
        Vec3 rainCenter;
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> rainDimension;
        double storedMomentum;
        boolean usedDoubleJump,echoArmed,mirroringDamage;
        int berserkerCombo;
        long berserkerLast=-99999;
        Vec3 portalStart,portalEnd,lineCenter,lineNormal;
        long portalUntil,portalCooldown;
        LivingEntity linkedA,linkedB;
        long linkUntil;
    }
    private static State state(ServerPlayer p){
        State s=STATES.computeIfAbsent(p.getUUID(),u->new State());
        // A respawn creates a new ServerPlayer whose tickCount starts at zero.
        // Do not carry in-memory cooldown deadlines from a previous body.
        return s;
    }
    /** One remaining cooldown per spell in whole seconds, from the server. */
    public static String cooldowns(ServerPlayer p){
        State s=STATES.get(p.getUUID());
        java.util.StringJoiner out=new java.util.StringJoiner(",");
        for(SpellType type:SpellType.values()){
            long expires=s==null?0:s.cooldowns[type.ordinal()];
            out.add(Long.toString(Math.max(0,(expires-p.tickCount+19)/20)));
        }
        return out.toString();
    }
    public static void clear(ServerPlayer p){
        State state=STATES.remove(p.getUUID());
        if(state!=null)for(FrozenShot shot:state.frozenShots){
            if(shot.entity.isAlive()){
                shot.entity.setDeltaMovement(shot.velocity);
                shot.entity.setNoGravity(shot.noGravity);
            }
        }
    }

    public static void handle(ServerPlayer p,int action){
        if(!p.isAlive()||p.isSpectator()||TimeStopManager.casting(p)
          ||SacrifleEngine.channeling(p)||dev.thanhkimpham.bss.skill.StunManager.stunned(p))return;
        if(action>=3&&action<=5){
            SpellType chosen=ManaManager.spellInSlot(p,action-3);
            if(chosen==null){error(p,"spell.buff_skill_spell.empty_slot");return;}
            if(chosen.passive()){
                error(p,"spell.buff_skill_spell.passive_slot");return;
            }
            if(chosen==SpellType.DOUBLE_JUMP){doubleJump(p);return;}
            cast(p,chosen);
            return;
        }
        // Retain legacy packet actions for cross-version save stability.
        if(action==0){ManaManager.next(p);return;}
        if(action==2){doubleJump(p);return;}
        if(action==1)cast(p);
    }

    private static void doubleJump(ServerPlayer p){
        State s=state(p);
        if(!ManaManager.equipped(p,SpellType.DOUBLE_JUMP)||p.onGround()||s.usedDoubleJump
                ||p.isPassenger()||p.getAbilities().flying)return;
        if(!ManaManager.spend(p,SpellType.DOUBLE_JUMP.manaCost)){error(p,"spell.buff_skill_spell.no_mana");return;}
        s.usedDoubleJump=true;
        Vec3 v=p.getDeltaMovement();
        p.setDeltaMovement(v.x,0.68,v.z);
        p.fallDistance=0;
        p.hurtMarked=true;
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
        if(p.level() instanceof ServerLevel level)level.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY(),
                p.getZ(),12,0.3,0.1,0.3,0.03);
    }

    public static void cast(ServerPlayer p){
        cast(p,ManaManager.selected(p));
    }
    private static void cast(ServerPlayer p,SpellType spell){
        if(spell==null){error(p,"spell.buff_skill_spell.no_spell");return;}
        if(!ManaManager.equipped(p,spell)||spell.passive())return;
        if(spell==SpellType.DOUBLE_JUMP){
            error(p,"spell.buff_skill_spell.jump_hint");return;
        }
        State s=state(p);
        long now=p.tickCount;
        // The Way is a persistent toggle. Turning it OFF is always free and immediate.
        if(spell==SpellType.THE_WAY&&s.wayActive){
            s.wayActive=false;
            s.cooldowns[spell.ordinal()]=now+spell.cooldownTicks;
            error(p,"spell.buff_skill_spell.way_off");
            ManaManager.sync(p);
            return;
        }
        boolean secondPortal=spell==SpellType.SPACE_STITCH&&s.portalStart!=null&&s.portalEnd==null;
        boolean releaseMomentum=spell==SpellType.MOMENTUM_BANK&&s.momentumUntil>now;
        if(!secondPortal&&!releaseMomentum&&now<s.cooldowns[spell.ordinal()]){
            p.displayClientMessage(Component.translatable("spell.buff_skill_spell.cooldown_seconds",
                Math.max(1,(s.cooldowns[spell.ordinal()]-now+19)/20)),true);return;
        }
        int cost=(secondPortal||releaseMomentum||spell==SpellType.THE_WAY)?0:spell.manaCost;
        if(ManaManager.mana(p)<cost){error(p,"spell.buff_skill_spell.no_mana");return;}
        if(!perform(p,spell,s,now))return;
        if(cost>0)ManaManager.spend(p,cost);
        if(!secondPortal&&!releaseMomentum)s.cooldowns[spell.ordinal()]=now+spell.cooldownTicks;
        p.displayClientMessage(Component.translatable("spell.buff_skill_spell.cast",
                Component.translatable(spell.nameKey())),true);
    }

    private static boolean perform(ServerPlayer p,SpellType type,State s,long now){
        if(!(p.level() instanceof ServerLevel level))return false;
        List<LivingEntity> enemies=nearby(p,8);
        switch(type){
            case GRAVITY_SHIFT -> {
                if(enemies.isEmpty())return failure(p);
                for(LivingEntity e:enemies)e.addEffect(new MobEffectInstance(MobEffects.LEVITATION,60,1));
                particles(level,p.position(),ParticleTypes.CLOUD,24);
            }
            case STILL_FRAME -> {
                int frozen=0;
                for(Projectile shot:level.getEntitiesOfClass(Projectile.class,p.getBoundingBox().inflate(9))){
                    if(shot==null||!shot.isAlive())continue;
                    s.frozenShots.add(new FrozenShot(shot,shot.getDeltaMovement(),shot.isNoGravity(),now+60));
                    shot.setNoGravity(true);shot.setDeltaMovement(Vec3.ZERO);frozen++;
                }
                if(frozen==0)return failure(p);
                particles(level,p.position(),ParticleTypes.END_ROD,18);
            }
            case ECHO -> {
                if(s.lastAttacked==null||!s.lastAttacked.isAlive()
                        ||now-s.lastAttackTick>120)return failure(p);
                s.echoHits.add(new StoredHit(s.lastAttacked,Math.max(1f,s.lastDamage*0.5f),now+8));
            }
            case SOUL_LINK -> {
                if(enemies.size()<2)return failure(p);
                enemies.sort(Comparator.comparingDouble(e->e.distanceToSqr(p)));
                s.linkedA=enemies.get(0);s.linkedB=enemies.get(1);s.linkUntil=now+240;
                particles(level,s.linkedA.position(),ParticleTypes.ENCHANT,15);
                particles(level,s.linkedB.position(),ParticleTypes.ENCHANT,15);
            }
            case ZERO_FRICTION -> {s.frictionUntil=now+160;particles(level,p.position(),ParticleTypes.CLOUD,20);}
            case FALSE_REALITY -> {s.illusionUntil=now+160;particles(level,p.position(),ParticleTypes.PORTAL,30);}
            case IMPOSSIBLE_RAIN -> {
                // The storm is anchored to the casting position, not the moving player.
                s.rainCenter=p.position();
                s.rainDimension=level.dimension();
                s.rainUntil=now+160;
                particles(level,s.rainCenter,ParticleTypes.SPLASH,40);
            }
            case REWIND -> {
                if(s.positions.size()<8)return failure(p);
                Vec3 dest=s.positions.peekFirst();
                if(dest==null||!safe(level,dest))return failure(p);
                teleport(p,level,dest);p.fallDistance=0;
                particles(level,dest,ParticleTypes.END_ROD,25);
            }
            case THE_WAY -> {
                s.wayActive=true;
                if(placeWay(p,level)<0){
                    s.wayActive=false;
                    error(p,"spell.buff_skill_spell.way_empty");
                    return false;
                }
            }
            case SPACE_STITCH -> {
                if(s.portalStart==null||s.portalEnd!=null){
                    s.portalStart=p.position();s.portalEnd=null;s.portalUntil=now+600;
                }else{
                    if(p.position().distanceToSqr(s.portalStart)<4)return failure(p);
                    s.portalEnd=p.position();s.portalUntil=now+400;
                }
                particles(level,p.position(),ParticleTypes.PORTAL,40);
            }
            case TIME_DEBT -> {
                p.addEffect(new MobEffectInstance(MobEffects.SPEED,140,2));
                s.timeDebtEnd=now+140;
            }
            case MOMENTUM_BANK -> {
                if(s.momentumUntil>now){
                    shockwave(p,level,s);
                    s.momentumUntil=0;
                    s.cooldowns[type.ordinal()]=now+type.cooldownTicks;
                }else{s.momentumUntil=now+120;s.storedMomentum=0;}
            }
            case POSITION_SWAP -> {
                LivingEntity target=lookTarget(p,12);
                if(target==null||!safe(level,target.position())||!safe(level,p.position()))return failure(p);
                Vec3 from=p.position(),to=target.position();
                teleport(p,level,to);
                teleport(target,level,from);
                particles(level,to,ParticleTypes.PORTAL,30);
            }
            case DELAYED_IMPACT -> {s.delayedUntil=now+120;}
            case FORBIDDEN_LINE -> {
                s.lineCenter=p.position();s.lineNormal=p.getLookAngle().multiply(1,0,1).normalize();
                s.lineUntil=now+180;
                particles(level,p.position(),ParticleTypes.ENCHANT,30);
            }
            default -> {return false;}
        }
        return true;
    }

    private static void error(ServerPlayer p,String key){
        p.displayClientMessage(Component.translatable(key),true);
    }
    private static boolean failure(ServerPlayer p){error(p,"spell.buff_skill_spell.no_target");return false;}
    private static List<LivingEntity> nearby(ServerPlayer p,double range){
        return new ArrayList<>(p.level().getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().inflate(range),e->e.isAlive()&&e!=p));
    }
    private static LivingEntity lookTarget(ServerPlayer p,double radius){
        Vec3 look=p.getLookAngle(),eye=p.getEyePosition();
        return nearby(p,radius).stream().filter(e->{
            Vec3 toward=e.getEyePosition().subtract(eye);
            return toward.lengthSqr()>0.01&&toward.normalize().dot(look)>0.86;
        }).min(Comparator.comparingDouble(e->e.distanceToSqr(p))).orElse(null);
    }
    private static void teleport(Entity e,ServerLevel level,Vec3 v){
        e.teleportTo(level,v.x,v.y,v.z,Set.of(),e.getYRot(),e.getXRot(),false);
    }
    private static boolean safe(ServerLevel level,Vec3 v){
        BlockPos feet=BlockPos.containing(v);
        return !level.isOutsideBuildHeight(feet)&&level.getBlockState(feet).getCollisionShape(level,feet).isEmpty()
          &&level.getBlockState(feet.above()).getCollisionShape(level,feet.above()).isEmpty();
    }
    private static void particles(ServerLevel level,Vec3 v,
            net.minecraft.core.particles.ParticleOptions type,int count){
        level.sendParticles(type,v.x,v.y+1,v.z,count,0.4,0.8,0.4,0.05);
    }
    /**
     * Three-wide permanent stone trail: one mana per newly converted block.
     * Position based on the bottom of the player's collision box, not their
     * rounded Y position; the top of new stone is NEVER above their feet.
     * Return -1 when any target block needs mana the player lacks.
     */
    private static int placeWay(ServerPlayer p,ServerLevel level){
        double feet=p.getBoundingBox().minY;
        int safeY=(int)Math.floor(feet)-1;
        BlockPos center=BlockPos.containing(p.getX(),safeY,p.getZ());
        Vec3 look=p.getLookAngle();
        boolean movingAlongX=Math.abs(look.x)>=Math.abs(look.z);
        int budget=(int)Math.floor(ManaManager.mana(p));
        int changed=0;
        boolean insufficient=false;
        for(int side:new int[]{0,-1,1}){
            BlockPos pos=movingAlongX?center.offset(0,0,side):center.offset(side,0,0);
            if(level.isOutsideBuildHeight(pos)||!level.getWorldBorder().isWithinBounds(pos))continue;
            if(level.getBlockState(pos).is(Blocks.STONE))continue;
            if(changed>=budget){insufficient=true;continue;}
            if(level.setBlock(pos,Blocks.STONE.defaultBlockState(),3))changed++;
        }
        if(changed>0)ManaManager.spend(p,changed);
        return insufficient?-1:changed;
    }
    private static void shockwave(ServerPlayer p,ServerLevel level,State s){
        float damage=(float)Math.min(8,2+s.storedMomentum*0.10);
        for(LivingEntity e:nearby(p,5)){
            e.hurtServer(level,p.damageSources().playerAttack(p),damage);
            Vec3 away=e.position().subtract(p.position()).multiply(1,0,1).normalize();
            e.push(away.x*1.3,0.3,away.z*1.3);
        }
        particles(level,p.position(),ParticleTypes.EXPLOSION,8);
    }

    /** Called from the logical server tick, once per connected player. */
    public static void tick(ServerPlayer p){
        State s=state(p);long now=p.tickCount;
        if(p.onGround())s.usedDoubleJump=false;
        if(s.linkUntil>0&&now>=s.linkUntil){
            s.linkUntil=0;s.linkedA=null;s.linkedB=null;
        }
        if(now%5==0){
            if(s.positions.size()>=20)s.positions.removeFirst();
            s.positions.addLast(p.position());
        }
        if(s.wayActive){
            if(!p.isAlive()||!ManaManager.equipped(p,SpellType.THE_WAY)){
                s.wayActive=false;
            }else if(p.level() instanceof ServerLevel world&&placeWay(p,world)<0){
                s.wayActive=false;
                s.cooldowns[SpellType.THE_WAY.ordinal()]=now+SpellType.THE_WAY.cooldownTicks;
                error(p,"spell.buff_skill_spell.way_empty");
            }
        }
        if(s.momentumUntil>now)s.storedMomentum=Math.min(50,s.storedMomentum+p.getDeltaMovement().horizontalDistance());
        if(s.momentumUntil==now&&p.level() instanceof ServerLevel level){
            shockwave(p,level,s);s.momentumUntil=0;
        }
        if(s.timeDebtEnd==now)p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,140,1));
        if(now-s.berserkerLast>60)s.berserkerCombo=0;
        if(p.level() instanceof ServerLevel level){
            if(s.frictionUntil>now&&now%2==0){
                for(LivingEntity e:nearby(p,6)){
                    Vec3 v=e.getDeltaMovement();
                    e.setDeltaMovement(v.x*1.13,v.y,v.z*1.13);
                    e.hurtMarked=true;
                }
            }
            if(s.rainUntil>now&&s.rainCenter!=null
                  &&level.dimension()==s.rainDimension){
                Vec3 center=s.rainCenter;
                // Keep targets lifted at the ceiling until the spell ends;
                // they should not drop while the inverse rain is still active.
                AABB storm=new AABB(center.x-5,center.y-1,center.z-5,
                                    center.x+5,center.y+15,center.z+5);
                for(LivingEntity e:level.getEntitiesOfClass(LivingEntity.class,storm,
                    living->living.isAlive()&&living!=p)){
                    double dx=e.getX()-center.x,dz=e.getZ()-center.z;
                    if(dx*dx+dz*dz>25)continue;
                    Vec3 motion=e.getDeltaMovement();
                    // Continuous upward force (no lingering levitation status):
                    // once the storm ends, normal gravity pulls them down.
                    double ascent=e.getY()>=center.y+12
                        ?0.08:Math.min(0.65,Math.max(0.25,motion.y+0.16));
                    e.setDeltaMovement(motion.x*0.85,ascent,motion.z*0.85);
                    e.fallDistance=0;
                    e.hurtMarked=true;
                }
                if(now%2==0){
                    // Blue droplets rise *from ground to sky* over a fixed 5-block radius.
                    level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(
                       0xFF3399FF,0.65f),
                       center.x,center.y+0.2,center.z,85,4.5,0.10,4.5,0.30);
                    level.sendParticles(ParticleTypes.SPLASH,
                       center.x,center.y+0.15,center.z,28,4.5,0.05,4.5,0.35);
                }
            }
            if(s.illusionUntil>now&&now%4==0){
                // Temporarily interrupt hostile targeting while illusion afterimages orbit.
                for(LivingEntity e:nearby(p,8)){
                    if(e instanceof Mob mob&&mob.getTarget()==p)mob.setTarget(null);
                }
                // Spectral afterimages at three offset positions; harmless visual decoys.
                for(int i=0;i<3;i++){
                    double angle=(now*0.08+i*Math.PI*2/3);
                    level.sendParticles(ParticleTypes.PORTAL,p.getX()+Math.cos(angle)*2,
                        p.getY()+1,p.getZ()+Math.sin(angle)*2,13,0.18,0.7,0.18,0.01);
                }
            }
            if(s.lineUntil>now&&now%3==0&&s.lineCenter!=null){
                Vec3 direction=new Vec3(-s.lineNormal.z,0,s.lineNormal.x);
                for(int i=-5;i<=5;i++){
                    Vec3 v=s.lineCenter.add(direction.scale(i));
                    level.sendParticles(ParticleTypes.ENCHANT,v.x,v.y+0.3,v.z,2,0.08,0.1,0.08,0.02);
                }
                for(LivingEntity e:nearby(p,9)){
                    Vec3 relative=e.position().subtract(s.lineCenter);
                    double side=relative.dot(s.lineNormal),along=relative.dot(direction);
                    if(Math.abs(side)<0.8&&Math.abs(along)<5.5){
                        e.push(s.lineNormal.x*(side>=0?0.8:-0.8),0.15,
                            s.lineNormal.z*(side>=0?0.8:-0.8));
                    }
                }
            }
            if(s.portalEnd!=null&&s.portalStart!=null&&s.portalUntil>now&&now%6==0){
                particles(level,s.portalStart,ParticleTypes.PORTAL,12);
                particles(level,s.portalEnd,ParticleTypes.PORTAL,12);
            }
            if(s.portalEnd!=null&&s.portalStart!=null&&s.portalUntil>now&&now>=s.portalCooldown){
                for(LivingEntity e:level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(s.portalStart,s.portalStart).inflate(1.2),Entity::isAlive)){
                    if(safe(level,s.portalEnd)){teleport(e,level,s.portalEnd);s.portalCooldown=now+30;}
                }
                for(LivingEntity e:level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(s.portalEnd,s.portalEnd).inflate(1.2),Entity::isAlive)){
                    if(safe(level,s.portalStart)){teleport(e,level,s.portalStart);s.portalCooldown=now+30;}
                }
            }
            Iterator<FrozenShot> shotIt=s.frozenShots.iterator();
            while(shotIt.hasNext()){
                FrozenShot shot=shotIt.next();
                if(!shot.entity.isAlive()){shotIt.remove();continue;}
                if(now>=shot.until){
                    shot.entity.setDeltaMovement(shot.velocity);
                    shot.entity.setNoGravity(shot.noGravity);shotIt.remove();
                }else shot.entity.setDeltaMovement(Vec3.ZERO);
            }
            Iterator<StoredHit> echoIt=s.echoHits.iterator();
            while(echoIt.hasNext()){
                StoredHit hit=echoIt.next();
                if(now>=hit.at){
                    if(hit.target.isAlive()&&hit.target.level()==level)
                        hit.target.hurtServer(level,p.damageSources().magic(),hit.damage);
                    echoIt.remove();
                }
            }
            if(s.delayedUntil>0&&now>=s.delayedUntil){
                for(StoredHit hit:s.delayedHits)if(hit.target.isAlive()&&hit.target.level()==level)
                    hit.target.hurtServer(level,p.damageSources().magic(),hit.damage);
                s.delayedHits.clear();s.delayedUntil=0;
                particles(level,p.position(),ParticleTypes.CRIT,22);
            }
        }
        if(s.rainUntil>0&&now>=s.rainUntil){
            s.rainCenter=null;s.rainDimension=null;s.rainUntil=0;
        }
        if(s.portalUntil>0&&now>=s.portalUntil){s.portalStart=null;s.portalEnd=null;s.portalUntil=0;}
    }

    /** Called before damage. True means vanilla damage remains enabled. */
    public static boolean allowDamage(LivingEntity target,DamageSource source,float amount){
        if(target instanceof ServerPlayer victim&&ManaManager.equipped(victim,SpellType.UNDYING_WILL)
                &&amount>=victim.getHealth()&&amount>0){
            long now=victim.level().getGameTime();
            long last=victim.getAttachedOrElse(SpellData.UNDYING_LAST,-18000L);
            if(now-last>=UNDYING_COOLDOWN&&victim.getRandom().nextFloat()<0.35f){
                victim.setAttached(SpellData.UNDYING_LAST,now);
                victim.setHealth(1f);
                victim.displayClientMessage(Component.translatable("spell.buff_skill_spell.undying_proc"),true);
                if(victim.level() instanceof ServerLevel level)
                    particles(level,victim.position(),ParticleTypes.TOTEM_OF_UNDYING,35);
                return false;
            }
        }
        if(source.getEntity() instanceof ServerPlayer attacker && attacker!=target
                &&source.is(DamageTypes.PLAYER_ATTACK)){
            State state=STATES.get(attacker.getUUID());
            if(state!=null&&state.delayedUntil>attacker.tickCount){
                state.delayedHits.add(new StoredHit(target,Math.max(0.1f,amount),state.delayedUntil));
                return false;
            }
        }
        return true;
    }

    /** Combat hit effects: Berserker combo and Soul Link shared damage. */
    public static void afterDamage(LivingEntity victim,DamageSource source,float taken){
        if(taken<=0)return;
        if(source.getEntity() instanceof ServerPlayer attacker && attacker!=victim){
            State s=state(attacker);
            s.lastAttacked=victim;s.lastDamage=taken;s.lastAttackTick=attacker.tickCount;
            if(ManaManager.equipped(attacker,SpellType.BERSERKER)
                    &&source.is(DamageTypes.PLAYER_ATTACK)){
                s.berserkerCombo=attacker.tickCount-s.berserkerLast<=60
                        ?Math.min(5,s.berserkerCombo+1):1;
                s.berserkerLast=attacker.tickCount;
            }
        }
        for(Map.Entry<UUID,State> entry:STATES.entrySet()){
            State s=entry.getValue();
            if(s.mirroringDamage||s.linkUntil<=0||s.linkedA==null||s.linkedB==null)continue;
            LivingEntity other=victim==s.linkedA?s.linkedB:victim==s.linkedB?s.linkedA:null;
            if(other==null||!other.isAlive()||victim.level()!=other.level())continue;
            if(victim.level() instanceof ServerLevel level){
                s.mirroringDamage=true;
                try{other.hurtServer(level,level.damageSources().magic(),taken*0.3f);}
                finally{s.mirroringDamage=false;}
            }
        }
    }

    public static float berserkerMultiplier(ServerPlayer player){
        if(!ManaManager.equipped(player,SpellType.BERSERKER))return 1f;
        State s=STATES.get(player.getUUID());
        return s!=null&&player.tickCount-s.berserkerLast<=60
                ?1f+0.04f*s.berserkerCombo:1f;
    }
}
