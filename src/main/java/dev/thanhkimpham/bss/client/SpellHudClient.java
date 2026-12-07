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
import net.minecraft.network.chat.Component;

/** Thin mana bar above hotbar and the V-loadout menu. */
public final class SpellHudClient {
 private SpellHudClient(){}
 private static float mana=100,maxMana=100;
 private static int selected=-1;
 private static String known="",equipped="";
 private static boolean previousSpace,secondJumpArmed;

 private static final KeyMapping OPEN=KeyBindingHelper.registerKeyBinding(
  new KeyMapping("key.buff_skill_spell.spell_menu",InputConstants.Type.KEYSYM,
   InputConstants.KEY_V,BuffSkillSpellClient.CATEGORY));
 private static final KeyMapping SPELL_6=registerSlot("spell_slot_1",InputConstants.KEY_6);
 private static final KeyMapping SPELL_7=registerSlot("spell_slot_2",InputConstants.KEY_7);
 private static final KeyMapping SPELL_8=registerSlot("spell_slot_3",InputConstants.KEY_8);
 private static KeyMapping registerSlot(String name,int key){
  return KeyBindingHelper.registerKeyBinding(new KeyMapping(
   "key.buff_skill_spell."+name,InputConstants.Type.KEYSYM,key,
   BuffSkillSpellClient.CATEGORY));
 }
 private static void sendSlot(KeyMapping mapping,int slot){
  while(mapping.consumeClick())
   ClientPlayNetworking.send(new SpellActionC2SPayload(3+slot));
 }

 public static boolean knows(int index){return index>=0&&index<known.length()&&known.charAt(index)=='1';}
 // The server synchronizes ordered comma-separated spell IDs, so the key
 // order exactly matches the equipment order stored in SpellData.EQUIPPED.
 private static String[] equippedKeys(){
  return equipped.isEmpty()?new String[0]:equipped.split(",");
 }
 public static int slotOf(int index){
  SpellType spell=SpellType.fromIndex(index);
  if(spell==null)return -1;
  String[] keys=equippedKeys();
  for(int i=0;i<keys.length&&i<3;i++){
   if(spell.key().equals(keys[i]))return i;
  }
  return -1;
 }
 public static boolean equipped(int index){return slotOf(index)>=0;}
 public static int usedSlots(){return Math.min(3,equippedKeys().length);}
 public static float currentMana(){return mana;}
 public static float maxMana(){return maxMana;}

 public static void register(){
  ClientPlayNetworking.registerGlobalReceiver(SpellStateS2CPayload.ID,(payload,ctx)->
   ctx.client().execute(()->{
    mana=payload.mana();maxMana=payload.maxMana();
    selected=payload.selected();
    known=payload.unlocked();equipped=payload.equipped();
    if(ctx.client().screen instanceof SpellLoadoutScreen menu)menu.refresh();
   }));
  HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"mana_hud"),
   (graphics,tracker)->{
    Minecraft client=Minecraft.getInstance();
    if(client.player==null||client.player.isSpectator())return;
    int w=182,x=(graphics.guiWidth()-w)/2,y=graphics.guiHeight()-58;
    graphics.fill(x-1,y-1,x+w+1,y+5,0xFF161020);
    graphics.fill(x,y,x+w,y+4,0xFF33234B);
    int filled=Math.max(0,Math.min(w,Math.round(w*mana/Math.max(1,maxMana))));
    graphics.fill(x,y,x+filled,y+4,0xFF9569E5);
    graphics.drawCenteredString(client.font,
     Component.translatable("gui.buff_skill_spell.hotkey_hint"),
     graphics.guiWidth()/2,y-12,0xFFCAAFFF);
   });
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   if(client.player==null){
    previousSpace=false;secondJumpArmed=false;known="";equipped="";return;
   }
   boolean ready=ClientPlayNetworking.canSend(SpellActionC2SPayload.ID);
   boolean gameplay=ready&&client.screen==null;
   if(gameplay){
    while(OPEN.consumeClick()){
     client.setScreen(new SpellLoadoutScreen());
     ClientPlayNetworking.send(new SpellEquipC2SPayload(-1));
     ClientPlayNetworking.send(new SacrifleEquipC2SPayload(-1));
    }
    if(client.screen==null){
     sendSlot(SPELL_6,0);
     sendSlot(SPELL_7,1);
     sendSlot(SPELL_8,2);
    }
   }
   boolean space=client.options.keyJump.isDown();
   if(client.player.onGround())secondJumpArmed=false;
   else if(!space&&previousSpace)secondJumpArmed=true;
   if(gameplay&&space&&!previousSpace&&secondJumpArmed){
    ClientPlayNetworking.send(new SpellActionC2SPayload(2));
    secondJumpArmed=false;
   }
   previousSpace=space;
  });
 }
}
