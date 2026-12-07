package dev.thanhkimpham.bss;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import dev.thanhkimpham.bss.buff.*;
import dev.thanhkimpham.bss.network.*;

public final class BuffSkillSpellMod implements ModInitializer {
    public static final String MOD_ID = "buff_skill_spell";

    @Override
    public void onInitialize() {
        // Ensure the persistent attachment is registered.
        BuffData.LEVELS.toString();

        PayloadTypeRegistry.playC2S().register(UpgradeBuffC2SPayload.ID, UpgradeBuffC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BuffStateS2CPayload.ID, BuffStateS2CPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(UpgradeBuffC2SPayload.ID, (payload, context) -> {
            // index -1 requests the current state without changing Buffs.
            if (payload.index() >= 0) {
                BuffManager.upgrade(context.player(), payload.index());
            }
            BuffManager.sync(context.player());
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            BuffEffects.applyAttributes(handler.player);
            BuffManager.sync(handler.player);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                BuffEffects.applyAttributes(player);
                // 5 seconds at 20 TPS. At level five, 1 HP per pulse.
                if (player.tickCount % 100 == 0 && player.isAlive()) {
                    int regen = BuffManager.level(player, BuffType.REGENERATION);
                    if (regen > 0 && player.getHealth() < player.getMaxHealth()) {
                        player.heal(regen * 0.2f);
                    }
                }
            }
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (blocked || damageTaken <= 0 || !source.is(DamageTypes.PLAYER_ATTACK)) return;
            if (source.getEntity() instanceof ServerPlayer attacker && attacker != entity) {
                int level = BuffManager.level(attacker, BuffType.LIFESTEAL);
                if (level > 0 && attacker.isAlive()) {
                    attacker.heal(damageTaken * 0.01f * level);
                }
            }
        });
    }
}

