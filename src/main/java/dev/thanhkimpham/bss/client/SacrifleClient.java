package dev.thanhkimpham.bss.client;
import com.mojang.blaze3d.platform.InputConstants;
import dev.thanhkimpham.bss.network.TimeStopC2SPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
public final class SacrifleClient {
 private SacrifleClient(){}
 public static void register(){
  KeyMapping key=KeyBindingHelper.registerKeyBinding(new KeyMapping(
   "key.buff_skill_spell.time_stop",InputConstants.Type.KEYSYM,InputConstants.KEY_K,
   BuffSkillSpellClient.CATEGORY));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   if(client.player==null||client.screen!=null
     ||!ClientPlayNetworking.canSend(TimeStopC2SPayload.ID))return;
   while(key.consumeClick())ClientPlayNetworking.send(new TimeStopC2SPayload());
  });
 }
}
