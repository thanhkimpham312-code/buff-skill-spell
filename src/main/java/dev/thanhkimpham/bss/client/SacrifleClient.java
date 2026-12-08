package dev.thanhkimpham.bss.client;
import com.mojang.blaze3d.platform.InputConstants;
import dev.thanhkimpham.bss.network.*;
import dev.thanhkimpham.bss.sacrifle.SacrifleType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

public final class SacrifleClient {
 private SacrifleClient(){}
 private static String owned="";
 private static int equipped=-1;
 public static boolean owns(int i){return i>=0&&i<owned.length()&&owned.charAt(i)=='1';}
 public static boolean equipped(int i){return equipped==i;}
 public static SacrifleType active(){return SacrifleType.fromIndex(equipped);}
 public static void register(){
  ClientPlayNetworking.registerGlobalReceiver(SacrifleStateS2CPayload.ID,(payload,ctx)->
   ctx.client().execute(()->{
    owned=payload.owned();equipped=payload.equipped();
    if(ctx.client().screen instanceof SpellLoadoutScreen menu)menu.refresh();
   }));
  KeyMapping key=BuffSkillSpellClient.trackAbilityKey(
   KeyBindingHelper.registerKeyBinding(new KeyMapping(
   "key.buff_skill_spell.time_stop",InputConstants.Type.KEYSYM,InputConstants.KEY_9,
   BuffSkillSpellClient.CATEGORY)));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   if(client.player==null){owned="";equipped=-1;return;}
   if(client.screen!=null||!ClientPlayNetworking.canSend(TimeStopC2SPayload.ID))return;
   while(key.consumeClick())if(active()!=null)
     ClientPlayNetworking.send(new TimeStopC2SPayload());
  });
 }
}
