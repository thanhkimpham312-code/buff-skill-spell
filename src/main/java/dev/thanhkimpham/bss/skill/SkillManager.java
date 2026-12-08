package dev.thanhkimpham.bss.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import dev.thanhkimpham.bss.sacrifle.TimeStopManager;
import dev.thanhkimpham.bss.sacrifle.SacrifleEngine;
import dev.thanhkimpham.bss.network.SkillMotionS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/**
 * Server-authoritative movement, defense and timed parry/counter.
 * No client may set a cooldown, invulnerability duration or damage multiplier.
 *
 * All durations are in Minecraft ticks (20 ticks ~ 1 second).
 */
public final class SkillManager {
    private SkillManager() {}

    private static final Map<UUID, CombatState> STATES = new HashMap<>();

    // Dash, Parry, Backstep, Roll. Block has no cooldown (held defense).
    private static final int[] COOLDOWNS = {20, 20, 20, 20};
    private static final int PARRY_STUN_TICKS = 15;
    private static final int PARRY_ACTIVE_TICKS = 20; // 1 second
    private static final int AUTO_COUNTER_DELAY = 3;
    private static final double AUTO_COUNTER_RANGE_SQ = 16.0;
    private static final int GUARD_PACKET_TIMEOUT = 12;
    private static final int ROLL_HITBOX_TICKS = 10; // Matches the 0.5s forward-roll animation.
    private static final int BLOCK_HUNGER_COST = 1; // half of one drumstick per blocked hit

    private static final class CombatState {
        final long[] cooldownEnds = new long[4];
        long parryExpires = -1;
        long dodgeExpires = -1;
        long rollExpires = -1;
        long guardExpires = -1;
        long lastGuardVisual = -1;
        LivingEntity automaticCounterTarget;
        long automaticCounterAt = -1;
        boolean executingCounter;
    }

    private static CombatState state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new CombatState());
    }

    private static void animate(ServerPlayer p,int action,boolean on){
      for(ServerPlayer viewer:p.level().getServer().getPlayerList().getPlayers())
        if(viewer.level()==p.level()&&viewer.distanceToSqr(p)<16384)
          ServerPlayNetworking.send(viewer,new SkillMotionS2CPayload(p.getId(),action,on));
    }
    public static void clear(ServerPlayer player) {
        CombatState state=STATES.remove(player.getUUID());
        if(state!=null&&state.guardExpires>=0)animate(player,4,false);
        if(state!=null&&state.rollExpires>=0)player.refreshDimensions();
    }

    /** The server decides when the player uses the lowered, real collision box. */
    public static boolean rolling(ServerPlayer player) {
        CombatState state = STATES.get(player.getUUID());
        return state != null && player.isAlive() && player.tickCount <= state.rollExpires;
    }

    public static void handle(ServerPlayer player, int actionId, boolean pressed) {
        SkillAction action = SkillAction.fromId(actionId);
        if (action == null) return;

        CombatState state = state(player);
        long now = player.tickCount;

        if (!player.isAlive() || player.isSpectator() || TimeStopManager.casting(player)
                || SacrifleEngine.channeling(player) || StunManager.stunned(player)) {
            state.guardExpires = -1;
            return;
        }

        // Client sends release and a heartbeat every few ticks while 5 is held.
        if (action == SkillAction.BLOCK) {
            boolean wasGuarding = now <= state.guardExpires;
            boolean canBlock = pressed && player.getFoodData().getFoodLevel() >= BLOCK_HUNGER_COST;
            state.guardExpires = canBlock ? now + GUARD_PACKET_TIMEOUT : -1;
            if(!canBlock&&wasGuarding)animate(player,4,false);
            if (canBlock && !wasGuarding) {
                animate(player,4,true);
                player.swing(InteractionHand.OFF_HAND, true);
                player.displayClientMessage(Component.translatable("skill.buff_skill_spell.block"), true);
                guardEffects(player, true);
            } else if (pressed && !canBlock && wasGuarding) {
                player.displayClientMessage(Component.translatable("skill.buff_skill_spell.no_food"), true);
            }
            return;
        }

        // Never accept movement/parry as a repeated hold action.
        if (!pressed) return;

        int index = action.ordinal();
        if (now < state.cooldownEnds[index]) {
            player.displayClientMessage(Component.translatable("skill.buff_skill_spell.cooldown",
                    Math.max(1, (state.cooldownEnds[index] - now + 19) / 20)), true);
            return;
        }

        if (action == SkillAction.ROLL && !player.onGround()) return;
        state.cooldownEnds[index] = now + COOLDOWNS[index];
        if(now<=state.guardExpires)animate(player,4,false);
        state.guardExpires = -1;

        switch (action) {
            case DASH -> {
                impulse(player, 1.24 * 1.5, false);
                // Phantom Step: very short dodge after dashing.
                state.dodgeExpires = now + 5;
            }
            case PARRY -> {
                state.parryExpires = now + PARRY_ACTIVE_TICKS;
                // A fresh attempt clears any previous pending retaliation.
                state.automaticCounterTarget = null;
                state.automaticCounterAt = -1;
            }
            case BACKSTEP -> impulse(player, 0.83, true);
            case ROLL -> {
                state.rollExpires = now + ROLL_HITBOX_TICKS - 1;
                // Lower the real collision dimensions, but do not force the
                // swimming pose (it makes the rolling model clip through ground).
                player.refreshDimensions();
                animate(player,3,true);
                impulse(player, 1.02, false);
                state.dodgeExpires = now + 9;
            }
            default -> { return; }
        }

        skillEffects(player, action);
        player.displayClientMessage(Component.translatable("skill.buff_skill_spell." + action.name().toLowerCase()), true);
    }

    private static void skillEffects(ServerPlayer player, SkillAction action) {
        if (!(player.level() instanceof ServerLevel level)) return;
        // Networked arm swing and visible particles; no extra animation library.
        player.swing(action == SkillAction.PARRY ? InteractionHand.OFF_HAND :
            InteractionHand.MAIN_HAND, true);
        double x=player.getX(), y=player.getY()+0.8, z=player.getZ();
        switch(action){
            case DASH -> {
                level.sendParticles(ParticleTypes.CLOUD,x,y,z,25,0.35,0.6,0.35,0.10);
                level.sendParticles(ParticleTypes.END_ROD,x,y,z,12,0.35,0.5,0.35,0.15);
            }
            case BACKSTEP -> level.sendParticles(ParticleTypes.POOF,x,y-0.3,z,
                30,0.45,0.2,0.45,0.08);
            case ROLL -> {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK,x,y-0.4,z,
                    7,0.45,0.25,0.45,0.02);
                level.sendParticles(ParticleTypes.CLOUD,x,y-0.5,z,
                    35,0.6,0.2,0.6,0.06);
            }
            case PARRY -> level.sendParticles(ParticleTypes.CRIT,x,y,z,
                25,0.4,0.4,0.4,0.15);
            default -> {}
        }
    }
    private static void guardEffects(ServerPlayer player, boolean raised) {
        if (!(player.level() instanceof ServerLevel level))return;
        level.sendParticles(raised?ParticleTypes.ENCHANT:ParticleTypes.CRIT,
            player.getX(),player.getY()+1.0,player.getZ(),
            raised?15:18,0.5,0.6,0.5,0.05);
    }
    private static void impulse(ServerPlayer player, double speed, boolean reverse) {
        double radians = Math.toRadians(player.getYRot());
        double sign = reverse ? -1.0 : 1.0;
        Vec3 facing = new Vec3(-Math.sin(radians) * sign, 0.0, Math.cos(radians) * sign);
        double vertical = Math.max(player.getDeltaMovement().y, player.onGround() ? 0.10 : 0.0);
        player.setDeltaMovement(facing.x * speed, vertical, facing.z * speed);
        player.hurtMarked = true;
        // Send authoritative velocity to the actor's client as well.
        player.connection.send(new ClientboundSetEntityMotionPacket(player));

        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.15,
                    player.getZ(), 9, 0.25, 0.10, 0.25, 0.035);
        }
    }

    public static boolean allowDamage(net.minecraft.world.entity.LivingEntity victim, DamageSource source) {
        if (!(victim instanceof ServerPlayer player)) return true;
        CombatState state = STATES.get(player.getUUID());
        if (state == null) return true;

        long now = player.tickCount;
        // Never dodge environmental hazards (fire/lava, drowning, fall).
        boolean isAttack = source.getDirectEntity() != null || source.getEntity() != null;
        if (!isAttack) return true;

        if (now <= state.dodgeExpires) return false;

        if (now <= state.parryExpires && facesSource(player, source)) {
            state.parryExpires = -1;
            // Blocking the hit requires ONE correctly timed key press.
            // Only direct melee attackers within range are eligible for the auto-counter.
            Entity attacker = source.getEntity();
            if (attacker instanceof LivingEntity living && attacker != player
                    && attacker == source.getDirectEntity()
                    && attacker.level() == player.level()
                    && attacker.distanceToSqr(player) <= AUTO_COUNTER_RANGE_SQ) {
                state.automaticCounterTarget = living;
                state.automaticCounterAt = now + AUTO_COUNTER_DELAY;
            }
            if(attacker instanceof LivingEntity struck && struck!=player
                && struck.level() instanceof ServerLevel stunWorld)
                StunManager.stun(struck,stunWorld,PARRY_STUN_TICKS);
            player.displayClientMessage(Component.translatable("skill.buff_skill_spell.parry_success"), true);
            if (player.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.1,
                        player.getZ(), 10, 0.32, 0.32, 0.32, 0.1);
            }
            return false;
        }
        // Block cancels the full frontal attack if the player has food.
        return !blockHit(player,source,state);
    }

    /** Block exactly one incoming frontal hit and charge one hunger point. */
    private static boolean blockHit(ServerPlayer victim, DamageSource source, CombatState state) {
        if(state==null||victim.tickCount>state.guardExpires
            ||!facesSource(victim,source))return false;
        int food=victim.getFoodData().getFoodLevel();
        if(food<BLOCK_HUNGER_COST){
            state.guardExpires=-1;animate(victim,4,false);
            victim.displayClientMessage(Component.translatable("skill.buff_skill_spell.no_food"),true);
            return false;
        }
        // Each fully blocked hit consumes one hunger point, server-authoritatively.
        victim.getFoodData().setFoodLevel(food-BLOCK_HUNGER_COST);
        if(state.lastGuardVisual!=victim.tickCount){
            state.lastGuardVisual=victim.tickCount;
            guardEffects(victim,false);
        }
        victim.displayClientMessage(Component.translatable("skill.buff_skill_spell.block_hit"),true);
        return true;
    }

    /**
     * Automatic parry retaliation is executed by the server shortly after the
     * successful defense. No second input, click or follow-up timing is required.
     */
    public static void tick(ServerPlayer player) {
        CombatState state = STATES.get(player.getUUID());
        if (state == null) return;
        if (state.rollExpires >= 0 && player.tickCount > state.rollExpires) {
            state.rollExpires = -1;
            player.refreshDimensions();
        }
        if (state.automaticCounterTarget == null
                || player.tickCount < state.automaticCounterAt) return;

        LivingEntity target = state.automaticCounterTarget;
        state.automaticCounterTarget = null; // Consume before attacking, never double-trigger.
        state.automaticCounterAt = -1;

        if (!player.isAlive() || player.isSpectator() || !target.isAlive()
                || player.level() != target.level()
                || player.distanceToSqr(target) > AUTO_COUNTER_RANGE_SQ) return;

        // A genuine vanilla player attack uses held weapon damage, enchantments,
        // armor and existing Buffs. This flag boosts ONLY this automatic strike.
        state.executingCounter = true;
        try {
            player.swing(InteractionHand.MAIN_HAND, true);
            player.attack(target);
        } finally {
            state.executingCounter = false;
        }
        player.displayClientMessage(Component.translatable("skill.buff_skill_spell.perfect_timing"), true);
    }

    /** Perfect Timing is applied only to the server-triggered counterattack. */
    public static float counterMultiplier(ServerPlayer attacker) {
        CombatState state = STATES.get(attacker.getUUID());
        return state != null && state.executingCounter ? 1.5f : 1.0f;
    }

    private static boolean facesSource(ServerPlayer defender, DamageSource source) {
        Vec3 sourcePosition = source.getSourcePosition();
        if(sourcePosition==null&&source.getEntity()!=null)
            sourcePosition=source.getEntity().position();
        if(sourcePosition==null&&source.getDirectEntity()!=null)
            sourcePosition=source.getDirectEntity().position();
        if(sourcePosition==null)return false;

        Vec3 towards = sourcePosition.subtract(defender.position());
        double lengthSq = towards.x * towards.x + towards.z * towards.z;
        if (lengthSq < 0.0001) return false;

        double yaw = Math.toRadians(defender.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double dot = (towards.x * forwardX + towards.z * forwardZ) / Math.sqrt(lengthSq);
        return dot > 0.15;
    }
}
