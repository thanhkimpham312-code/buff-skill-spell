package dev.thanhkimpham.bss.mixin;
import dev.thanhkimpham.bss.sacrifle.TimeStopManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
 @Inject(method="tickNonPassenger",at=@At("HEAD"),cancellable=true)
 private void bss$freezeNormalEntities(Entity e,CallbackInfo ci){
  if(TimeStopManager.frozen((ServerLevel)(Object)this,e))ci.cancel();
 }
 @Inject(method="tickPassenger",at=@At("HEAD"),cancellable=true)
 private void bss$freezeRidingEntities(Entity vehicle,Entity e,CallbackInfo ci){
  if(TimeStopManager.frozen((ServerLevel)(Object)this,e))ci.cancel();
 }
}
