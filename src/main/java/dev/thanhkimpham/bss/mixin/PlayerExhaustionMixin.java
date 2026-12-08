package dev.thanhkimpham.bss.mixin;
import dev.thanhkimpham.bss.buff.BuffManager;
import dev.thanhkimpham.bss.buff.BuffType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
/** Endurance: less exhaustion from movement, sprinting, swimming and jumping. */
@Mixin(Player.class)
public abstract class PlayerExhaustionMixin {
 @ModifyVariable(method="causeFoodExhaustion",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private float bss$endurance(float amount){
  if((Object)this instanceof ServerPlayer player){
   int level=BuffManager.level(player,BuffType.ENDURANCE);
   if(level>0&&(player.isSprinting()||player.isSwimming()
       ||player.getDeltaMovement().horizontalDistanceSqr()>0.003
       ||player.getDeltaMovement().y>0.07))
    return amount*(1f-0.06f*level);
  }
  return amount;
 }
}
