package io.github.eljah.hamsphere;

import com.badlogic.gdx.math.MathUtils;
import static java.lang.Math.*;

/** Renderer-independent simulation. Coordinates and speeds use metres and seconds. */
public final class Quest {
    public static final float R=.145f, STEP=1f/120;
    public static final String[] ROOMS={"Гостиная","Детская","Прачечная","Кабинет","Спальня"};
    public static final String[] LOOT={"Ключ","Лента","Бубенчик","Перо"};
    public static final int TAP=1,FOUND=2,THUD=3,OPEN=4,LEFT=5,RIGHT=6,FAIL=7;
    static final int[] SONG={0,1,1,0};
    public int room, stage, loot, note, sound, misses, strokes;
    public float x,y,z,vx,vy,vz,yaw,look,spin,bank,turns,sideTurns,clock,t,gripL,gripR;
    public float toyX,toyZ,petX,petZ,petYaw,petSpeed,goalX,goalZ,goalY,door,flash,messageTime;
    public boolean won,free,locked,canUse,brake,rolling=true;
    public String message="",objective="",action="";
    float[][] obstacles;
    private float since,remaining,previousSpeed;
    private int last;
    public Quest(){load(0);}
    public void load(int index){
        room=MathUtils.clamp(index,0,4);loot=(1<<room)-1;
        x=yaw=look=vx=vy=vz=spin=bank=turns=sideTurns=door=0;
        gripL=gripR=0;last=-1;since=1;y=R;z=3.05f;
        free=won=locked=brake=false;
        toyX=0;toyZ=1.89f;petX=room==0?-.57f:1.06f;petZ=room==0?1.35f:room==1?1.22f:0;
        petYaw=0;petSpeed=0;messageTime=0;flash=.5f;note=0;
        obstacles=Interiors.obstacles(room);change(0);goal();
    }
    void change(int s){stage=s;t=0;canUse=false;}
    void say(String text,int s){message=text;messageTime=2.8f;sound=s;}
    public void reset(){
        if(won){misses=strokes=0;load(0);}else load(room);
    }
    public boolean doorOpen(){
        return (room==0&&stage>=3)||(room==1&&stage>=4)||(room==2&&stage>=4)||(room==3&&stage>=3);
    }
    public float radius(){return free?.045f:R;}
    public float distance(float a,float b){float dx=x-a,dz=z-b;return (float)sqrt(dx*dx+dz*dz);}
    public float bearing(){return wrap((float)atan2(goalX-x,z-goalZ)-yaw);}
    static float wrap(float a){return (float)atan2(sin(a),cos(a));}
    public void paw(int hand){
        if(won)return;
        if(hand==0)gripL=1;else gripR=1;
        if(room==3&&stage==1&&distance(0,.50f)<.58f){
            if(hand==SONG[note]){
                note++;sound=hand==0?LEFT:RIGHT;
                if(note==4){change(2);say("Кеша узнал свой напев!",FOUND);}
            }else{note=0;say("Сначала. Левая, правая, правая, левая",FAIL);}
            return;
        }
        if(locked||since<.075f||(room==2&&stage==2)||(room==4&&stage==3))return;
        strokes++;
        float p=(last!=hand?.76f:.47f)*(free?1.15f:1);
        float speed=(float)sqrt(vx*vx+vz*vz);
        float grip=speed>.08f?.68f:1;
        vx=grip*vx+p*(float)sin(yaw);vz=grip*vz-p*(float)cos(yaw);
        since=0;last=hand;sound=TAP;
    }
    public void use(){
        if(won){reset();return;}
        if(!canUse)return;
        switch(room){
            case 1: change(2);locked=true;say("Поезд отправляется!",OPEN);break;
            case 2: change(1);locked=true;say("Полосатый заметил ленту…",TAP);break;
            case 3: change(1);locked=true;note=0;sound=LEFT;break;
            case 4: change(1);locked=true;say("Кот потянулся за пером!",TAP);break;
        }
    }
    public void advance(float dt){
        remaining+=min(.125f,max(0,dt));
        while(remaining>=STEP){remaining-=STEP;step(STEP);}
        goal();
    }
    void step(float h){
        if(won)return;
        clock+=h;t+=h;since+=h;flash=max(0,flash-h*1.4f);messageTime=max(0,messageTime-h);
        gripL=max(0,gripL-h*3.8f);gripR=max(0,gripR-h*3.8f);
        if(doorOpen())door=min(1,door+1.4f*h);
        float oldX=x,oldZ=z;
        if(!locked)move(h);else vx=vz=0;
        switch(room){
            case 0: fetch(h);break;
            case 1: rail(h);break;
            case 2: launch(h);break;
            case 3: echo(h);break;
            case 4: escape(h);break;
        }
        float dx=x-oldX,dz=z-oldZ,cs=(float)cos(yaw),sn=(float)sin(yaw);
        float a=(dx*sn-dz*cs)/R,b=(dx*cs+dz*sn)/R;
        if(!locked&&!free){turns+=a;sideTurns+=b;}
        boolean tumble=rolling&&!free&&!locked&&!brake&&since>.30f&&
            ((room==1&&stage==4&&z>-3.4f&&vz<-.15f)||(room==2&&stage==2)||previousSpeed>1.18f);
        if(tumble){spin=wrap(spin+a);bank=wrap(bank-b);}
        else{spin*=1-h*9;bank*=1-h*9;}
        if(door>.67f&&abs(x)<.39f&&z< -3.46f){load(room+1);sound=OPEN;}
    }
    private void move(float h){
        float slope=room==1&&stage==4&&z< -1.84f&&z> -3.42f?.62f/1.58f:0;
        boolean air=room==2&&stage==2||room==4&&stage==3;
        if(!air){
            vz-=h*9.81f*(5f/7)*slope/(1+slope*slope);
            float friction=brake?14:free?2.0f:1.15f;
            vx*=1-h*friction;vz*=1-h*friction;
            if(brake&&abs(vx)+abs(vz)<.025f)vx=vz=0;
        }
        previousSpeed=(float)sqrt(vx*vx+vz*vz);
        x+=vx*h;z+=vz*h;
        if(air){vy-=9.81f*h;y+=vy*h;}
        else y=radius()+floor();
        float r=radius();
        if(!air){
            for(float[] box:obstacles)collide(box[0],box[1],box[2],box[3],r);
            if(room==1&&stage<2)collide(0,-.98f,.64f,3.35f,r);
            if(room==2&&stage==0){
                collide(0,-.25f,.57f,1.03f,r);
                collide(.88f,.18f,.7f,.9f,r);
            }
            if(room==3)collide(1.15f,-.32f,.46f,.45f,r);
            if(room==4&&stage!=2)collide(0,-3.16f,3.48f,1.10f,r);
        }
        float limit=room==1&&stage>=3?.346f:room==4&&stage==2?1.55f:3.22f-r;
        if(abs(x)>limit){x=copy(limit,x);vx*=-.32f;}
        if(z>3.73f-r){z=3.73f-r;vz*=-.32f;}
        if(z< -3.73f+r){z=-3.73f+r;vz*=-.32f;}
    }
    float floor(){
        if(room==1&&stage==4)return .62f*MathUtils.clamp((z+3.42f)/1.58f,0,1);
        if(room==4&&stage==2)return 2.06f;
        return 0;
    }
    private static float copy(float a,float sign){return sign<0?-a:a;}
    private void collide(float cx,float cz,float w,float d,float r){
        float dx=x-cx,dz=z-cz;
        float px=w*.5f+r-abs(dx),pz=d*.5f+r-abs(dz);
        if(px<=0||pz<=0)return;
        if(px<pz){x+=copy(px,dx);if(vx*dx<0)vx*=-.3f;}
        else{z+=copy(pz,dz);if(vz*dz<0)vz*=-.3f;}
    }
    private void approach(float ax,float az,float v,float h){
        float dx=ax-petX,dz=az-petZ,dist=(float)sqrt(dx*dx+dz*dz);
        petSpeed=dist>.015f?1:0;
        if(dist>.001f){petYaw=(float)atan2(dx,dz);float f=min(1,v*h/dist);petX+=dx*f;petZ+=dz*f;}
    }
    private void fetch(float h){
        if(stage==0){
            petYaw=(float)atan2(x-petX,z-petZ);
            if(distance(toyX,toyZ)<.258f){
                float dx=toyX-x,dz=toyZ-z,dd=max(.001f,distance(toyX,toyZ));
                vx=-.12f*dx/dd;vz=-.12f*dz/dd;
                change(1);say("Барни, апорт!",THUD);
            }
        }else if(stage==1){
            float u=min(t/1.3f,1);u=1-(1-u)*(1-u);
            toyX=1.22f*u;toyZ=1.89f-3.10f*u;
            approach(toyX-.17f,toyZ+.18f,2.3f,h);
            if(t>1.94f){change(2);say("В корзине блестит ключ",FOUND);}
        }else if(stage==2&&distance(1.22f,-1.21f)<.42f){
            loot|=1;change(3);say("Заводной ключ для паровоза",OPEN);
        }else if(stage>=3)approach(-1.36f,-1.8f,1.35f,h);
    }
    public float train(){return stage<2?0:stage>=3?1:smooth((t-.42f)/3.2f);}
    static float smooth(float u){u=MathUtils.clamp(u,0,1);return u*u*(3-2*u);}
    private void rail(float h){
        if(stage==0&&distance(-1.23f,1.69f)<.38f){change(1);say("Морковка! Ушастый освободил путь",FOUND);}
        if(stage>0)approach(-1.46f,1.82f,1.12f,h);
        if(stage==2){
            float u=train();x*=1-h*16;z+=(1.15f-z)*h*max(0,16-t*36);
            if(t>.42f)z=1.15f-2.99f*u;
            y=R+.087f+.533f*u;
            if(t>3.72f){change(3);locked=false;x=0;z=-1.84f;y=R+.62f;yaw=0;}
        }
        if(stage==3){
            y=R+.62f;z=MathUtils.clamp(z,-1.88f,-1.40f);
            if(t>.36f){loot|=2;change(4);say("Лента с вагона. Держись!",FOUND);vz=-.64f;z=-1.88f;}
        }
        if(stage==4&&z> -1.84f){z=-1.84f;vz=min(-.1f,vz);}
    }
    private void launch(float h){
        if(stage==1){
            x*=1-h*9;z+=(.68f-z)*h*9;y+=(R+.116f-y)*h*9;
            if(t>1.32f){change(2);locked=false;vy=4.34f;vz=-2.86f;since=1;sound=THUD;yaw=0;}
        }else if(stage==2&&y<=R&&vy<0){
            y=R;vy=0;vx*=.15f;vz*=.1f;change(3);flash=.35f;say("На ковре лежит бубенчик",THUD);
        }else if(stage==3&&distance(-.84f,-2.17f)<.42f){
            loot|=4;change(4);say("Бубенчик от кошачьего ошейника",FOUND);
        }
    }
    private void echo(float h){
        if(stage==1){x*=1-h*12;z+=(.5f-z)*h*12;}
        if(stage==2){
            if(t>1.48f){locked=false;if(distance(-.94f,-1.55f)<.38f){
                loot|=8;change(3);say("Маховое перо. Кот не устоит!",FOUND);
            }}
        }
    }
    public float lift(){return stage<1?0:stage>1?1:smooth((t-.8f)/2.8f);}
    private void escape(float h){
        if(stage==0){
            approach(x,z,.54f,h);
            if(distance(petX,petZ)<.38f){
                float d=max(.01f,distance(petX,petZ));
                vx=(x-petX)*1.65f/d;vz=(z-petZ)*1.65f/d;
                petX=1.42f;petZ=-1.65f;say("Кот отбил шар. Спеши к корзине!",THUD);
            }
        }else if(stage==1){
            float u=lift();approach(1.08f,-2.05f,2.2f,h);
            x+=(.84f-x)*h*11;z+=(-2.14f-z)*h*11;y=R+.05f+2.01f*u;
            if(t>3.6f)z=-2.14f-.99f*smooth((t-3.6f)/.8f);
            if(t>4.42f){change(2);locked=false;yaw=(float)PI;look=-.29f;say("Замок внизу. Прыгай!",OPEN);}
        }else if(stage==2&&z> -2.58f){
            change(3);vz=max(vz,1.12f);vx*=.35f;vy=0;
        }else if(stage==3&&y<=R){
            change(4);free=true;y=.045f;vy=vx=vz=0;toyX=x;toyZ=z;
            petX=1.48f;petZ=-2.20f;flash=.86f;yaw=(float)atan2(-1.28f-x,z-3.48f);look=0;
            say("Шар раскрылся! В норку!",THUD);
        }else if(stage==4){
            if(distance(-1.28f,3.48f)<.32f){won=true;sound=OPEN;return;}
            if(t>1.9f)approach(x,z,.76f,h);
            if(distance(petX,petZ)<.255f){
                misses++;x=toyX;z=toyZ;petX=1.48f;petZ=-2.2f;t=0;
                vx=vz=0;yaw=(float)atan2(-1.28f-x,z-3.48f);say("Пойман! Ещё попытка",FAIL);
            }
        }
    }
    private void target(float a,float b,float height,String task,String verb,float range){
        goalX=a;goalZ=b;goalY=height;objective=task;action=verb;canUse=range>0&&distance(a,b)<range;
    }
    private void target(float a,float b,String task){target(a,b,.22f,task,"",0);}
    void goal(){
        if(won){target(x,z,"Свобода!");return;}
        if(doorOpen()){target(0,-3.59f,room==1?"Скатись к двери":"Прокатись в открытую дверь");return;}
        switch(room){
            case 0:
                if(stage==0)target(0,1.89f,"Толкни красный мяч щенку");
                else target(1.22f,-1.21f,stage==1?"Следуй за Барни":"Подбери заводной ключ");break;
            case 1:
                if(stage==0)target(-1.23f,1.69f,"Найди морковку для кролика");
                else if(stage==1)target(0,1.15f,.27f,"Подкатись к голубому вагону","Завести поезд",.50f);
                else target(0,-1.84f,.91f,"Забери ленту на верхней станции","",0);break;
            case 2:
                if(stage==0)target(0,.68f,.36f,"Заберись на край доски","Помахать лентой",.43f);
                else target(-.84f,-2.17f,stage==1?"Кот задел утюг!":"Подбери бубенчик");break;
            case 3:
                if(stage==0)target(0,.50f,.23f,"Докати бубенчик до пюпитра","Позвонить",.46f);
                else if(stage==1)target(1.15f,-.32f,.82f,"Повтори лапками за Кешей","",0);
                else target(-.94f,-1.55f,"Подбери перо попугая");break;
            case 4:
                if(stage==0)target(.84f,-2.14f,.38f,"Обойди кота и найди люльку","Приманить кота пером",.48f);
                else if(stage==1)target(.84f,-3.13f,2.32f,"Кот тянет шнур люльки","",0);
                else if(!free)target(.40f,-1.5f,"Скатись со шкафа на пол");
                else target(-1.28f,3.48f,.11f,"Убегай в норку у плинтуса!","",0);break;
        }
    }
}
