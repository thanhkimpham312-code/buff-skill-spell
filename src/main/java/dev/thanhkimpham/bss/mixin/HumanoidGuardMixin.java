package dev.thanhkimpham.bss.mixin;
import dev.thanhkimpham.bss.client.SkillMotionClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Two protective arms held in front of the player; crouched during the roll. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidGuardMixin {
 @Inject(method="setupAnim",at=@At("TAIL"))
 private void bss$guard(HumanoidRenderState state,CallbackInfo ci){
  if(!(state instanceof AvatarRenderState avatar))return;
  HumanoidModel<?> model=(HumanoidModel<?>)(Object)this;
  if(SkillMotionClient.guarding(avatar.id)){
    model.rightArm.xRot=-1.25f;model.leftArm.xRot=-1.25f;
    model.rightArm.yRot=-0.35f;model.leftArm.yRot=0.35f;
    model.body.xRot=0.12f;
  }else if(SkillMotionClient.rollProgress(avatar.id)>=0){
    model.rightArm.xRot=-2.15f;model.leftArm.xRot=-2.15f;
    model.head.xRot=0.4f;model.body.xRot=0.45f;
  }
 }
}
