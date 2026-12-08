package dev.thanhkimpham.bss.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import dev.thanhkimpham.bss.network.BuffStateS2CPayload;
import dev.thanhkimpham.bss.network.UpgradeBuffC2SPayload;
import dev.thanhkimpham.bss.network.SkillActionC2SPayload;
import dev.thanhkimpham.bss.skill.SkillAction;

public final class BuffSkillSpellClient implements ClientModInitializer {
 public static final KeyMapping.Category CATEGORY=KeyMapping.Category.register(
     Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"general"));
 // Movement first, defense second, Spell slots 6-8 and Sacrifile 9.
 private static final java.util.List<KeyMapping> ABILITY_KEYS=new java.util.ArrayList<>();
 private static final KeyMapping DASH=key("dash",InputConstants.KEY_1);
 private static final KeyMapping BACKSTEP=key("backstep",InputConstants.KEY_2);
 private static final KeyMapping ROLL=key("roll",InputConstants.KEY_3);
 private static final KeyMapping PARRY=key("parry",InputConstants.KEY_4);
 private static final KeyMapping BLOCK=key("block",InputConstants.KEY_5);
 private static final KeyMapping OPEN_BUFF=key("open_buff",InputConstants.KEY_B);
 private boolean sentBlockHold;
 private int blockHeartbeat;
 private static KeyMapping key(String id,int binding){
  KeyMapping mapping=KeyBindingHelper.registerKeyBinding(new KeyMapping(
      "key.buff_skill_spell."+id,InputConstants.Type.KEYSYM,binding,CATEGORY));
  ABILITY_KEYS.add(mapping);
  return mapping;
 }
 public static KeyMapping trackAbilityKey(KeyMapping mapping){
  ABILITY_KEYS.add(mapping);return mapping;
 }
 private static void press(KeyMapping key,SkillAction action){
  while(key.consumeClick())
   ClientPlayNetworking.send(new SkillActionC2SPayload(action.ordinal(),true));
 }
 @Override public void onInitializeClient(){
  // The user explicitly binds abilities to 1-9. Consume vanilla hotbar
  // click events for conflicts BEFORE Minecraft processes hotbar selection.
  // KeyMapping.same respects the user's saved Controls remapping.
  ClientTickEvents.START_CLIENT_TICK.register(client->{
   if(client.player==null||client.screen!=null)return;
   for(KeyMapping vanilla:client.options.keyHotbarSlots){
    boolean abilityDown=false;
    for(KeyMapping ability:ABILITY_KEYS)
     if(ability.same(vanilla)&&ability.isDown()){abilityDown=true;break;}
    if(abilityDown)while(vanilla.consumeClick()){}
   }
  });
  SkillMotionClient.register();
  SpellHudClient.register();
  SacrifleClient.register();
  BuffScreen.clearState();
  ClientPlayNetworking.registerGlobalReceiver(BuffStateS2CPayload.ID,(payload,ctx)->
    ctx.client().execute(()->{
      BuffScreen.acceptState(payload);
      if(ctx.client().screen instanceof BuffScreen screen)screen.refresh();
    }));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   if(client.player==null){sentBlockHold=false;blockHeartbeat=0;return;}
   boolean linked=ClientPlayNetworking.canSend(SkillActionC2SPayload.ID);
   boolean ready=linked&&client.screen==null;
   if(ready){
     press(DASH,SkillAction.DASH);
     press(BACKSTEP,SkillAction.BACKSTEP);
     press(ROLL,SkillAction.ROLL);
     press(PARRY,SkillAction.PARRY);
   }
   boolean isBlocking=ready&&BLOCK.isDown();
   blockHeartbeat=isBlocking?blockHeartbeat+1:0;
   if(linked&&(isBlocking!=sentBlockHold||(isBlocking&&blockHeartbeat>=5))){
     ClientPlayNetworking.send(new SkillActionC2SPayload(SkillAction.BLOCK.ordinal(),isBlocking));
     blockHeartbeat=0;
   }
   sentBlockHold=isBlocking;
   if(client.screen==null){
     while(OPEN_BUFF.consumeClick()){
       client.setScreen(new BuffScreen());
       if(ClientPlayNetworking.canSend(UpgradeBuffC2SPayload.ID))
         ClientPlayNetworking.send(new UpgradeBuffC2SPayload(-1));
     }
   }
  });
 }
}
