package dev.thanhkimpham.bss.mixin;
import dev.thanhkimpham.bss.skill.SkillManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Lower roll hitbox without applying the swimming pose or its animation. */
@Mixin(Avatar.class)
public abstract class PlayerRollPoseMixin {
 @Inject(method="getDefaultDimensions",at=@At("HEAD"),cancellable=true)
 private void bss$rollBox(Pose pose,CallbackInfoReturnable<EntityDimensions> cir){
  if((Object)this instanceof ServerPlayer player && SkillManager.rolling(player))
   cir.setReturnValue(EntityDimensions.scalable(0.6f,0.6f).withEyeHeight(0.5f));
 }
}
