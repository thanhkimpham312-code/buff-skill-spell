package dev.thanhkimpham.bss.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.thanhkimpham.bss.client.SkillMotionClient;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Actual forward 360-degree somersault on the whole third-person model. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarMotionMixin {
 @Inject(method="setupRotations",at=@At("TAIL"))
 private void bss$roll(AvatarRenderState state,PoseStack pose,float yaw,float scale,CallbackInfo ci){
  float t=SkillMotionClient.rollProgress(state.id);
  if(t<0)return;
  pose.translate(0,0.95,0);
  pose.mulPose(Axis.XP.rotationDegrees(-360f*t));
  pose.translate(0,-0.95,0);
 }
}
