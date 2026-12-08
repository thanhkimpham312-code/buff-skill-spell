package dev.thanhkimpham.bss.skill;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
/** True 15-tick stun, applied to mobs and players after successful parries. */
public final class StunManager {
 private StunManager(){}
 private record Stun(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> world,long until){}
 private static final Map<UUID,Stun> STUNS=new HashMap<>();
 public static void stun(LivingEntity entity,ServerLevel world,int ticks){
  STUNS.put(entity.getUUID(),new Stun(world.dimension(),world.getGameTime()+ticks));
  entity.setDeltaMovement(Vec3.ZERO);entity.hurtMarked=true;
 }
 public static boolean stunned(LivingEntity entity){
  if(!(entity.level() instanceof ServerLevel world))return false;
  Stun stun=STUNS.get(entity.getUUID());
  if(stun==null)return false;
  if(stun.world!=world.dimension()||world.getGameTime()>=stun.until){
   STUNS.remove(entity.getUUID());return false;
  }
  entity.setDeltaMovement(Vec3.ZERO);entity.hurtMarked=true;return true;
 }
 public static void tick(MinecraftServer server){
  STUNS.entrySet().removeIf(entry->{
   ServerLevel level=server.getLevel(entry.getValue().world);
   return level==null||level.getGameTime()>=entry.getValue().until;
  });
 }
}
