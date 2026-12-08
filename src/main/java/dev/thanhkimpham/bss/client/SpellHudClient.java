package dev.thanhkimpham.bss.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import dev.thanhkimpham.bss.network.*;
import dev.thanhkimpham.bss.spell.SpellType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Blue, narrow mana bar with no HUD caption; number shown in Spell menu only. */
public final class SpellHudClient {
 private SpellHudClient(){}
 private static float mana=100,maxMana=100;
 private static String known="",equipped="";
 private static String[] cooldowns=new String[0];
 private static boolean previousSpace,secondJumpArmed;
 private static final KeyMapping OPEN=register("spell_menu",InputConstants.KEY_V);
 private static final KeyMapping SLOT1=register("spell_slot_1",InputConstants.KEY_6);
 private static final KeyMapping SLOT2=register("spell_slot_2",InputConstants.KEY_7);
 private static final KeyMapping SLOT3=register("spell_slot_3",InputConstants.KEY_8);
 private static KeyMapping register(String id,int key){
  return BuffSkillSpellClient.trackAbilityKey(KeyBindingHelper.registerKeyBinding(
     new KeyMapping("key.buff_skill_spell."+id,
     InputConstants.Type.KEYSYM,key,BuffSkillSpellClient.CATEGORY)));
 }
 private static String[] equippedKeys(){return equipped.isEmpty()?new String[0]:equipped.split(",");}
 public static boolean knows(int idx){return idx>=0&&idx<known.length()&&known.charAt(idx)=='1';}
 public static SpellType inSlot(int slot){
  String[] keys=equippedKeys();
  if(slot<0||slot>=keys.length||slot>=3)return null;
  for(SpellType type:SpellType.values())if(type.key().equals(keys[slot]))return type;
  return null;
 }
 public static int slotOf(int index){
  SpellType spell=SpellType.fromIndex(index);
  if(spell==null)return -1;
  for(int i=0;i<3;i++)if(spell==inSlot(i))return i;
  return -1;
 }
 public static boolean equipped(int idx){return slotOf(idx)>=0;}
 public static int usedSlots(){return Math.min(3,equippedKeys().length);}
 public static float currentMana(){return mana;}
 public static float maxMana(){return maxMana;}
 public static int cooldown(int idx){
  if(idx<0||idx>=cooldowns.length)return 0;
  try{return Math.max(0,Math.min(60,Integer.parseInt(cooldowns[idx])));}
  catch(NumberFormatException ex){return 0;}
 }
 private static void sendSlot(KeyMapping binding,int slot){
  while(binding.consumeClick()){
   SpellType spell=inSlot(slot);
   // An empty or passive slot cannot cast, and never starts a cooldown.
   if(spell==null||spell.passive())continue;
   ClientPlayNetworking.send(new SpellActionC2SPayload(3+slot));
  }
 }
 public static void register(){
  ClientPlayNetworking.registerGlobalReceiver(SpellStateS2CPayload.ID,(payload,ctx)->
    ctx.client().execute(()->{
      mana=payload.mana();maxMana=payload.maxMana();
      known=payload.unlocked();equipped=payload.equipped();
      cooldowns=payload.cooldowns().isEmpty()?new String[0]:payload.cooldowns().split(",");
      if(ctx.client().screen instanceof SpellLoadoutScreen menu)menu.refresh();
    }));
  HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"mana_hud"),
    (g,tracker)->{
      Minecraft mc=Minecraft.getInstance();
      if(mc.player==null||mc.player.isSpectator()||mc.screen!=null)return;
      int w=182,x=(g.guiWidth()-w)/2,y=g.guiHeight()-57;
      g.fill(x-1,y-1,x+w+1,y+5,0xFF031222);
      g.fill(x,y,x+w,y+4,0xFF153A61);
      int filled=Math.max(0,Math.min(w,Math.round(w*mana/Math.max(1,maxMana))));
      g.fill(x,y,x+filled,y+4,0xFF2BAEFF);
      if(filled>1)g.fill(x,y,x+filled,y+1,0xFF8BE1FF);
      // Lightweight readable amount above the slim blue bar.
      g.drawCenteredString(mc.font,"MANA "+Math.round(mana)+" / "+Math.round(maxMana),
          g.guiWidth()/2,y-11,0xFF8BDFFF);
    });
  ClientTickEvents.END_CLIENT_TICK.register(client->{
    if(client.player==null){
      previousSpace=false;secondJumpArmed=false;known="";equipped="";
      cooldowns=new String[0];return;
    }
    boolean linked=ClientPlayNetworking.canSend(SpellActionC2SPayload.ID);
    if(client.screen==null){
      while(OPEN.consumeClick()){
        client.setScreen(new SpellLoadoutScreen());
        if(linked){
          ClientPlayNetworking.send(new SpellEquipC2SPayload(-1));
          ClientPlayNetworking.send(new SacrifleEquipC2SPayload(-1));
        }
      }
      if(client.screen==null&&linked){
        sendSlot(SLOT1,0);sendSlot(SLOT2,1);sendSlot(SLOT3,2);
      }
    }
    boolean space=client.options.keyJump.isDown();
    if(client.player.onGround())secondJumpArmed=false;
    else if(!space&&previousSpace)secondJumpArmed=true;
    if(linked&&client.screen==null&&space&&!previousSpace&&secondJumpArmed){
      if(equipped(SpellType.DOUBLE_JUMP.ordinal()))
        ClientPlayNetworking.send(new SpellActionC2SPayload(2));
      secondJumpArmed=false;
    }
    previousSpace=space;
  });
 }
}
