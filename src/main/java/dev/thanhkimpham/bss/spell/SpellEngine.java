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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.EntityType;
import dev.thanhkimpham.bss.mixin.MannequinProfileInvoker;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.ItemStack;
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
    private record TimedPosition(Vec3 pos,net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim){}
    private record DebtTarget(UUID target,long expires,Vec3 lastPos){}

    private static final class State {
        final long[] cooldowns=new long[SpellType.values().length];
        final ArrayDeque<TimedPosition> positions=new ArrayDeque<>();
        final List<StoredHit> echoHits=new ArrayList<>();
        final List<StoredHit> delayedHits=new ArrayList<>();
        final List<FrozenShot> frozenShots=new ArrayList<>();
        LivingEntity lastAttacked;
        float lastDamage;
        long lastAttackTick=-9999;
        long frictionUntil,rainUntil,illusionUntil,lineUntil,momentumUntil,delayedUntil,timeDebtEnd;
        long trapUntil,shadowUntil;
        Vec3 trapCenter,slipVelocity;
        UUID shadowTarget;
        Vec3 lastShadowPos;
        final Map<UUID,Long> trapReturnCooldown=new HashMap<>();
        final Map<UUID,Long> shadowSlowCooldown=new HashMap<>();
        final List<Mannequin> illusions=new ArrayList<>();
        final Set<UUID> trapVictims=new java.util.HashSet<>();
        final Set<UUID> trapTriggered=new java.util.HashSet<>();
        boolean wayActive;
        Vec3 rainCenter;
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> rainDimension;
        double storedMomentum;
        boolean usedDoubleJump,echoArmed,mirroringDamage;
        int berserkerCombo;
        long berserkerLast=-99999;
        Vec3 portalStart,portalEnd,lineCenter,lineNormal;
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> portalDimension;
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
        if(state!=null)for(Mannequin decoy:state.illusions)if(decoy.isAlive())decoy.discard();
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
        boolean releaseMomentum=spell==SpellType.MOMENTUM_BANK&&s.momentumUntil>0;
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
            case ZERO_FRICTION -> {
                s.frictionUntil=now+160;
                s.slipVelocity=p.getDeltaMovement().multiply(1,0,1);
                particles(level,p.position(),ParticleTypes.CLOUD,30);
            }
            case FALSE_REALITY -> {
                for(Mannequin old:s.illusions)if(old.isAlive())old.discard();
                s.illusions.clear();
                s.illusionUntil=now+160;
                // Three real living decoys, wearing the caster's actual armor
                // and weapon, rather than only a cloud of particles.
                for(int i=0;i<3;i++){
                    double angle=i*Math.PI*2.0/3.0;
                    Mannequin decoy=new Mannequin(EntityType.MANNEQUIN,level);
                    decoy.setPos(p.getX()+Math.cos(angle)*2.5,p.getY(),
                        p.getZ()+Math.sin(angle)*2.5);
                    decoy.setNoGravity(true);
                    decoy.setInvulnerable(true);
                    decoy.setCustomName(p.getName().copy());
                    ((MannequinProfileInvoker)decoy).bss$setProfile(
                        ResolvableProfile.createResolved(p.getGameProfile()));
                    ((MannequinProfileInvoker)decoy).bss$hideDescription(true);
                    for(EquipmentSlot slot:new EquipmentSlot[]{EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET,
                        EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND}){
                        ItemStack worn=p.getItemBySlot(slot);
                        if(!worn.isEmpty())decoy.setItemSlot(slot,worn.copy());
                    }
                    level.addFreshEntity(decoy);
                    s.illusions.add(decoy);
                }
                particles(level,p.position(),ParticleTypes.REVERSE_PORTAL,75);
            }
            case IMPOSSIBLE_RAIN -> {
                // The storm is anchored to the casting position, not the moving player.
                s.rainCenter=p.position();
                s.rainDimension=level.dimension();
                s.rainUntil=now+160;
                particles(level,s.rainCenter,ParticleTypes.SPLASH,40);
            }
            case REWIND -> {
                if(s.positions.size()<60)return failure(p); // 60 snapshots at 5 ticks = 15s.
                TimedPosition target=s.positions.peekFirst();
                if(target==null||target.dim()!=level.dimension()||!safe(level,target.pos()))
                    return failure(p);
                teleport(p,level,target.pos());p.fallDistance=0;
                particles(level,target.pos(),ParticleTypes.END_ROD,50);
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
                if(s.portalStart==null||s.portalEnd!=null
                        ||s.portalDimension!=level.dimension()){
                    s.portalStart=p.position();
                    s.portalEnd=null;
                    s.portalDimension=level.dimension();
                    s.portalUntil=now+600;
                }else{
                    if(p.position().distanceToSqr(s.portalStart)<9)return failure(p);
                    s.portalEnd=p.position();
                    s.portalUntil=now+1200; // Two-way gates for 60 seconds.
                    s.portalCooldown=now+12; // Prevent instant bounce after placing end.
                }
                particles(level,p.position(),ParticleTypes.REVERSE_PORTAL,120);
                particles(level,p.position(),ParticleTypes.END_ROD,55);
            }
            case TIME_DEBT -> {
                p.addEffect(new MobEffectInstance(MobEffects.SPEED,140,2));
                s.timeDebtEnd=now+140;
            }
            case MOMENTUM_BANK -> {
                if(s.momentumUntil>0){
                    shockwave(p,level,s);
                    s.momentumUntil=0;
                    s.cooldowns[type.ordinal()]=now+type.cooldownTicks;
                }else{
                    s.momentumUntil=Long.MAX_VALUE; // No timer; only movement drains mana.
                    s.storedMomentum=0;
                }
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
            case NO_OUTSIDE -> {
                s.trapCenter=p.position();
                s.trapUntil=now+120;
                s.trapReturnCooldown.clear();
                s.trapVictims.clear();
                s.trapTriggered.clear();
                for(LivingEntity enemy:nearby(p,7))
                    if(enemy.position().distanceToSqr(s.trapCenter)<=49)
                        s.trapVictims.add(enemy.getUUID());
                particles(level,s.trapCenter,ParticleTypes.ENCHANT,80);
            }
            case SHADOW_DEBT -> {
                LivingEntity target=lookTarget(p,12);
                if(target==null)return failure(p);
                s.shadowTarget=target.getUUID();
                s.lastShadowPos=target.position();
                s.shadowUntil=now+100;
                particles(level,target.position(),ParticleTypes.SMOKE,40);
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
        // The longer the player moved while banking, the wider and stronger the burst.
        double radius=Math.min(48,4+Math.sqrt(Math.max(0,s.storedMomentum))*1.5);
        float damage=(float)Math.min(1000,3+s.storedMomentum*0.55);
        for(LivingEntity e:nearby(p,radius)){
            e.hurtServer(level,p.damageSources().playerAttack(p),damage);
            Vec3 away=e.position().subtract(p.position()).multiply(1,0,1).normalize();
            e.push(away.x*2.0,0.5,away.z*2.0);
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,p.getX(),p.getY()+0.4,p.getZ(),
            2,0.5,0.2,0.5,0.02);
        level.sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY()+1,p.getZ(),
            (int)Math.min(180,30+radius*3),radius*0.55,1.0,radius*0.55,0.12);
    }

    /** Called from the logical server tick, once per connected player. */
    public static void tick(ServerPlayer p){
        State s=state(p);long now=p.tickCount;
        if(p.onGround())s.usedDoubleJump=false;
        if(s.linkUntil>0&&now>=s.linkUntil){
            s.linkUntil=0;s.linkedA=null;s.linkedB=null;
        }
        if(now%5==0){
            if(s.positions.size()>=60)s.positions.removeFirst();
            s.positions.addLast(new TimedPosition(p.position(),p.level().dimension()));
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
        if(s.momentumUntil>0 && p.level() instanceof ServerLevel level){
            double travelled=Math.min(5,p.getDeltaMovement().horizontalDistance());
            if(travelled>0.004){
                // Cost grows with accumulated travel, never with elapsed time.
                float cost=(float)(travelled*(1.0+s.storedMomentum/15.0));
                float available=ManaManager.mana(p);
                if(available<=cost){
                    if(available>0)ManaManager.spendFraction(p,available);
                    s.storedMomentum+=travelled;
                    shockwave(p,level,s);
                    s.momentumUntil=0;
                    s.cooldowns[SpellType.MOMENTUM_BANK.ordinal()]=now+
                        SpellType.MOMENTUM_BANK.cooldownTicks;
                    ManaManager.sync(p);
                }else{
                    ManaManager.spendFraction(p,cost);
                    s.storedMomentum+=travelled;
                }
            }
            if(s.momentumUntil>0 && ManaManager.mana(p)<=0.001f){
                shockwave(p,level,s);
                s.momentumUntil=0;
                s.cooldowns[SpellType.MOMENTUM_BANK.ordinal()]=now+
                    SpellType.MOMENTUM_BANK.cooldownTicks;
            }
        }
        if(s.timeDebtEnd==now)p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,140,1));
        if(now-s.berserkerLast>60)s.berserkerCombo=0;
        if(p.level() instanceof ServerLevel level){
            if(s.frictionUntil>now){
                // Zero Friction applies to the caster, not nearby enemies.
                // Preserve existing horizontal momentum after vanilla ground drag.
                Vec3 v=p.getDeltaMovement();
                Vec3 flat=new Vec3(v.x,0,v.z);
                if(flat.horizontalDistanceSqr()>0.003){
                    if(s.slipVelocity==null||flat.lengthSqr()>s.slipVelocity.lengthSqr())
                        s.slipVelocity=flat;
                }
                if(s.slipVelocity!=null&&s.slipVelocity.horizontalDistanceSqr()>0.003
                        &&p.onGround()&&!p.horizontalCollision){
                    p.setDeltaMovement(s.slipVelocity.x,v.y,s.slipVelocity.z);
                    p.hurtMarked=true;
                    if(now%5==0)p.connection.send(new ClientboundSetEntityMotionPacket(p));
                }
            }else s.slipVelocity=null;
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
                for(int i=0;i<s.illusions.size();i++){
                    Mannequin decoy=s.illusions.get(i);
                    if(!decoy.isAlive())continue;
                    double angle=now*0.075+i*Math.PI*2/3;
                    Vec3 destination=p.position().add(Math.cos(angle)*2.5,0,Math.sin(angle)*2.5);
                    // Only move the hologram through free space; don't pass through walls.
                    if(safe(level,destination))
                        decoy.teleportTo(level,destination.x,destination.y,destination.z,
                            Set.of(),p.getYRot(),p.getXRot(),false);
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        decoy.getX(),decoy.getY()+1,decoy.getZ(),12,0.25,0.8,0.25,0.03);
                }
                for(LivingEntity e:nearby(p,8)){
                    if(e instanceof Mob mob&&mob.getTarget()==p&&!s.illusions.isEmpty()){
                        Mannequin decoy=s.illusions.get((int)(now/4%s.illusions.size()));
                        if(decoy.isAlive())mob.setTarget(decoy);
                    }
                }
            }else if(!s.illusions.isEmpty()){
                for(Mannequin decoy:s.illusions)if(decoy.isAlive())decoy.discard();
                s.illusions.clear();
            }
            if(s.trapUntil>now&&s.trapCenter!=null){
                Vec3 center=s.trapCenter;
                if(now%4==0){
                    for(int i=0;i<32;i++){
                        double a=i*Math.PI*2/32;
                        level.sendParticles(ParticleTypes.ENCHANT,
                           center.x+Math.cos(a)*7,center.y+0.45,center.z+Math.sin(a)*7,
                           3,0.1,0.35,0.1,0.0);
                    }
                }
                // Track each originally trapped target by UUID, so a high-speed
                // dash beyond the ring in one tick cannot evade the one return.
                for(UUID targetId:s.trapVictims){
                    Entity entity=level.getEntity(targetId);
                    if(!(entity instanceof LivingEntity e)||!e.isAlive()
                            ||e.position().distanceToSqr(center)<=49
                            ||s.trapTriggered.contains(targetId)
                            ||!safe(level,center))continue;
                    teleport(e,level,center);
                    e.fallDistance=0;
                    s.trapTriggered.add(targetId);
                    particles(level,center,ParticleTypes.REVERSE_PORTAL,25);
                }
            }
            if(s.shadowUntil>now&&s.shadowTarget!=null){
                Entity entity=level.getEntity(s.shadowTarget);
                if(entity instanceof LivingEntity target&&target.isAlive()){
                    Vec3 pos=target.position();
                    if(s.lastShadowPos!=null&&pos.distanceToSqr(s.lastShadowPos)>0.003){
                        if(now%2==0)level.sendParticles(ParticleTypes.SMOKE,
                            s.lastShadowPos.x,s.lastShadowPos.y+0.1,s.lastShadowPos.z,
                            14,0.15,0.1,0.15,0.02);
                        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,15,1));
                    }
                    s.lastShadowPos=pos;
                }else s.shadowUntil=0;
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
            if(s.portalEnd!=null&&s.portalStart!=null&&s.portalUntil>now
                    &&s.portalDimension==level.dimension()){
                if(now%3==0){
                    portalParticles(level,s.portalStart);
                    portalParticles(level,s.portalEnd);
                }
                // Owner-only: no instant A->B->A bounce in the same tick.
                if(now>=s.portalCooldown){
                    Vec3 from=null,to=null;
                    if(p.position().distanceToSqr(s.portalStart)<1.6*1.6){
                        from=s.portalStart;to=s.portalEnd;
                    }else if(p.position().distanceToSqr(s.portalEnd)<1.6*1.6){
                        from=s.portalEnd;to=s.portalStart;
                    }
                    if(from!=null&&safe(level,to)){
                        teleport(p,level,to);
                        p.fallDistance=0;
                        s.portalCooldown=now+30;
                        portalParticles(level,to);
                    }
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
        if(s.trapUntil>0&&now>=s.trapUntil){
            s.trapUntil=0;s.trapCenter=null;
            s.trapVictims.clear();s.trapTriggered.clear();
        }
        if(s.portalUntil>0&&(now>=s.portalUntil
            ||(s.portalDimension!=null&&s.portalDimension!=p.level().dimension()))){
            s.portalStart=null;s.portalEnd=null;s.portalUntil=0;s.portalDimension=null;
        }
    }

    private static void portalParticles(ServerLevel level,Vec3 at){
        // Wide, dense vertical cylinder so both portal entrances remain obvious.
        level.sendParticles(ParticleTypes.REVERSE_PORTAL,at.x,at.y+1.0,at.z,
            70,0.65,0.85,0.65,0.04);
        level.sendParticles(ParticleTypes.END_ROD,at.x,at.y+1.0,at.z,
            32,0.55,0.9,0.55,0.02);
    }

    /** Called before damage. True means vanilla damage remains enabled. */
    public static boolean allowDamage(LivingEntity target,DamageSource source,float amount){
        if(target instanceof ServerPlayer victim&&ManaManager.equipped(victim,SpellType.UNDYING_WILL)
                &&amount>=victim.getHealth()&&amount>0){
            long now=victim.level().getGameTime();
            long last=victim.getAttachedOrElse(SpellData.UNDYING_LAST,-18000L);
            if(now-last>=UNDYING_COOLDOWN){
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
