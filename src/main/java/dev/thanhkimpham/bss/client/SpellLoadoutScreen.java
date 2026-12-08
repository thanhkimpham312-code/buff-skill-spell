package dev.thanhkimpham.bss.client;

import dev.thanhkimpham.bss.network.SacrifleEquipC2SPayload;
import dev.thanhkimpham.bss.network.SpellEquipC2SPayload;
import dev.thanhkimpham.bss.sacrifle.SacrifleType;
import dev.thanhkimpham.bss.spell.SpellType;
import dev.thanhkimpham.bss.spell.SpellBooks;
import dev.thanhkimpham.bss.sacrifle.SacrifleSigils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Separate achievements-style loadout board: 18 Spell nodes + 5 Sacrifle nodes. */
public final class SpellLoadoutScreen extends Screen {
    private static final String[] SPELL_ICONS={
      "GR","SF","EC","SL","ZF","FR","IR","RW","WY","DJ",
      "SS","TD","MB","PS","DI","FL","BK","UW"
    };
    private boolean sacrifles;
    private int selected;
    private Button[] nodes;
    private Button equipButton;

    public SpellLoadoutScreen(){
        super(Component.translatable("gui.buff_skill_spell.loadout_title"));
    }
    private int w(){return Math.min(width-20,600);}
    private int h(){return Math.min(height-20,312);}
    private int x(){return (width-w())/2;}
    private int y(){return (height-h())/2;}
    private int boardWidth(){return Math.max(148,(int)(w()*0.54));}
    private int cell(){return Math.max(18,Math.min(47,Math.min((boardWidth()-22)/4-3,(h()-94)/5-3)));}
    private int gap(){return Math.max(2,Math.min(9,(boardWidth()-20-cell()*4)/3));}
    private int gridX(){return x()+11;}
    private int gridY(){return y()+64;}
    private boolean learned(int i){return sacrifles?SacrifleClient.owns(i):SpellHudClient.knows(i);}
    private boolean equipped(int i){return sacrifles?SacrifleClient.equipped(i):SpellHudClient.equipped(i);}
    private int count(){return sacrifles?SacrifleType.values().length:SpellType.values().length;}

    @Override protected void init(){
        addRenderableWidget(Button.builder(Component.translatable("gui.buff_skill_spell.spells"),
                b->{sacrifles=false;selected=0;rebuild();})
                .bounds(x()+10,y()+34,Math.max(65,(boardWidth()-20)/2-3),20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.buff_skill_spell.sacrifles"),
                b->{sacrifles=true;selected=0;rebuild();})
                .bounds(x()+boardWidth()/2+8,y()+34,Math.max(65,(boardWidth()-20)/2-3),20).build());
        nodes=new Button[count()];
        int cell=cell(),gap=gap();
        for(int i=0;i<count();i++){
            final int index=i;
            nodes[i]=Button.builder(Component.empty(),b->{selected=index;refresh();})
                .bounds(gridX()+(i%4)*(cell+gap),
                        gridY()+(i/4)*(cell+4),cell,cell).build();
            addRenderableWidget(nodes[i]);
        }
        equipButton=Button.builder(Component.empty(),b->{
            if(!learned(selected))return;
            if(sacrifles){
                if(ClientPlayNetworking.canSend(SacrifleEquipC2SPayload.ID))
                    ClientPlayNetworking.send(new SacrifleEquipC2SPayload(selected));
            }else if(ClientPlayNetworking.canSend(SpellEquipC2SPayload.ID))
                ClientPlayNetworking.send(new SpellEquipC2SPayload(selected));
        }).bounds(x()+boardWidth()+15,y()+h()-43,
                Math.max(62,w()-boardWidth()-27),22).build();
        addRenderableWidget(equipButton);
        addRenderableWidget(Button.builder(Component.literal("×"),b->onClose())
                .bounds(x()+w()-25,y()+8,17,17).build());
        refresh();
    }
    private void rebuild(){clearWidgets();init();}
    /** Server updates are frequent. Never rebuild widgets on a sync packet. */
    public void refresh(){
        if(equipButton==null)return;
        boolean known=learned(selected),active=equipped(selected);
        equipButton.setMessage(Component.translatable(!known?"gui.buff_skill_spell.locked":
            active?"gui.buff_skill_spell.unequip":"gui.buff_skill_spell.equip"));
        equipButton.active=known&&(active||sacrifles||SpellHudClient.usedSlots()<3);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        refresh();
        int x=x(),y=y(),w=w(),h=h(),b=boardWidth(),c=cell(),gap=gap();
        g.fill(0,0,width,height,0xCB07111E);
        g.fill(x-3,y-3,x+w+3,y+h+3,0xFF050F1B);
        g.fill(x,y,x+w,y+h,0xFF102237);
        g.fill(x,y,x+w,y+30,0xFF263F63);
        g.fill(x+5,y+31,x+w-5,y+33,0xFF6C93F5);
        g.fill(x+7,y+59,x+b+4,y+h-12,0xFF0C192A);
        g.fill(x+b+8,y+59,x+w-8,y+h-12,0xFF182C45);
        g.drawString(font,title,x+13,y+11,0xFFF0F7FF);
        for(int i=0;i<count();i++){
            int px=gridX()+(i%4)*(c+gap),py=gridY()+(i/4)*(c+4);
            if(i==selected)g.fill(px-2,py-2,px+c+2,py+c+2,0xFF90D8FF);
            else if(equipped(i))g.fill(px-1,py-1,px+c+1,py+c+1,0xFF4EDD99);
            if(!learned(i))g.fill(px+2,py+c-5,px+c-2,py+c-2,0xFF885050);
            else if(equipped(i))g.fill(px+2,py+c-5,px+c-2,py+c-2,0xFF51EAB6);
        }
        int dx=x+b+15,dy=y+72;
        g.drawString(font,Component.translatable("gui.buff_skill_spell.mana_balance",
            Math.round(SpellHudClient.currentMana()),Math.round(SpellHudClient.maxMana())),
            dx,y+48,0xFF71CFFF);
        if(sacrifles){
            SacrifleType type=SacrifleType.values()[selected];
            g.drawString(font,Component.translatable(type.title()),dx,dy,0xFFBE9EFF);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.sac_slot"),
                dx,dy+25,0xFFD2DBED);
            SacrifleType equippedType=SacrifleClient.active();
            g.drawString(font,equippedType==null?Component.literal("—"):Component.translatable(equippedType.title()),
                dx,dy+41,0xFF79CFA8);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.book_to_unlock"),
                dx,dy+79,0xFF91A6BE);
        }else{
            SpellType type=SpellType.values()[selected];
            g.drawString(font,Component.translatable(type.nameKey()),dx,dy,0xFF8DE0FF);
            g.drawString(font,Component.translatable(type.passive()?
                "gui.buff_skill_spell.passive":"gui.buff_skill_spell.active"),
                dx,dy+17,0xFFA5BBD4);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.mana_cost",
                type.manaCost),dx,dy+34,0xFF69C7FA);
            int secs=SpellHudClient.cooldown(selected);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.cooldown",
                secs==0?"READY":secs+"s"),dx,dy+50,0xFFFFD27D);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.slot_count",
                SpellHudClient.usedSlots()),dx,dy+75,0xFFD7E5FF);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.equipped_three"),
                dx,dy+89,0xFF92B5E7);
            for(int slot=0;slot<3;slot++){
                SpellType chosen=SpellHudClient.inSlot(slot);
                int sx=dx,sy=dy+103+slot*28;
                g.fill(sx,sy,sx+Math.max(74,w-b-27),sy+25,0xFF0B182B);
                g.fill(sx+1,sy+1,sx+23,sy+24,chosen==null?0xFF472A38:0xFF1B5145);
                g.drawString(font,String.valueOf(6+slot),sx+26,sy+8,0xFF80ADFF);
                if(chosen==null)g.drawCenteredString(font,"X",sx+12,sy+8,0xFFFF7777);
                else{
                    Item book=SpellBooks.book(chosen);
                    if(book!=null)g.renderItem(new ItemStack(book),sx+4,sy+4);
                    g.drawString(font,Component.translatable(chosen.nameKey()),
                        sx+43,sy+8,0xFF87E9BE);
                }
            }
        }
        g.drawString(font,Component.translatable("gui.buff_skill_spell.book_hint"),
            x+12,y+h()-18,0xFF9DB5D0);
        super.render(g,mouseX,mouseY,delta);
        // Icons are drawn AFTER buttons, so their clickable surfaces stay visible.
        for(int i=0;i<count();i++){
            int px=gridX()+(i%4)*(c+gap),py=gridY()+(i/4)*(c+4);
            // All five Sacrifles get recognizable, individual menu icons.
            Item item=sacrifles?switch(SacrifleType.values()[i]){
                case TIME_STOP -> Items.CLOCK;
                case WORLD_SPLITTER -> Items.NETHERITE_SWORD;
                case MIRROR_WORLD -> Items.ENDER_EYE;
                case FATE_REVERSAL -> Items.TOTEM_OF_UNDYING;
                case HOLLOW_CROWN -> Items.NETHER_STAR;
            }:SpellBooks.book(SpellType.values()[i]);
            if(item!=null)g.renderItem(new ItemStack(item),px+(c-16)/2,py+(c-16)/2-2);
        }
    }
    @Override public boolean isPauseScreen(){return false;}
}
