package dev.thanhkimpham.bss.client;

import dev.thanhkimpham.bss.network.SacrifleEquipC2SPayload;
import dev.thanhkimpham.bss.network.SpellEquipC2SPayload;
import dev.thanhkimpham.bss.sacrifle.SacrifleType;
import dev.thanhkimpham.bss.sacrifle.SacrifleSigils;
import dev.thanhkimpham.bss.spell.SpellType;
import dev.thanhkimpham.bss.spell.SpellBooks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.Locale;

/**
 * A scalable achievements-like board. All interactive controls are positioned
 * inside the viewport even at 2x/3x GUI scale. Equip is BELOW the three slots.
 */
public final class SpellLoadoutScreen extends Screen {
    private boolean sacrifles;
    private int selected;
    private Button[] nodes;
    private Button equipButton;
    public SpellLoadoutScreen(){
        super(Component.translatable("gui.buff_skill_spell.loadout_title"));
    }
    private int w(){return Math.min(width-12,620);}
    private int h(){return Math.min(height-12,316);}
    private int x(){return (width-w())/2;}
    private int y(){return (height-h())/2;}
    private int boardWidth(){return (int)(w()*0.54);}
    private int cell(){
        return Math.max(17,Math.min(44,
            Math.min((boardWidth()-26)/4-3,(h()-83)/5-4)));
    }
    private int gap(){return Math.max(3,Math.min(10,(boardWidth()-24-4*cell())/3));}
    private int gridX(){return x()+11;}
    private int gridY(){return y()+58;}
    private int dx(){return x()+boardWidth()+13;}
    private int rightW(){return Math.max(60,w()-boardWidth()-25);}
    private boolean learned(int i){
        return sacrifles?SacrifleClient.owns(i):SpellHudClient.knows(i);
    }
    private boolean equipped(int i){
        return sacrifles?SacrifleClient.equipped(i):SpellHudClient.equipped(i);
    }
    private int count(){return sacrifles?SacrifleType.values().length:SpellType.values().length;}
    private String crop(String s,int pixels){
        return font.plainSubstrByWidth(s,Math.max(12,pixels));
    }
    private String number(float value){
        if(value>=1_000_000)return String.format(Locale.ROOT,"%.1fM",value/1_000_000);
        if(value>=10_000)return String.format(Locale.ROOT,"%.1fK",value/1_000);
        return String.valueOf(Math.round(value));
    }
    @Override protected void init(){
        int x=x(),y=y(),b=boardWidth(),w=w(),h=h();
        int tabW=Math.max(45,(b-24)/2);
        addRenderableWidget(Button.builder(Component.translatable("gui.buff_skill_spell.spells"),
                button->{sacrifles=false;selected=0;rebuild();})
                .bounds(x+8,y+31,tabW,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.buff_skill_spell.sacrifles"),
                button->{sacrifles=true;selected=0;rebuild();})
                .bounds(x+13+tabW,y+31,tabW,20).build());
        nodes=new Button[count()];
        int c=cell(),space=gap();
        for(int i=0;i<count();i++){
            final int at=i;
            nodes[i]=Button.builder(Component.empty(),button->{selected=at;refresh();})
                .bounds(gridX()+(i%4)*(c+space),gridY()+(i/4)*(c+4),c,c)
                .build();
            addRenderableWidget(nodes[i]);
        }
        equipButton=Button.builder(Component.empty(),button->{
            if(!learned(selected))return;
            if(sacrifles){
                if(ClientPlayNetworking.canSend(SacrifleEquipC2SPayload.ID))
                    ClientPlayNetworking.send(new SacrifleEquipC2SPayload(selected));
            }else if(ClientPlayNetworking.canSend(SpellEquipC2SPayload.ID))
                ClientPlayNetworking.send(new SpellEquipC2SPayload(selected));
        }).bounds(dx(),y+h-26,rightW(),19).build();
        addRenderableWidget(equipButton);
        addRenderableWidget(Button.builder(Component.literal("×"),button->onClose())
            .bounds(x+w-24,y+7,17,17).build());
        refresh();
    }
    private void rebuild(){clearWidgets();init();}
    public void refresh(){
        if(equipButton==null)return;
        boolean known=learned(selected),active=equipped(selected);
        equipButton.setMessage(Component.translatable(
            !known?"gui.buff_skill_spell.locked":
            active?"gui.buff_skill_spell.unequip":"gui.buff_skill_spell.equip"));
        equipButton.active=known&&(active||sacrifles||SpellHudClient.usedSlots()<3);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        refresh();
        int x=x(),y=y(),w=w(),h=h(),b=boardWidth(),c=cell(),gap=gap(),dx=dx();
        g.fill(0,0,width,height,0xC907121F);
        g.fill(x-2,y-2,x+w+2,y+h+2,0xFF071321);
        g.fill(x,y,x+w,y+h,0xFF13263C);
        g.fill(x,y,x+w,y+28,0xFF28466D);
        g.fill(x+6,y+54,x+b+2,y+h-8,0xFF0B1B2E);
        g.fill(x+b+7,y+54,x+w-7,y+h-8,0xFF172B42);
        g.fill(x+4,y+28,x+w-4,y+30,0xFF6F9DF9);
        g.drawString(font,title,x+11,y+10,0xFFECF7FF);
        for(int i=0;i<count();i++){
            int px=gridX()+(i%4)*(c+gap),py=gridY()+(i/4)*(c+4);
            if(i==selected)g.fill(px-2,py-2,px+c+2,py+c+2,0xFF97D9FF);
            else if(equipped(i))g.fill(px-1,py-1,px+c+1,py+c+1,0xFF52DBA7);
            g.fill(px+2,py+c-5,px+c-2,py+c-2,
                !learned(i)?0xFF874752:equipped(i)?0xFF4DDCA8:0xFF395E86);
        }

        int textWidth=rightW()-5;
        int nameY=y+62;
        g.drawString(font,crop("MANA "+number(SpellHudClient.currentMana())
             +" / "+number(SpellHudClient.maxMana()),textWidth),
             dx,y+43,0xFF6FC9FF);
        if(sacrifles){
            SacrifleType t=SacrifleType.values()[selected];
            g.drawString(font,crop(Component.translatable(t.title()).getString(),textWidth),
                dx,nameY,0xFFD9B9FF);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.sac_slot"),
                dx,nameY+23,0xFFCADAF2);
            SacrifleType active=SacrifleClient.active();
            String name=active==null?"X":Component.translatable(active.title()).getString();
            g.drawString(font,crop(name,textWidth),dx,nameY+39,0xFF79D6B0);
            if(h>=235)g.drawString(font,Component.translatable(
                "gui.buff_skill_spell.book_to_unlock"),dx,nameY+70,0xFF8FA8C0);
        }else{
            SpellType t=SpellType.values()[selected];
            g.drawString(font,crop(Component.translatable(t.nameKey()).getString(),textWidth),
                dx,nameY,0xFF9AE5FF);
            if(h>=236)g.drawString(font,Component.translatable(t.passive()?
                "gui.buff_skill_spell.passive":"gui.buff_skill_spell.active"),
                dx,nameY+15,0xFFADC3DA);
            int smallShift=h<236?-12:0;
            g.drawString(font,Component.translatable("gui.buff_skill_spell.mana_cost",
                t==SpellType.THE_WAY?"1 / block":String.valueOf(t.manaCost)),
                dx,nameY+33+smallShift,0xFF7ACAFF);
            int seconds=SpellHudClient.cooldown(selected);
            g.drawString(font,Component.translatable("gui.buff_skill_spell.cooldown",
                    seconds==0?"READY":seconds+"s"),dx,nameY+47+smallShift,0xFFFFD58B);

            int header=y+h-109;
            g.drawString(font,Component.translatable("gui.buff_skill_spell.equipped_three"),
                dx,header,0xFF99BDEB);
            int first=y+h-95;
            for(int slot=0;slot<3;slot++){
                SpellType spell=SpellHudClient.inSlot(slot);
                int sy=first+slot*22;
                g.fill(dx,sy,dx+rightW(),sy+19,0xFF0D1A2B);
                g.fill(dx+1,sy+1,dx+21,sy+18,spell==null?0xFF452C39:0xFF204F46);
                g.drawString(font,String.valueOf(6+slot),dx+23,sy+6,0xFF95B7FF);
                if(spell==null)g.drawCenteredString(font,"X",dx+11,sy+6,0xFFFF8A8A);
                else{
                    Item item=SpellBooks.book(spell);
                    if(item!=null)g.renderItem(new ItemStack(item),dx+3,sy+2);
                    g.drawString(font,crop(Component.translatable(spell.nameKey()).getString(),
                        rightW()-40),dx+39,sy+6,0xFF94E6C3);
                }
            }
        }
        g.drawString(font,crop(Component.translatable("gui.buff_skill_spell.book_hint")
            .getString(),Math.max(30,b-15)),x+10,y+h-18,0xFF9FB4D1);
        super.render(g,mouseX,mouseY,delta);
        for(int i=0;i<count();i++){
            int px=gridX()+(i%4)*(c+gap),py=gridY()+(i/4)*(c+4);
            Item item=sacrifles?SacrifleSigils.book(SacrifleType.values()[i]):
                  SpellBooks.book(SpellType.values()[i]);
            if(item!=null)g.renderItem(new ItemStack(item),px+(c-16)/2,py+(c-16)/2-2);
        }
    }
    @Override public boolean isPauseScreen(){return false;}
}
