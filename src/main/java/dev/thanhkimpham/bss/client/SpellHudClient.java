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
 private static final KeyMapping NEXT=KeyBindingHelper.registerKeyBinding(
  new KeyMapping("key.buff_skill_spell.next_spell",InputConstants.Type.KEYSYM,
   InputConstants.KEY_M,BuffSkillSpellClient.CATEGORY));
 private static final KeyMapping CAST=KeyBindingHelper.registerKeyBinding(
  new KeyMapping("key.buff_skill_spell.cast_spell",InputConstants.Type.KEYSYM,
   InputConstants.KEY_C,BuffSkillSpellClient.CATEGORY));

 public static boolean knows(int index){return index>=0&&index<known.length()&&known.charAt(index)=='1';}
 public static boolean equipped(int index){return index>=0&&index<equipped.length()&&equipped.charAt(index)=='1';}
 public static int usedSlots(){int n=0;for(char c:equipped.toCharArray())if(c=='1')n++;return n;}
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
    SpellType spell=SpellType.fromIndex(selected);
    if(spell!=null){
     graphics.drawCenteredString(client.font,Component.translatable(spell.nameKey()),
      graphics.guiWidth()/2,y-12,0xFFCAAFFF);
    }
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
     while(NEXT.consumeClick())ClientPlayNetworking.send(new SpellActionC2SPayload(0));
     while(CAST.consumeClick())ClientPlayNetworking.send(new SpellActionC2SPayload(1));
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
