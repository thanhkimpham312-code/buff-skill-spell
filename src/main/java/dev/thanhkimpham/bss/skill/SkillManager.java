package dev.thanhkimpham.bss.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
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
    private static final int[] COOLDOWNS = {50, 32, 25, 36};
    private static final int PARRY_ACTIVE_TICKS = 6;
    private static final int COUNTER_START_DELAY = 3;
    private static final int COUNTER_END_DELAY = 18;
    private static final int GUARD_PACKET_TIMEOUT = 12;

    private static final class CombatState {
        final long[] cooldownEnds = new long[4];
        long parryExpires = -1;
        long dodgeExpires = -1;
        long guardExpires = -1;
        long counterStarts = -1;
        long counterExpires = -1;
    }

    private static CombatState state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new CombatState());
    }

    public static void clear(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    public static void handle(ServerPlayer player, int actionId, boolean pressed) {
        SkillAction action = SkillAction.fromId(actionId);
        if (action == null) return;

        CombatState state = state(player);
        long now = player.tickCount;

        if (!player.isAlive() || player.isSpectator()) {
            state.guardExpires = -1;
            return;
        }

        // Client sends release and a heartbeat every few ticks while G is held.
        if (action == SkillAction.BLOCK) {
            state.guardExpires = pressed ? now + GUARD_PACKET_TIMEOUT : -1;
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
        state.guardExpires = -1;

        switch (action) {
            case DASH -> {
                impulse(player, 1.24, false);
                // Phantom Step: very short dodge after dashing.
                state.dodgeExpires = now + 5;
            }
            case PARRY -> {
                state.parryExpires = now + PARRY_ACTIVE_TICKS;
                // A miss clears previous counter windows; no free counterattack.
                state.counterStarts = -1;
                state.counterExpires = -1;
            }
            case BACKSTEP -> impulse(player, 0.83, true);
            case ROLL -> {
                impulse(player, 1.02, false);
                state.dodgeExpires = now + 9;
            }
            default -> { return; }
        }

        player.displayClientMessage(Component.translatable("skill.buff_skill_spell." + action.name().toLowerCase()), true);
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
            state.counterStarts = now + COUNTER_START_DELAY;
            state.counterExpires = now + COUNTER_END_DELAY;
            player.displayClientMessage(Component.translatable("skill.buff_skill_spell.parry_success"), true);
            if (player.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.1,
                        player.getZ(), 10, 0.32, 0.32, 0.32, 0.1);
            }
            return false;
        }
        return true;
    }

    /** Only damage from the front while actively holding Block is mitigated. */
    public static float guardMultiplier(ServerPlayer victim, DamageSource source) {
        CombatState state = STATES.get(victim.getUUID());
        return state != null && victim.tickCount <= state.guardExpires
                && facesSource(victim, source) ? 0.4f : 1.0f;
    }

    /** Perfect Timing: next melee hit during the short counter window. */
    public static float counterMultiplier(ServerPlayer attacker) {
        CombatState state = STATES.get(attacker.getUUID());
        if (state == null) return 1.0f;
        long now = attacker.tickCount;
        if (now >= state.counterStarts && now <= state.counterExpires) {
            state.counterStarts = -1;
            state.counterExpires = -1;
            attacker.displayClientMessage(Component.translatable("skill.buff_skill_spell.perfect_timing"), true);
            return 1.5f;
        }
        return 1.0f;
    }

    private static boolean facesSource(ServerPlayer defender, DamageSource source) {
        Vec3 sourcePosition = source.getSourcePosition();
        if (sourcePosition == null) return false;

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
