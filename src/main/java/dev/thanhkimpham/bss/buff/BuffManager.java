package dev.thanhkimpham.bss.buff;

import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import dev.thanhkimpham.bss.network.BuffStateS2CPayload;

/** All XP accounting and level changes happen on the logical server. */
public final class BuffManager {
    private BuffManager() {}

    public static int level(ServerPlayer player, BuffType type) {
        int stored = player.getAttachedOrElse(BuffData.LEVELS, Map.of()).getOrDefault(type.id(), 0);
        return Math.max(0, Math.min(BuffType.MAX_LEVEL, stored));
    }

    /** Returns true only after a validated, paid upgrade. */
    public static boolean upgrade(ServerPlayer player, int index) {
        BuffType[] types = BuffType.values();
        if (index < 0 || index >= types.length) return false;
        BuffType type = types[index];
        int old = level(player, type);
        int cost = BuffType.costForNextLevel(old);
        if (cost < 0 || player.totalExperience < cost) return false;
        player.giveExperiencePoints(-cost);
        Map<String, Integer> next = new HashMap<>(player.getAttachedOrElse(BuffData.LEVELS, Map.of()));
        next.put(type.id(), old + 1);
        player.setAttached(BuffData.LEVELS, Map.copyOf(next));
        BuffEffects.applyAttributes(player);
        return true;
    }

    public static void sync(ServerPlayer player) {
        StringJoiner values = new StringJoiner(",");
        for (BuffType type : BuffType.values()) {
            values.add(Integer.toString(level(player, type)));
        }
        ServerPlayNetworking.send(player, new BuffStateS2CPayload(values.toString(), Math.max(0, player.totalExperience)));
    }
}

