package dev.thanhkimpham.bss.client;

import dev.thanhkimpham.bss.buff.BuffType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.thanhkimpham.bss.network.BuffStateS2CPayload;
import dev.thanhkimpham.bss.network.UpgradeBuffC2SPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Advancements-inspired Buff board. Always renders even before network sync.
 * Server decides XP costs and levels; buttons only request upgrades.
 */
public final class BuffScreen extends Screen {
    private static final int[] LEVELS=new int[BuffType.values().length];
    private static final Item[] ICONS={
        Items.GOLDEN_APPLE,Items.GHAST_TEAR,Items.GLISTERING_MELON_SLICE,
        Items.NETHERITE_AXE,Items.IRON_CHESTPLATE,Items.DIAMOND_SWORD,
        Items.CLOCK,Items.FEATHER,Items.SHIELD,Items.PHANTOM_MEMBRANE,
        Items.SPECTRAL_ARROW,Items.FERMENTED_SPIDER_EYE,Items.TOTEM_OF_UNDYING,
        Items.COOKED_BEEF
    };
    private static int xp;
    private static boolean synced;
    private int selected;
    private Button upgradeButton;
    private Button[] nodes;

    public BuffScreen(){super(Component.translatable("gui.buff_skill_spell.title"));}
    public static void acceptState(BuffStateS2CPayload state){
        String[] parts=state.levels().split(",");
        if(parts.length!=LEVELS.length)return;
        try{
            int[] received=new int[LEVELS.length];
            for(int i=0;i<parts.length;i++)
                received[i]=Math.clamp(Integer.parseInt(parts[i]),0,BuffType.MAX_LEVEL);
            System.arraycopy(received,0,LEVELS,0,received.length);
            xp=Math.max(0,state.xp());synced=true;
        }catch(NumberFormatException ignored){}
    }
    public static void clearState(){
        synced=false;xp=0;java.util.Arrays.fill(LEVELS,0);
    }
    private int w(){return Math.min(600,width-20);}
    private int h(){return Math.min(305,height-20);}
    private int x(){return (width-w())/2;}
    private int y(){return (height-h())/2;}
    private int boardWidth(){return Math.max(148,(int)(w()*0.55));}
    private int cell(){return Math.max(20,Math.min(48,Math.min((boardWidth()-25)/4-3,(h()-87)/4-5)));}
    private int gap(){return Math.max(2,Math.min(9,(boardWidth()-21-cell()*4)/3));}
    private int gridX(){return x()+12;}
    private int gridY(){return y()+49;}

    @Override protected void init(){
        nodes=new Button[LEVELS.length];
        int c=cell(),space=gap();
        for(int i=0;i<nodes.length;i++){
            final int index=i;
            nodes[i]=Button.builder(Component.empty(),b->{selected=index;update();})
                .bounds(gridX()+(i%4)*(c+space),gridY()+(i/4)*(c+5),c,c).build();
            addRenderableWidget(nodes[i]);
        }
        int dx=x()+boardWidth()+14;
        upgradeButton=Button.builder(Component.empty(),b->{
            if(synced&&ClientPlayNetworking.canSend(UpgradeBuffC2SPayload.ID))
                ClientPlayNetworking.send(new UpgradeBuffC2SPayload(selected));
        }).bounds(dx,y()+h()-43,Math.max(62,w()-boardWidth()-26),22).build();
        addRenderableWidget(upgradeButton);
        addRenderableWidget(Button.builder(Component.literal("×"),b->onClose())
            .bounds(x()+w()-25,y()+7,17,17).build());
        update();
    }
    public void refresh(){update();}
    private void update(){
        if(upgradeButton==null)return;
        int cost=BuffType.costForNextLevel(LEVELS[selected]);
        upgradeButton.setMessage(Component.translatable(cost<0?"gui.buff_skill_spell.max":
                 "gui.buff_skill_spell.buy",Math.max(0,cost)));
        upgradeButton.active=synced&&cost>0&&xp>=cost;
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float delta){
        update();
        int x=x(),y=y(),w=w(),h=h(),b=boardWidth(),c=cell(),gap=gap();
        g.fill(0,0,width,height,0xC9091020);
        g.fill(x-3,y-3,x+w+3,y+h+3,0xFF06101E);
        g.fill(x,y,x+w,y+h,0xFF111D32);
        g.fill(x,y,x+w,y+32,0xFF213C58);
        g.fill(x+7,y+39,x+b+4,y+h-12,0xFF0A1423);
        g.fill(x+b+8,y+39,x+w-8,y+h-12,0xFF14263B);
        g.fill(x+5,y+33,x+w-5,y+35,0xFF4382C7);
        g.drawString(font,title,x+13,y+12,0xFFEBF6FF);
        g.drawString(font,Component.translatable("gui.buff_skill_spell.xp",xp),
                x+13,y+h-17,0xFFFFD67C);
        if(!synced)g.drawString(font,Component.translatable("gui.buff_skill_spell.sync"),
                x+12,y+35,0xFFFFAE85);
        for(int i=0;i<LEVELS.length;i++){
            int left=gridX()+(i%4)*(c+gap);
            int top=gridY()+(i/4)*(c+5);
            if(selected==i)g.fill(left-2,top-2,left+c+2,top+c+2,0xFF69D8FF);
            int bar=(c-4)*LEVELS[i]/BuffType.MAX_LEVEL;
            g.fill(left+2,top+c-4,left+c-2,top+c-2,0xFF152332);
            if(bar>0)g.fill(left+2,top+c-4,left+2+bar,top+c-2,0xFF57D99E);
        }
        int dx=x+b+15,dy=y+52;
        BuffType chosen=BuffType.values()[selected];
        int lvl=LEVELS[selected],cost=BuffType.costForNextLevel(lvl);
        g.drawString(font,Component.translatable(chosen.translationKey()),dx,dy,0xFF8BD6FF);
        g.drawString(font,Component.translatable("gui.buff_skill_spell.level",lvl,BuffType.MAX_LEVEL),
                dx,dy+21,0xFFF4F9FF);
        for(int i=0;i<BuffType.MAX_LEVEL;i++)
            g.fill(dx+i*18,dy+40,dx+i*18+14,dy+48,
                   i<lvl?0xFF53C996:0xFF2C4058);
        g.drawString(font,Component.translatable("buff.info.buff_skill_spell."+chosen.id()),
                dx,dy+67,0xFFAFC2D9);
        g.drawString(font,Component.translatable("gui.buff_skill_spell.cost",
                cost<0?"MAX":cost+" XP"),dx,dy+90,0xFFFFD67C);
        g.drawString(font,Component.translatable("gui.buff_skill_spell.board_help"),
                dx,Math.min(y+h()-64,dy+126),0xFF7C9BB8);
        super.render(g,mouseX,mouseY,delta);
        for(int i=0;i<nodes.length;i++){
            int left=gridX()+(i%4)*(c+gap),top=gridY()+(i/4)*(c+5);
            g.renderItem(new ItemStack(ICONS[i]),left+(c-16)/2,top+(c-16)/2-2);
        }
    }
    @Override public boolean isPauseScreen(){return false;}
}
