package dev.thanhkimpham.bss.mixin;

import dev.thanhkimpham.bss.skill.SkillManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A roll changes the actual server collision volume, not only the player model.
 * Returning SWIMMING to vanilla's pose selection keeps the normal "can fit"
 * safety checks and automatically restores a standing/crouching pose afterward.
 */
@Mixin(Player.class)
public abstract class PlayerRollPoseMixin {
    @Inject(method = "getDesiredPose", at = @At("HEAD"), cancellable = true)
    private void bss$serverRollHitbox(CallbackInfoReturnable<Pose> cir) {
        if ((Object) this instanceof ServerPlayer player && SkillManager.rolling(player)) {
            cir.setReturnValue(Pose.SWIMMING);
        }
    }
}
