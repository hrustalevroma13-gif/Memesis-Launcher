package ru.memesis.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MemesisMenuScreen extends Screen {
    private static final int SHADOW=0x90000000, BG=0xF00B0D16, SIDE=0xF00E111C;
    private static final int CARD=0xB91A1D2B, CARD2=0xD0222638, PURPLE=0xFFAA83FF;
    private static final int GREEN=0xFF79F5A5, WHITE=0xFFF4F2FA, MUTED=0xFF9999B0, LINE=0x554D4A67;
    private int tab=0;
    private float openProgress=0f;

    public MemesisMenuScreen(){super(Text.literal("Memesis Visual"));}
    private int pw(){return Math.min(820,this.width-28);}
    private int ph(){return Math.min(490,this.height-28);}
    private int left(){return (this.width-pw())/2;}
    private int top(){return (this.height-ph())/2;}
    private int side(){return 174;}
    private boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    private void round(DrawContext c,int x,int y,int w,int h,int r,int color){
        if(w<=0||h<=0)return; int radius=Math.max(0,Math.min(r,Math.min(w,h)/2));
        for(int row=0;row<h;row++){int dy=Math.min(row,h-1-row),inset=0;if(dy<radius){double d=radius-dy;inset=(int)Math.ceil(radius-Math.sqrt(radius*radius-d*d));}c.fill(x+inset,y+row,x+w-inset,y+row+1,color);}
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        openProgress=Math.min(1f,openProgress+delta*5f);
        c.fill(0,0,width,height,(int)(150*openProgress)<<24);
        int x=left(),y=top()+(int)((1-openProgress)*10),w=pw(),h=ph(),sw=side();
        round(c,x-8,y-8,w+16,h+16,24,SHADOW); round(c,x,y,w,h,22,BG);
        round(c,x+1,y+1,sw+1,h-2,21,SIDE);
        round(c,x+17,y+17,38,38,13,0xFF302448);
        c.drawCenteredTextWithShadow(textRenderer,Text.literal("M"),x+36,y+29,PURPLE);
        c.drawText(textRenderer,Text.literal("MEMESIS"),x+66,y+18,WHITE,false);
        c.drawText(textRenderer,Text.literal("VISUAL CLIENT"),x+66,y+33,MUTED,false);
        round(c,x+17,y+66,sw-34,1,1,LINE);
        String[] names={"Visuals","PvP","Utilities","Configs"};
        String[] icons={"◈","⚔","▤","⚙"};
        for(int i=0;i<names.length;i++){
            int ty=y+84+i*48; boolean active=tab==i,hover=inside(mx,my,x+11,ty-7,sw-22,39);
            if(active||hover){round(c,x+11,ty-7,sw-22,39,12,active?0xCC302449:CARD2);if(active)round(c,x+11,ty+2,3,22,2,PURPLE);}
            round(c,x+23,ty,25,25,9,active?0xFF3B2D57:CARD);
            c.drawCenteredTextWithShadow(textRenderer,Text.literal(icons[i]),x+35,ty+8,active?PURPLE:MUTED);
            c.drawText(textRenderer,Text.literal(names[i]),x+59,ty+8,active?WHITE:MUTED,false);
        }
        round(c,x+17,y+h-57,sw-34,1,1,LINE);
        round(c,x+20,y+h-39,7,7,4,GREEN);
        c.drawText(textRenderer,Text.literal("1.21.1  •  FABRIC"),x+34,y+h-41,MUTED,false);
        int cx=x+sw+26,right=x+w-25,cw=right-cx;
        c.drawText(textRenderer,Text.literal(tab==0?"Visuals":tab==1?"PvP":"Utilities & settings"),cx,y+22,WHITE,false);
        c.drawText(textRenderer,Text.literal("MEMESIS  /  PERSONALIZE YOUR GAME"),cx,y+40,MUTED,false);
        round(c,cx,y+61,cw,1,1,LINE);
        if(tab==0)drawVisuals(c,cx,y+78,cw);
        else if(tab==1)drawPvp(c,cx,y+78,cw);
        else if(tab==2)drawUtilities(c,cx,y+78,cw);
        else drawConfigs(c,cx,y+78,cw);
        int bx=right-92,by=y+h-39; boolean hov=inside(mx,my,bx,by,92,25);
        round(c,bx,by,92,25,9,hov?0xFF45345F:CARD);
        c.drawCenteredTextWithShadow(textRenderer,Text.literal("CLOSE"),bx+46,by+8,WHITE);
        super.render(c,mx,my,delta);
    }
    private void section(DrawContext c,int x,int y,String s){c.drawText(textRenderer,Text.literal(s.toUpperCase()),x,y,MUTED,false);}
    private void toggle(DrawContext c,int x,int y,int w,String title,String sub,boolean on){
        round(c,x,y,w,48,12,CARD);c.drawText(textRenderer,Text.literal(title),x+14,y+7,WHITE,false);
        c.drawText(textRenderer,Text.literal(sub),x+14,y+25,MUTED,false);
        int sx=x+w-48,sy=y+14;round(c,sx,sy,35,19,10,on?0xFF553C78:0xFF3B3D4B);
        round(c,on?sx+19:sx+3,sy+3,13,13,7,on?PURPLE:0xFFD0CFDA);
    }
    private void chip(DrawContext c,int x,int y,int w,String title,String value){
        round(c,x,y,w,38,10,CARD);c.drawText(textRenderer,Text.literal(title),x+12,y+6,WHITE,false);
        c.drawText(textRenderer,Text.literal(value),x+w-90,y+6,PURPLE,false);
    }
    private void drawVisuals(DrawContext c,int x,int y,int w){
        section(c,x,y,"Character effects");
        toggle(c,x,y+22,w,"Halo model","Single solid ring above your character",MemesisClient.haloEnabled);
        toggle(c,x,y+78,w,"Movement trail","Geometric trail while walking and running",MemesisClient.trailEnabled);
        toggle(c,x,y+134,w,"Jump effect","Visual ring when leaving the ground",MemesisClient.jumpParticlesEnabled);
        toggle(c,x,y+190,w,"Hit effect","Small visual burst when you hit an entity",MemesisClient.hitParticlesEnabled);
        section(c,x,y+255,"Interface");
        toggle(c,x,y+277,w,"Compact HUD","FPS, coordinates and live information",MemesisClient.fpsEnabled||MemesisClient.coordinatesEnabled);
    }
    private void drawPvp(DrawContext c,int x,int y,int w){
        section(c,x,y,"Combat visuals");
        toggle(c,x,y+22,w,"Hit effect","Client-side visual feedback on your hits",MemesisClient.hitParticlesEnabled);
        toggle(c,x,y+78,w,"Health display","Show your current health in the HUD",MemesisClient.healthEnabled);
        toggle(c,x,y+134,w,"Armor display","Show your current armor points",MemesisClient.armorEnabled);
        round(c,x,y+205,w,64,12,CARD);c.drawText(textRenderer,Text.literal("COSMETIC ONLY"),x+14,y+218,PURPLE,false);
        c.drawText(textRenderer,Text.literal("No combat automation or anti-cheat bypass."),x+14,y+239,MUTED,false);
    }
    private void drawUtilities(DrawContext c,int x,int y,int w){
        section(c,x,y,"Live information");
        toggle(c,x,y+22,w,"FPS counter","Current frames per second",MemesisClient.fpsEnabled);
        toggle(c,x,y+78,w,"Coordinates","Player X / Y / Z",MemesisClient.coordinatesEnabled);
        toggle(c,x,y+134,w,"Movement speed","Current movement speed",MemesisClient.speedEnabled);
        toggle(c,x,y+190,w,"Direction","Compass direction",MemesisClient.directionEnabled);
        toggle(c,x,y+246,w,"Server ping","Connection latency",MemesisClient.pingEnabled);
    }
    private void drawConfigs(DrawContext c,int x,int y,int w){
        round(c,x,y,w,76,13,CARD);c.drawText(textRenderer,Text.literal("MEMESIS VISUAL"),x+15,y+15,PURPLE,false);
        c.drawText(textRenderer,Text.literal("Dark interface • custom M identity"),x+15,y+39,WHITE,false);
        round(c,x,y+91,w,76,13,CARD);c.drawText(textRenderer,Text.literal("MENU KEY"),x+15,y+106,PURPLE,false);
        c.drawText(textRenderer,Text.literal("RIGHT SHIFT  /  open and close"),x+15,y+130,WHITE,false);
        round(c,x,y+182,w,76,13,CARD);c.drawText(textRenderer,Text.literal("GAME VERSION"),x+15,y+197,PURPLE,false);
        c.drawText(textRenderer,Text.literal("Minecraft 1.21.1  •  Fabric"),x+15,y+221,WHITE,false);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button!=0)return super.mouseClicked(mx,my,button);
        int x=left(),y=top(),w=pw(),sw=side(),cx=x+sw+26,cw=x+w-25-cx;
        for(int i=0;i<4;i++){int ty=y+84+i*48;if(inside(mx,my,x+11,ty-7,sw-22,39)){tab=i;return true;}}
        if(tab==0){
            if(inside(mx,my,cx,y+100,cw,48)){MemesisClient.haloEnabled=!MemesisClient.haloEnabled;return true;}
            if(inside(mx,my,cx,y+156,cw,48)){MemesisClient.trailEnabled=!MemesisClient.trailEnabled;return true;}
            if(inside(mx,my,cx,y+212,cw,48)){MemesisClient.jumpParticlesEnabled=!MemesisClient.jumpParticlesEnabled;return true;}
            if(inside(mx,my,cx,y+268,cw,48)){MemesisClient.hitParticlesEnabled=!MemesisClient.hitParticlesEnabled;return true;}
            if(inside(mx,my,cx,y+355,cw,48)){MemesisClient.fpsEnabled=!MemesisClient.fpsEnabled;return true;}
        }else if(tab==1){
            if(inside(mx,my,cx,y+100,cw,48)){MemesisClient.hitParticlesEnabled=!MemesisClient.hitParticlesEnabled;return true;}
            if(inside(mx,my,cx,y+156,cw,48)){MemesisClient.healthEnabled=!MemesisClient.healthEnabled;return true;}
            if(inside(mx,my,cx,y+212,cw,48)){MemesisClient.armorEnabled=!MemesisClient.armorEnabled;return true;}
        }else if(tab==2){
            if(inside(mx,my,cx,y+100,cw,48)){MemesisClient.fpsEnabled=!MemesisClient.fpsEnabled;return true;}
            if(inside(mx,my,cx,y+156,cw,48)){MemesisClient.coordinatesEnabled=!MemesisClient.coordinatesEnabled;return true;}
            if(inside(mx,my,cx,y+212,cw,48)){MemesisClient.speedEnabled=!MemesisClient.speedEnabled;return true;}
            if(inside(mx,my,cx,y+268,cw,48)){MemesisClient.directionEnabled=!MemesisClient.directionEnabled;return true;}
            if(inside(mx,my,cx,y+324,cw,48)){MemesisClient.pingEnabled=!MemesisClient.pingEnabled;return true;}
        }
        int bx=x+w-25-92,by=y+ph()-39;if(inside(mx,my,bx,by,92,25)){close();return true;}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}
