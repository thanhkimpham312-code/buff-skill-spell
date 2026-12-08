package dev.thanhkimpham.bss;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import dev.thanhkimpham.bss.buff.*;
import dev.thanhkimpham.bss.network.*;
import dev.thanhkimpham.bss.skill.SkillManager;
import dev.thanhkimpham.bss.skill.StunManager;
import dev.thanhkimpham.bss.creative.CreativeBooks;
import dev.thanhkimpham.bss.spell.*;
import dev.thanhkimpham.bss.sacrifle.*;

public final class BuffSkillSpellMod implements ModInitializer {
    public static final String MOD_ID = "buff_skill_spell";

    @Override
    public void onInitialize() {
        // Ensure the persistent attachment is registered.
        BuffData.LEVELS.toString();
        SpellData.UNLOCKED.toString();
        SpellData.EQUIPPED.toString();
        SpellData.MANA.toString();
        SpellData.UNDYING_LAST.toString();
        SpellBooks.register();
        SacrifleData.OWNED.toString();
        SacrifleData.LAST_CAST.toString();
        SacrifleData.NEW_OWNED.toString();
        SacrifleData.EQUIPPED.toString();
        SacrifleData.WORLD_LAST.toString();
        SacrifleData.MIRROR_LAST.toString();
        SacrifleData.MIRROR_RETURN.toString();
        SacrifleData.WORLD_HEAL_LOCK.toString();
        SacrifleData.FATE_LAST.toString();
        SacrifleData.HOLLOW_LAST.toString();
        SacrifleData.FATE_HEAL_LOCK.toString();
        SacrifleData.FATE_MANA_LOCK.toString();
        TimeStopSigil.register();
        SacrifleSigils.register();
        SacrifleBooks.register();
        CreativeBooks.register();

        PayloadTypeRegistry.playC2S().register(UpgradeBuffC2SPayload.ID, UpgradeBuffC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BuffStateS2CPayload.ID, BuffStateS2CPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SkillActionC2SPayload.ID, SkillActionC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SkillMotionS2CPayload.ID, SkillMotionS2CPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SpellActionC2SPayload.ID, SpellActionC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SpellStateS2CPayload.ID, SpellStateS2CPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(TimeStopC2SPayload.ID, TimeStopC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SpellEquipC2SPayload.ID, SpellEquipC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SacrifleEquipC2SPayload.ID, SacrifleEquipC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SacrifleStateS2CPayload.ID, SacrifleStateS2CPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TimeStopC2SPayload.ID,
            (payload,context)->SacrifleManager.cast(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(SpellEquipC2SPayload.ID,(payload,context)->{
            if(payload.index()>=0)ManaManager.toggle(context.player(),payload.index());
            ManaManager.sync(context.player());
        });
        ServerPlayNetworking.registerGlobalReceiver(SacrifleEquipC2SPayload.ID,(payload,context)->{
            if(payload.index()>=0)SacrifleManager.toggle(context.player(),payload.index());
            SacrifleManager.sync(context.player());
            ManaManager.sync(context.player());
        });

        ServerPlayNetworking.registerGlobalReceiver(SpellActionC2SPayload.ID, (payload, context) ->
                SpellEngine.handle(context.player(), payload.action()));

        ServerPlayNetworking.registerGlobalReceiver(SkillActionC2SPayload.ID, (payload, context) ->
                SkillManager.handle(context.player(), payload.action(), payload.pressed()));

        ServerPlayNetworking.registerGlobalReceiver(UpgradeBuffC2SPayload.ID, (payload, context) -> {
            // index -1 requests the current state without changing Buffs.
            if (payload.index() >= 0) {
                BuffManager.upgrade(context.player(), payload.index());
            }
            BuffManager.sync(context.player());
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            SkillManager.clear(handler.player);
            SpellEngine.clear(handler.player);
            ManaManager.clear(handler.player);
            TimeStopManager.onDisconnect(handler.player);
            SacrifleEngine.onDisconnect(handler.player);
        });

        // Respawn replaces the player object but keeps its UUID. Reset all
        // transient timers, so 8-second cooldowns cannot become 500+ seconds.
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer,newPlayer,alive)->{
            SkillManager.clear(oldPlayer);
            SpellEngine.clear(oldPlayer);
            ManaManager.clear(oldPlayer);
            BuffEffects.applyAttributes(newPlayer);
            BuffManager.sync(newPlayer);
            ManaManager.sync(newPlayer);
            SacrifleManager.sync(newPlayer);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            SkillManager.clear(handler.player);
            SpellEngine.clear(handler.player);
            ManaManager.clear(handler.player);
            BuffEffects.applyAttributes(handler.player);
            TimeStopManager.applyPenalty(handler.player);
            BuffManager.sync(handler.player);
            ManaManager.sync(handler.player);
            SacrifleManager.sync(handler.player);
            SacrifleEngine.recoverPlayer(handler.player);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            TimeStopManager.tick(server);
            StunManager.tick(server);
            // All other Sacrifle timers/effects pause with the world.
            if(!TimeStopManager.anyTimeStopped())SacrifleEngine.tick(server);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                TimeStopManager.applyPenalty(player);
                if (TimeStopManager.frozen((net.minecraft.server.level.ServerLevel)player.level(),player)) continue;
                BuffEffects.applyAttributes(player);
                SkillManager.tick(player);
                SpellEngine.tick(player);
                ManaManager.tick(player);
                // 5 seconds at 20 TPS. At level five, 1 HP per pulse.
                if (player.tickCount % 100 == 0 && player.isAlive()) {
                    int regen = BuffManager.level(player, BuffType.REGENERATION);
                    if (regen > 0 && player.getHealth() < player.getMaxHealth()) {
                        player.heal(regen * 0.2f);
                    }
                }
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                TimeStopManager.allowDamage(entity, source)
                    && SacrifleEngine.allowDamage(entity, source)
                    && SkillManager.allowDamage(entity, source)
                    && SpellEngine.allowDamage(entity, source, amount));

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (blocked || damageTaken <= 0) return;
            SpellEngine.afterDamage(entity, source, damageTaken);
            SacrifleEngine.afterDamage(entity, source, damageTaken);
            if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
            if (source.getEntity() instanceof ServerPlayer attacker && attacker != entity) {
                int level = BuffManager.level(attacker, BuffType.LIFESTEAL);
                if (level > 0 && attacker.isAlive()) {
                    attacker.heal(damageTaken * 0.01f * level);
                }
            }
        });
    }
}
