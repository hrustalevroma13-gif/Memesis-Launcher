package ru.memesis.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class MemesisMenuScreen extends Screen {
    private static final int SHADOW=0xB8000000, BG=0xF0090F0B, SIDE=0xF00D1711;
    private static final int CARD=0xE0142119, CARD_HOVER=0xF01B3022;
    private static final int GREEN=0xFF72FF9C, GREEN_DARK=0xFF245C39;
    private static final int WHITE=0xFFF0FFF4, MUTED=0xFF91AA99, LINE=0x554A7658;
    private int tab=0;
    private float openProgress=0f;
    private boolean draggingBrightness=false;
    private String listeningFor=null;

    public MemesisMenuScreen(){super(Text.literal("Memesis Visual"));}
    private int pw(){return Math.min(850,this.width-24);}
    private int ph(){return Math.min(500,this.height-24);}
    private int left(){return (this.width-pw())/2;}
    private int top(){return (this.height-ph())/2;}
    private int side(){return 178;}
    private boolean inside(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    // Approximate rounded corners with five horizontal bands to keep draw calls low.
    private void round(DrawContext c,int x,int y,int w,int h,int r,int color){
        if(w<=0||h<=0)return;
        int radius=Math.max(0,Math.min(Math.min(r,7),Math.min(w,h)/2));
        if(radius==0){c.fill(x,y,x+w,y+h,color);return;}
        int inset=radius, half=Math.max(1,radius/2), band=Math.max(1,radius/2);
        c.fill(x+inset,y,x+w-inset,y+band,color);
        if(h>band)c.fill(x+half,y+band,x+w-half,y+Math.min(h,band*2),color);
        int middleTop=Math.min(h,band*2), middleBottom=Math.max(middleTop,h-band*2);
        if(middleBottom>middleTop)c.fill(x,y+middleTop,x+w,y+middleBottom,color);
        if(h>band)c.fill(x+half,y+middleBottom,x+w-half,y+Math.max(middleBottom,h-band),color);
        c.fill(x+inset,y+Math.max(0,h-band),x+w-inset,y+h,color);
    }
    private void logo(DrawContext c,int x,int y){
        round(c,x,y,42,42,14,0xFF102B1A);round(c,x+3,y+3,36,36,12,0xFF183D25);
        c.drawCenteredTextWithShadow(textRenderer,Text.literal("M"),x+21,y+12,GREEN);
        round(c,x+13,y+34,16,2,1,GREEN);
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        openProgress=Math.min(1f,openProgress+delta*5f);
        c.fill(0,0,width,height,(int)(155*openProgress)<<24);
        int x=left(),y=top()+(int)((1-openProgress)*9),w=pw(),h=ph(),sw=side();
        round(c,x-7,y-7,w+14,h+14,25,SHADOW);round(c,x,y,w,h,23,BG);
        round(c,x+1,y+1,sw+1,h-2,22,SIDE);
        logo(c,x+17,y+17);
        c.drawText(textRenderer,Text.literal("MEMESIS"),x+69,y+20,WHITE,false);
        c.drawText(textRenderer,Text.literal("ВИЗУАЛЬНЫЙ КЛИЕНТ"),x+69,y+36,GREEN,false);
        round(c,x+17,y+70,sw-34,1,1,LINE);
        String[] names={"Главная","Визуалы","HUD и PvP","Производительность","Клавиши","Настройки"};
        String[] icons={"⌂","◈","✦","⚡","⌨","⚙"};
        for(int i=0;i<names.length;i++){
            int ty=y+88+i*49;boolean active=tab==i,hover=inside(mx,my,x+10,ty-7,sw-20,40);
            if(active||hover){round(c,x+10,ty-7,sw-20,40,12,active?0xCC183A25:CARD_HOVER);if(active)round(c,x+10,ty+2,3,22,2,GREEN);}
            round(c,x+22,ty,26,26,9,active?GREEN_DARK:CARD);
            c.drawCenteredTextWithShadow(textRenderer,Text.literal(icons[i]),x+35,ty+8,active?GREEN:MUTED);
            c.drawText(textRenderer,Text.literal(names[i]),x+60,ty+9,active?WHITE:MUTED,false);
        }
        round(c,x+17,y+h-57,sw-34,1,1,LINE);round(c,x+20,y+h-39,7,7,4,GREEN);
        c.drawText(textRenderer,Text.literal("1.21.1  •  FABRIC"),x+34,y+h-41,MUTED,false);
        int cx=x+sw+25,right=x+w-24,cw=right-cx;
        String heading=tab==0?"Добро пожаловать":tab==1?"Визуальные эффекты":tab==2?"Игровой интерфейс":tab==3?"Производительность":tab==4?"Назначение клавиш":"Настройки клиента";
        c.drawText(textRenderer,Text.literal(heading),cx,y+22,WHITE,false);
        c.drawText(textRenderer,Text.literal("MEMESIS  /  ТВОЙ СТИЛЬ ИГРЫ"),cx,y+41,MUTED,false);
        round(c,cx,y+62,cw,1,1,LINE);
        if(tab==0)drawHome(c,cx,y+80,cw);
        else if(tab==1)drawVisuals(c,cx,y+80,cw,mx,my);
        else if(tab==2)drawHud(c,cx,y+80,cw,mx,my);
        else if(tab==3)drawPerformance(c,cx,y+80,cw,mx,my);
        else if(tab==4)drawKeybinds(c,cx,y+80,cw,mx,my);
        else drawSettings(c,cx,y+80,cw,mx,my);
        int bx=right-96,by=y+h-39;boolean hov=inside(mx,my,bx,by,96,26);
        round(c,bx,by,96,26,10,hov?GREEN_DARK:CARD);
        c.drawCenteredTextWithShadow(textRenderer,Text.literal("ЗАКРЫТЬ"),bx+48,by+9,WHITE);
        super.render(c,mx,my,delta);
    }
    private void card(DrawContext c,int x,int y,int w,String title,String desc,boolean enabled,int mx,int my){
        boolean hover=inside(mx,my,x,y,w,58);round(c,x,y,w,58,12,hover?CARD_HOVER:CARD);
        round(c,x+12,y+13,3,32,2,enabled?GREEN:0xFF46604D);
        c.drawText(textRenderer,Text.literal(title),x+24,y+10,WHITE,false);
        c.drawText(textRenderer,Text.literal(desc),x+24,y+31,MUTED,false);
        int sx=x+w-48,sy=y+19;round(c,sx,sy,35,19,10,enabled?GREEN_DARK:0xFF354139);
        round(c,enabled?sx+19:sx+3,sy+3,13,13,7,enabled?GREEN:0xFFB8CDBE);
    }
    private void label(DrawContext c,int x,int y,String value){c.drawText(textRenderer,Text.literal(value),x,y,GREEN,false);}
    private void drawHome(DrawContext c,int x,int y,int w){
        round(c,x,y,w,104,16,0xD0122919);round(c,x+15,y+16,3,72,2,GREEN);
        label(c,x+30,y+19,"ТВОЙ КЛИЕНТ. ТВОЙ СТИЛЬ.");
        c.drawText(textRenderer,Text.literal("Добро пожаловать в Memesis Visual"),x+30,y+42,WHITE,false);
        c.drawText(textRenderer,Text.literal("Визуальные эффекты и удобный игровой HUD."),x+30,y+64,MUTED,false);
        int gap=12,half=(w-gap)/2,yy=y+119;
        info(c,x,yy,half,"ВИЗУАЛЫ","Нимб, следы и эффекты",GREEN);
        info(c,x+half+gap,yy,half,"ИНТЕРФЕЙС","FPS, координаты и статус",WHITE);
        label(c,x,yy+105,"БЫСТРОЕ УПРАВЛЕНИЕ");
        c.drawText(textRenderer,Text.literal("Right Shift — открыть или закрыть это меню"),x,yy+127,WHITE,false);
        c.drawText(textRenderer,Text.literal("Настраивай эффекты и цвета в соответствующих разделах."),x,yy+148,MUTED,false);
    }
    private void info(DrawContext c,int x,int y,int w,String title,String desc,int accent){
        round(c,x,y,w,82,13,CARD);round(c,x+13,y+14,3,54,2,accent);
        c.drawText(textRenderer,Text.literal(title),x+26,y+19,accent,false);
        c.drawText(textRenderer,Text.literal(desc),x+26,y+43,WHITE,false);
    }
    private void drawVisuals(DrawContext c,int x,int y,int w,int mx,int my){
        label(c,x,y,"ЭФФЕКТЫ ПЕРСОНАЖА");
        int gap=12,half=(w-gap)/2,yy=y+23;
        card(c,x,yy,half,"Нимб над головой","Геометрическое кольцо",MemesisClient.haloEnabled,mx,my);
        card(c,x+half+gap,yy,half,"След движения","Светящийся след при ходьбе",MemesisClient.trailEnabled,mx,my);
        card(c,x,yy+70,half,"Эффект прыжка","Кольцо при отрыве от земли",MemesisClient.jumpParticlesEnabled,mx,my);
        card(c,x+half+gap,yy+70,half,"Эффект попадания","Визуальная вспышка удара",MemesisClient.hitParticlesEnabled,mx,my);
        label(c,x,yy+145,"ЦВЕТ И ЯРКОСТЬ");
        slider(c,x,yy+169,w,"Яркость эффектов",MemesisClient.colorBrightness,mx,my);
        c.drawText(textRenderer,Text.literal("Изменение применяется к нимбу и геометрическому следу."),x,yy+205,MUTED,false);
    }
    private void drawHud(DrawContext c,int x,int y,int w,int mx,int my){
        label(c,x,y,"ИНФОРМАЦИЯ НА ЭКРАНЕ");
        int gap=12,half=(w-gap)/2,yy=y+23;
        card(c,x,yy,half,"Счётчик FPS","Текущая частота кадров",MemesisClient.fpsEnabled,mx,my);
        card(c,x+half+gap,yy,half,"Координаты","Позиция X / Y / Z",MemesisClient.coordinatesEnabled,mx,my);
        card(c,x,yy+70,half,"Скорость","Скорость перемещения",MemesisClient.speedEnabled,mx,my);
        card(c,x+half+gap,yy+70,half,"Здоровье","Текущие очки здоровья",MemesisClient.healthEnabled,mx,my);
        card(c,x,yy+140,half,"Броня","Уровень защиты",MemesisClient.armorEnabled,mx,my);
        card(c,x+half+gap,yy+140,half,"Направление","Сторона света",MemesisClient.directionEnabled,mx,my);
        card(c,x,yy+210,half,"Пинг сервера","Задержка соединения",MemesisClient.pingEnabled,mx,my);
    }

    private void drawPerformance(DrawContext c,int x,int y,int w,int mx,int my){
        label(c,x,y,"ОПТИМИЗАЦИЯ КЛИЕНТА");
        card(c,x,y+23,w,"FPS Boost","Минимум частиц и отключение теней сущностей",MemesisClient.fpsBoostEnabled,mx,my);
        round(c,x,y+94,w,104,13,CARD);
        c.drawText(textRenderer,Text.literal("ЧТО МЕНЯЕТ РЕЖИМ"),x+14,y+108,GREEN,false);
        c.drawText(textRenderer,Text.literal("• Частицы Minecraft: минимальные"),x+14,y+132,WHITE,false);
        c.drawText(textRenderer,Text.literal("• Тени сущностей: выключены"),x+14,y+151,WHITE,false);
        c.drawText(textRenderer,Text.literal("• При выключении прежние настройки восстановятся"),x+14,y+170,MUTED,false);
        c.drawText(textRenderer,Text.literal("Эффект зависит от видеокарты, мира и модов."),x,y+215,MUTED,false);
    }

    private void bindRow(DrawContext c,int x,int y,int w,String name,net.minecraft.client.option.KeyBinding key,String id){
        boolean active=id.equals(listeningFor);
        round(c,x,y,w,42,10,active?0xCC214A30:CARD);
        c.drawText(textRenderer,Text.literal(name),x+12,y+15,WHITE,false);
        String value=active?"НАЖМИ КЛАВИШУ":key.getBoundKeyLocalizedText().getString().toUpperCase();
        int bw=Math.max(86,textRenderer.getWidth(value)+18),bx=x+w-bw-8;
        round(c,bx,y+8,bw,26,8,active?GREEN_DARK:0xFF263B2C);
        c.drawCenteredTextWithShadow(textRenderer,Text.literal(value),bx+bw/2,y+17,active?GREEN:WHITE);
    }

    private void drawKeybinds(DrawContext c,int x,int y,int w,int mx,int my){
        label(c,x,y,"КЛАВИША ДЛЯ КАЖДОЙ ФУНКЦИИ");
        c.drawText(textRenderer,Text.literal("Нажми на поле справа, затем нажми нужную клавишу."),x,y+19,MUTED,false);
        int yy=y+43;
        bindRow(c,x,yy,w,"Нимб",MemesisClient.haloToggleKey,"halo"); yy+=48;
        bindRow(c,x,yy,w,"След движения",MemesisClient.trailToggleKey,"trail"); yy+=48;
        bindRow(c,x,yy,w,"Эффект прыжка",MemesisClient.jumpToggleKey,"jump"); yy+=48;
        bindRow(c,x,yy,w,"Эффект попадания",MemesisClient.hitToggleKey,"hit"); yy+=48;
        bindRow(c,x,yy,w,"FPS Boost",MemesisClient.fpsBoostToggleKey,"fps");
        c.drawText(textRenderer,Text.literal("Backspace — убрать назначение. Escape — отменить."),x,y+yy-y+51,MUTED,false);
    }

    private void startListening(String id){ listeningFor=id; }
    private net.minecraft.client.option.KeyBinding selectedBinding(){
        return switch(listeningFor){
            case "halo" -> MemesisClient.haloToggleKey;
            case "trail" -> MemesisClient.trailToggleKey;
            case "jump" -> MemesisClient.jumpToggleKey;
            case "hit" -> MemesisClient.hitToggleKey;
            case "fps" -> MemesisClient.fpsBoostToggleKey;
            default -> null;
        };
    }

    @Override public boolean keyPressed(int keyCode,int scanCode,int modifiers){
        if(listeningFor!=null){
            if(keyCode==256){listeningFor=null;return true;}
            net.minecraft.client.option.KeyBinding binding=selectedBinding();
            if(binding!=null){
                binding.setBoundKey(keyCode==259?net.minecraft.client.util.InputUtil.UNKNOWN_KEY:
                        net.minecraft.client.util.InputUtil.fromKeyCode(keyCode,scanCode));
                net.minecraft.client.option.KeyBinding.updateKeysByCode();
                net.minecraft.client.MinecraftClient.getInstance().options.write();
            }
            listeningFor=null;
            return true;
        }
        return super.keyPressed(keyCode,scanCode,modifiers);
    }

    private void drawSettings(DrawContext c,int x,int y,int w,int mx,int my){
        label(c,x,y,"ВНЕШНИЙ ВИД");
        round(c,x,y+23,w,74,13,CARD);logo(c,x+13,y+39);
        c.drawText(textRenderer,Text.literal("MEMESIS VISUAL"),x+68,y+43,WHITE,false);
        c.drawText(textRenderer,Text.literal("Чёрная тема • неоново-зелёный стиль"),x+68,y+64,MUTED,false);
        label(c,x,y+116,"НАСТРОЙКА ЭФФЕКТОВ");
        slider(c,x,y+142,w,"Общая яркость",MemesisClient.colorBrightness,mx,my);
        c.drawText(textRenderer,Text.literal("Ползунок меняет интенсивность зелёного свечения."),x,y+180,MUTED,false);
        round(c,x,y+208,w,62,13,CARD);
        c.drawText(textRenderer,Text.literal("КЛАВИША МЕНЮ"),x+14,y+220,GREEN,false);
        c.drawText(textRenderer,Text.literal("ПРАВЫЙ SHIFT  •  открыть / закрыть"),x+14,y+242,WHITE,false);
    }
    private void slider(DrawContext c,int x,int y,int w,String title,float value,int mx,int my){
        c.drawText(textRenderer,Text.literal(title),x,y,WHITE,false);
        c.drawText(textRenderer,Text.literal(Math.round(value*100)+"%"),x+w-34,y,MUTED,false);
        int sx=x,sy=y+20,sw=w-2;round(c,sx,sy,sw,5,3,0xFF304536);
        round(c,sx,sy,Math.max(5,(int)(sw*value)),5,3,GREEN);
        round(c,sx+(int)(sw*value)-5,sy-4,10,13,5,WHITE);
    }
    private void setBrightness(double mx){
        int x=left()+side()+25,w=pw()-side()-49;
        int sx=x,sw=w-2;
        MemesisClient.colorBrightness=(float)Math.max(0.15,Math.min(1.0,(mx-sx)/sw));
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button!=0)return super.mouseClicked(mx,my,button);
        int x=left(),y=top(),w=pw(),sw=side(),cx=x+sw+25,cw=x+w-24-cx;
        for(int i=0;i<6;i++){int ty=y+88+i*49;if(inside(mx,my,x+10,ty-7,sw-20,40)){tab=i;return true;}}
        int contentY=y+80,gap=12,half=(cw-gap)/2;
        if(tab==1){
            int yy=contentY+23;
            if(inside(mx,my,cx,yy,half,58)){MemesisClient.haloEnabled=!MemesisClient.haloEnabled;return true;}
            if(inside(mx,my,cx+half+gap,yy,half,58)){MemesisClient.trailEnabled=!MemesisClient.trailEnabled;return true;}
            if(inside(mx,my,cx,yy+70,half,58)){MemesisClient.jumpParticlesEnabled=!MemesisClient.jumpParticlesEnabled;return true;}
            if(inside(mx,my,cx+half+gap,yy+70,half,58)){MemesisClient.hitParticlesEnabled=!MemesisClient.hitParticlesEnabled;return true;}
            if(inside(mx,my,cx,yy+165,cw,25)){draggingBrightness=true;setBrightness(mx);return true;}
        }else if(tab==2){
            int yy=contentY+23;
            if(inside(mx,my,cx,yy,half,58)){MemesisClient.fpsEnabled=!MemesisClient.fpsEnabled;return true;}
            if(inside(mx,my,cx+half+gap,yy,half,58)){MemesisClient.coordinatesEnabled=!MemesisClient.coordinatesEnabled;return true;}
            if(inside(mx,my,cx,yy+70,half,58)){MemesisClient.speedEnabled=!MemesisClient.speedEnabled;return true;}
            if(inside(mx,my,cx+half+gap,yy+70,half,58)){MemesisClient.healthEnabled=!MemesisClient.healthEnabled;return true;}
            if(inside(mx,my,cx,yy+140,half,58)){MemesisClient.armorEnabled=!MemesisClient.armorEnabled;return true;}
            if(inside(mx,my,cx+half+gap,yy+140,half,58)){MemesisClient.directionEnabled=!MemesisClient.directionEnabled;return true;}
            if(inside(mx,my,cx,yy+210,half,58)){MemesisClient.pingEnabled=!MemesisClient.pingEnabled;return true;}
        }else if(tab==3){
            if(inside(mx,my,cx,contentY+23,cw,58)){MemesisClient.setFpsBoost(!MemesisClient.fpsBoostEnabled);return true;}
        }else if(tab==4){
            int yy=contentY+43;
            if(inside(mx,my,cx,yy,cw,42)){startListening("halo");return true;} yy+=48;
            if(inside(mx,my,cx,yy,cw,42)){startListening("trail");return true;} yy+=48;
            if(inside(mx,my,cx,yy,cw,42)){startListening("jump");return true;} yy+=48;
            if(inside(mx,my,cx,yy,cw,42)){startListening("hit");return true;} yy+=48;
            if(inside(mx,my,cx,yy,cw,42)){startListening("fps");return true;}
        }else if(tab==5){
            if(inside(mx,my,cx,contentY+162,cw,25)){draggingBrightness=true;setBrightness(mx);return true;}
        }
        int bx=x+w-24-96,by=y+ph()-39;if(inside(mx,my,bx,by,96,26)){close();return true;}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){
        if(button==0&&draggingBrightness){setBrightness(mx);return true;}
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override public boolean mouseReleased(double mx,double my,int button){
        if(button==0)draggingBrightness=false;
        return super.mouseReleased(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}
