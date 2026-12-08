package dev.thanhkimpham.bss.mixin;

import dev.thanhkimpham.bss.sacrifle.TimeStopManager;
import dev.thanhkimpham.bss.skill.StunManager;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cancel other players' direct manipulation packets while time is frozen. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class TimeStopPacketMixin {
 @Shadow public ServerPlayer player;
 private boolean bss$frozen(){return player.level() instanceof ServerLevel level
  &&(TimeStopManager.frozen(level,player)||StunManager.stunned(player));}
 @Inject(method="handleMovePlayer",at=@At("HEAD"),cancellable=true)
 private void bss$move(ServerboundMovePlayerPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handleMoveVehicle",at=@At("HEAD"),cancellable=true)
 private void bss$vehicle(ServerboundMoveVehiclePacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handleUseItemOn",at=@At("HEAD"),cancellable=true)
 private void bss$block(ServerboundUseItemOnPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handleUseItem",at=@At("HEAD"),cancellable=true)
 private void bss$item(ServerboundUseItemPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handlePlayerAction",at=@At("HEAD"),cancellable=true)
 private void bss$action(ServerboundPlayerActionPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handleInteract",at=@At("HEAD"),cancellable=true)
 private void bss$interact(ServerboundInteractPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handleContainerClick",at=@At("HEAD"),cancellable=true)
 private void bss$container(ServerboundContainerClickPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handleSetCreativeModeSlot",at=@At("HEAD"),cancellable=true)
 private void bss$creative(ServerboundSetCreativeModeSlotPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
 @Inject(method="handleSetCarriedItem",at=@At("HEAD"),cancellable=true)
 private void bss$hotbar(ServerboundSetCarriedItemPacket p,CallbackInfo ci){if(bss$frozen())ci.cancel();}
}
