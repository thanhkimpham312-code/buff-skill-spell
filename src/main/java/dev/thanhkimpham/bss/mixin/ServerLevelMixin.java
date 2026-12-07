package dev.thanhkimpham.bss.mixin;
import dev.thanhkimpham.bss.sacrifle.TimeStopManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.BooleanSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
 /** Stop block ticks, redstone, weather, world clock and all entities except caster. */
 @Inject(method="tick",at=@At("HEAD"),cancellable=true)
 private void bss$freezeWorld(BooleanSupplier timeLeft,CallbackInfo ci){
  ServerLevel level=(ServerLevel)(Object)this;
  if(!TimeStopManager.stopped(level))return;
  ServerPlayer caster=TimeStopManager.caster(level);
  if(caster!=null&&caster.isAlive()){
   level.tickNonPassenger(caster); // Manually tick the one unfrozen entity.
  }
  ci.cancel();
 }

 @Inject(method="tickNonPassenger",at=@At("HEAD"),cancellable=true)
 private void bss$freezeNormalEntities(Entity e,CallbackInfo ci){
  if(TimeStopManager.frozen((ServerLevel)(Object)this,e))ci.cancel();
 }
 @Inject(method="tickPassenger",at=@At("HEAD"),cancellable=true)
 private void bss$freezeRidingEntities(Entity vehicle,Entity e,CallbackInfo ci){
  if(TimeStopManager.frozen((ServerLevel)(Object)this,e))ci.cancel();
 }
}
