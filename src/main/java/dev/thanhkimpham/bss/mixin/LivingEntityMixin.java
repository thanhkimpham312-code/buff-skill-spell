package dev.thanhkimpham.bss.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import dev.thanhkimpham.bss.buff.BuffManager;
import dev.thanhkimpham.bss.buff.BuffType;
import dev.thanhkimpham.bss.skill.SkillManager;
import dev.thanhkimpham.bss.skill.StunManager;
import dev.thanhkimpham.bss.sacrifle.SacrifleManager;
import dev.thanhkimpham.bss.spell.SpellEngine;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method="tick",at=@At("HEAD"),cancellable=true)
    private void bss$stunned(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        if(StunManager.stunned((LivingEntity)(Object)this))ci.cancel();
    }

    @ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float bss$healingEfficiency(float amount) {
        if ((Object) this instanceof ServerPlayer player) {
            return amount * (1f + BuffManager.level(player, BuffType.HEALING_EFFICIENCY) * 0.04f)
                    * SacrifleManager.healingMultiplier(player);
        }
        return amount;
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float bss$damageBonuses(float amount, ServerLevel world, DamageSource source, float originalAmount) {
        if ((Object) this instanceof ServerPlayer player) {
            int ironBody = BuffManager.level(player, BuffType.IRON_BODY);
            amount *= 1f - ironBody * 0.03f;

            if (source.is(DamageTypes.FALL)) {
                amount *= 1f - BuffManager.level(player, BuffType.FEATHERFALL) * 0.12f;
            }
        }
        if (source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof ServerPlayer attacker
                && attacker.fallDistance > 0f && !attacker.onGround() && !attacker.isSprinting()) {
            amount *= 1f + BuffManager.level(attacker, BuffType.PRECISION) * 0.04f;
        }
        if (source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof ServerPlayer attacker) {
            amount *= SkillManager.counterMultiplier(attacker);
            amount *= SpellEngine.berserkerMultiplier(attacker);
        }
        return amount;
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void bss$armorBreak(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (source.getEntity() instanceof ServerPlayer attacker && source.is(DamageTypes.PLAYER_ATTACK)) {
            int level = BuffManager.level(attacker, BuffType.ARMOR_BREAK);
            if (level > 0) {
                float afterArmor = cir.getReturnValueF();
                // Restore up to 20% of damage normally stopped by armor.
                cir.setReturnValue(afterArmor + Math.max(0f, amount - afterArmor) * level * 0.04f);
            }
        }
    }

    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), argsOnly = true)
    private MobEffectInstance bss$resistance(MobEffectInstance effect) {
        if ((Object) this instanceof ServerPlayer player
                && effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            int level = BuffManager.level(player, BuffType.RESISTANCE);
            if (level > 0 && effect.getDuration() > 1) {
                int duration = Math.max(1, Math.round(effect.getDuration() * (1f - 0.06f * level)));
                return new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(),
                        effect.isAmbient(), effect.isVisible(), effect.showIcon());
            }
        }
        return effect;
    }
}
