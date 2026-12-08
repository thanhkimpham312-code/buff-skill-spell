package dev.thanhkimpham.bss.mixin;
import dev.thanhkimpham.bss.skill.StunManager;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cancel the outer mob tick too, so AI and attacks truly stop for 15 ticks. */
@Mixin(Mob.class)
public abstract class MobStunMixin {
 @Inject(method="tick",at=@At("HEAD"),cancellable=true)
 private void bss$stunMob(CallbackInfo ci){
  if(StunManager.stunned((Mob)(Object)this))ci.cancel();
 }
}
