package dev.thanhkimpham.bss.client;
import dev.thanhkimpham.bss.network.SkillMotionS2CPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/** Animation timeline in real clock time (not server tick age) for any player. */
public final class SkillMotionClient {
 private SkillMotionClient(){}
 private static final Map<Integer,Long> ROLLS=new ConcurrentHashMap<>();
 private static final Map<Integer,Boolean> BLOCKS=new ConcurrentHashMap<>();
 private static final long ROLL_NS=500_000_000L;
 private static boolean localWasRolling;
 public static void register(){
  ClientPlayNetworking.registerGlobalReceiver(SkillMotionS2CPayload.ID,(packet,context)->
    context.client().execute(()->{
      if(packet.action()==3&&packet.active()){
        ROLLS.put(packet.entityId(),System.nanoTime());
        if(context.client().player!=null && context.client().player.getId()==packet.entityId())
          context.client().player.refreshDimensions();
      }
      if(packet.action()==4){
        if(packet.active())BLOCKS.put(packet.entityId(),true);
        else BLOCKS.remove(packet.entityId());
      }
    }));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
    if(client.player==null){localWasRolling=false;return;}
    boolean active=rolling(client.player.getId());
    if(active||localWasRolling)client.player.refreshDimensions();
    localWasRolling=active;
  });
 }
 public static float rollProgress(int id){
  Long t=ROLLS.get(id);
  if(t==null)return -1f;
  float progress=(System.nanoTime()-t)/(float)ROLL_NS;
  if(progress>=1){ROLLS.remove(id);return -1f;}
  return Math.max(0,progress);
 }
 public static boolean rolling(int id){return rollProgress(id)>=0f;}
 public static boolean guarding(int id){return BLOCKS.containsKey(id);}
 public static void clear(){ROLLS.clear();BLOCKS.clear();localWasRolling=false;}
}
