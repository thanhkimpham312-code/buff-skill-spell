package dev.thanhkimpham.bss.mixin;

import dev.thanhkimpham.bss.client.SkillMotionClient;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mirrors the server's 0.5-second low hitbox on client-controlled movement. */
@Mixin(Player.class)
public abstract class ClientRollPoseMixin {
    @Inject(method = "getDesiredPose", at = @At("HEAD"), cancellable = true)
    private void bss$clientRollHitbox(CallbackInfoReturnable<Pose> cir) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide() && SkillMotionClient.rolling(player.getId())) {
            cir.setReturnValue(Pose.SWIMMING);
        }
    }
}
