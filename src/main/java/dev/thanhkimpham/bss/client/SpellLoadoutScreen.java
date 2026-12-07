package dev.thanhkimpham.bss.client;

import dev.thanhkimpham.bss.network.SacrifleEquipC2SPayload;
import dev.thanhkimpham.bss.network.SpellEquipC2SPayload;
import dev.thanhkimpham.bss.sacrifle.SacrifleType;
import dev.thanhkimpham.bss.spell.SpellType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Client displays the server-synced loadout. All equip/unequip checks are
 * authoritative on the server; the client never grants an unlock.
 */
public final class SpellLoadoutScreen extends Screen {
 private static final int PAGE=6;
 private boolean sacrifles;
 private int page;

 public SpellLoadoutScreen(){super(Component.translatable("gui.buff_skill_spell.spells"));}
 public void refresh(){clearWidgets();init();}

 @Override protected void init(){
  int left=width/2-155,top=height/2-112;
  addRenderableWidget(Button.builder(Component.translatable("gui.buff_skill_spell.spells"),
   b->{sacrifles=false;page=0;refresh();}).bounds(left,top+19,151,20).build());
  addRenderableWidget(Button.builder(Component.translatable("gui.buff_skill_spell.sacrifles"),
   b->{sacrifles=true;page=0;refresh();}).bounds(left+159,top+19,151,20).build());

  int count=sacrifles?SacrifleType.values().length:SpellType.values().length;
  int start=page*PAGE;
  for(int row=0;row<PAGE&&start+row<count;row++){
   final int index=start+row;
   boolean learned=sacrifles?SacrifleClient.owns(index):SpellHudClient.knows(index);
   boolean selected=sacrifles?SacrifleClient.equipped(index):SpellHudClient.equipped(index);
   Component caption=!learned?Component.translatable("gui.buff_skill_spell.locked")
      :Component.translatable(selected?"gui.buff_skill_spell.unequip":"gui.buff_skill_spell.equip");
   Button button=Button.builder(caption,b->{
    if(sacrifles)ClientPlayNetworking.send(new SacrifleEquipC2SPayload(index));
    else ClientPlayNetworking.send(new SpellEquipC2SPayload(index));
   }).bounds(left+205,top+46+row*25,105,20).build();
   button.active=learned;
   addRenderableWidget(button);
  }
  int pages=(count+PAGE-1)/PAGE;
  Button previous=Button.builder(Component.literal("<"),
   b->{page--;refresh();}).bounds(left+85,top+202,36,20).build();
  previous.active=page>0;
  addRenderableWidget(previous);
  Button next=Button.builder(Component.literal(">"),
   b->{page++;refresh();}).bounds(left+193,top+202,36,20).build();
  next.active=page<pages-1;
  addRenderableWidget(next);
 }

 @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float delta){
  super.render(graphics,mouseX,mouseY,delta);
  int left=width/2-155,top=height/2-112;
  graphics.drawCenteredString(font,title,width/2,top+5,0xFFFFFF);
  graphics.drawString(font,Component.translatable("gui.buff_skill_spell.slot_count",
    SpellHudClient.usedSlots()),left+7,top+43,0xCC99FF);
  for(int row=0;row<PAGE;row++){
   int index=page*PAGE+row;
   if(sacrifles){
    if(index>=SacrifleType.values().length)break;
    graphics.drawString(font,Component.translatable(
      SacrifleType.values()[index].title()),left+7,top+52+row*25,0xFFFFFF);
   }else{
    if(index>=SpellType.values().length)break;
    SpellType spell=SpellType.values()[index];
    graphics.drawString(font,Component.translatable(spell.nameKey()),
     left+7,top+52+row*25,0xFFFFFF);
    int slot=SpellHudClient.slotOf(index);
    if(slot>=0)graphics.drawString(font,"["+(6+slot)+"]",
      left+170,top+52+row*25,0x88FFAA);
   }
  }
  int count=sacrifles?SacrifleType.values().length:SpellType.values().length;
  graphics.drawCenteredString(font,(page+1)+"/"+((count+PAGE-1)/PAGE),
    width/2,top+208,0xCCCCCC);
 }
 @Override public boolean isPauseScreen(){return false;}
}
