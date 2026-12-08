package dev.thanhkimpham.bss.mixin;
import dev.thanhkimpham.bss.client.SkillMotionClient;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Predict server-validated low roll hitbox; keep normal renderer pose. */
@Mixin(Avatar.class)
public abstract class ClientRollPoseMixin {
 @Inject(method="getDefaultDimensions",at=@At("HEAD"),cancellable=true)
 private void bss$rollBox(Pose pose,CallbackInfoReturnable<EntityDimensions> cir){
  if((Object)this instanceof Player player && player.level().isClientSide()
      && SkillMotionClient.rolling(player.getId()))
   cir.setReturnValue(EntityDimensions.scalable(0.6f,0.6f).withEyeHeight(0.5f));
 }
}
