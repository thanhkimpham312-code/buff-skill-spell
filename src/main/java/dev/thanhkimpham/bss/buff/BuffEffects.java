package dev.thanhkimpham.bss.buff;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import dev.thanhkimpham.bss.BuffSkillSpellMod;

/**
 * Moderate caps: +10 max HP; +15% attack speed; +12.5% movement;
 * +30% knockback resistance; +1 melee damage, at level five.
 */
public final class BuffEffects {
    private BuffEffects() {}

    public static void applyAttributes(ServerPlayer player) {
        update(player, BuffType.MAX_HEALTH, Attributes.MAX_HEALTH, 2.0, AttributeModifier.Operation.ADD_VALUE);
        update(player, BuffType.STRENGTH, Attributes.ATTACK_DAMAGE, 0.2, AttributeModifier.Operation.ADD_VALUE);
        update(player, BuffType.ATTACK_SPEED, Attributes.ATTACK_SPEED, 0.03, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        update(player, BuffType.AGILITY, Attributes.MOVEMENT_SPEED, 0.025, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        update(player, BuffType.POISE, Attributes.KNOCKBACK_RESISTANCE, 0.06, AttributeModifier.Operation.ADD_VALUE);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void update(ServerPlayer player, BuffType type, Holder<Attribute> attribute,
                               double step, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        Identifier id = Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID, "buff/" + type.id());
        int level = BuffManager.level(player, type);
        AttributeModifier existing = instance.getModifier(id);
        double wanted = level * step;

        if (level == 0) {
            if (existing != null) instance.removeModifier(id);
        } else if (existing == null || Math.abs(existing.amount() - wanted) > 1.0e-6
                || existing.operation() != operation) {
            if (existing != null) instance.removeModifier(id);
            instance.addTransientModifier(new AttributeModifier(id, wanted, operation));
        }
    }
}

