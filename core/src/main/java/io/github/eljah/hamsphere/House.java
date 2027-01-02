package io.github.eljah.hamsphere;

import java.util.ArrayList;
import static java.lang.Math.*;

/** The physical state is kept for the entire house. Identifiers are stable across saves. */
final class House {
    static final int TRAIN=1, SPRING=2, STAIR=3, RAMP=4, BRIDGE=5, CLOSET=6;
    static final int BOX=0, INCLINE=1, WAGON=2, BOARD=3, CABINET=4, LEDGE=5, WEDGE=6;
    static final float WEDGE_W=.66f, WEDGE_D=1.22f, WEDGE_H=.39f;
    static final int RED=0, CYAN=1, SUN=2, LIME=3, VIOLET=4, CORAL=5, INDIGO=6, SNOW=7, PAD=8;
    static final int[] COLORS={0xf04434,0x10acc2,0xffb926,0x8eba37,0xb164df,0xff7835,0x4866de,0xe8ebdf,0x1cc9ba};
    static final String[] COLORS_RU={"красный","бирюзовый","жёлтый","зелёный","лиловый","оранжевый","синий","белый","мятный"};
    static final String[] SIGNS={"мяч","катушка","шестерня","бочонок","кристалл","противовес","гироскоп","жемчужина","пандус"};
    static final String[] KEYS={"мак","волна","солнце"};
    // These are intentionally different routes, not consecutive single-use levels.
    static final int[] TYPE={
        STAIR, TRAIN, SPRING, RAMP, BRIDGE, STAIR,0,
        RAMP, SPRING, BRIDGE, STAIR, RAMP, TRAIN,0,
        BRIDGE, STAIR, TRAIN, SPRING, BRIDGE, RAMP,0,
        SPRING, TRAIN, BRIDGE, RAMP, STAIR, CLOSET,0
    };
    static final String[] CODES={
        "","","","021","","1020","",
        "","120","0121","2102","","2010","",
        "1021","21012","","1210","20120","01021","",
        "10202","02012","210201","102120","201012","012102",""
    };
    static final String[] TITLES={
        "Собачья шкатулка","Заводная ветка","Гладильная доска","Азбука Кеши","Мост из разделочных досок","Этюд на трёх клавишах","Парадная анфилада",
        "Стол на колёсах","Тиски и противовес","Через сухой ручей","Каталог переплётчика","Мокрый спуск","Последний вагон","Солнечные замки",
        "Лесенка из палитр","По ящикам за катушкой","Развёртка экрана","Матрас с секретом","По брусьям","Чайный поднос","Секрет реставратора",
        "Нырок наоборот","Поезд часовщика","По ту сторону экрана","Небесная механика","Шляпные коробки","Последний оборот","Тихий час"
    };
    static final String[] NAMES={
        "Гостиная","Детская","Прачечная","Кабинет","Кухня","Музыкальный салон","Парадный холл",
        "Столовая","Мастерская","Зимний сад","Библиотека","Ванная","Игровая","Солнечная галерея",
        "Художественная студия","Швейная","Телевизионная","Гостевая","Спортзал","Чайная","Картинная галерея",
        "Аквариумная","Мастерская игрушек","Кинозал","Обсерватория","Гардеробная","Спальня","Ночной коридор"
    };
    // A device may record a tune long before the mechanism it belongs to is found.
    static final int[] PLAQUE={
        -1,-1,-1,1,-1,4,-1,
        -1,9,7,8,-1,11,-1,
        12,16,-1,15,3,2,-1,
        0,23,21,7,10,25,-1
    };
    static int riddleSource(int id){return id<0||id>=28?-1:PLAQUE[id];}
    static float riddleX(int id){return id%2==1?-1.54f:1.54f;}
    static int hall(int id){return id/7*7+6;}
    static int side(int id){return id%7%2==0?-1:1;}
    static float doorZ(int id){return 6.6f-(id%7/2)*6.6f;}
    static boolean hallId(int id){return id%7==6;}
    static float sq(float x){return x*x;}
    static float dist(float x,float z,float a,float b){return (float)sqrt(sq(x-a)+sq(z-b));}

    static class Body {
        public float x,y,z,vx,vy,vz,r,mass,bounce,drag,roll,axis;
        boolean ground;
        int support=-1;
        Body(float radius,float kg,float spring,float friction){r=radius;mass=kg;bounce=spring;drag=friction;}
        void at(float a,float height,float b){x=a;y=height+r;z=b;vx=vy=vz=0;ground=true;support=-1;}
    }
    static final class Piece extends Body {
        final int id,origin,dest,kind,door;
        final float startX,startY,startZ,tx,tz;
        final String name;
        int room;
        boolean placed;
        Piece(int id,int from,int to,int kind,String title,float a,float h,float b,float tx,float tz,int door){
            super(kind==PAD?WEDGE_W*.5f:kind==RED?.116f:kind==SNOW?.093f:.105f,
                  kind==PAD?1.30f:kind==CORAL?1.85f:kind==SUN?1.24f:kind==SNOW?.38f:kind==RED?.55f:.93f,
                  kind==RED?.47f:kind==SNOW?.31f:.075f,
                  kind==PAD?3f:kind==CORAL?3.7f:kind==SUN?2.95f:kind==RED?1.68f:2.4f);
            this.id=id;origin=from;dest=to;this.kind=kind;name=title;
            startX=a;startY=h;startZ=b;this.tx=tx;this.tz=tz;this.door=door;
            restore();
        }
        void restore(){at(startX,startY,startZ);room=origin;placed=false;roll=axis=0;}
        void seat(){room=dest;at(tx,kind==PAD?0:.009f,tz);placed=true;}
    }
    static final class Surface {
        final float x,w,d;
        final int type;
        float z,h,delta,oldZ,oldH;
        Surface(int type,float x,float z,float w,float d,float h,float delta){
            this.type=type;this.x=x;this.w=w;this.d=d;this.h=oldH=h;this.z=oldZ=z;this.delta=delta;
        }
        float top(float pz){return h+delta*max(0,min(1,(z+d*.5f-pz)/d));}
        boolean on(float px,float pz,float pad){return abs(px-x)<w*.5f+pad&&abs(pz-z)<d*.5f+pad;}
    }
    static final class Area {
        final int id,kind,flip;
        final String code;
        final ArrayList<Surface> surfaces=new ArrayList<Surface>();
        final ArrayList<Piece> sockets=new ArrayList<Piece>();
        final float[] keyX=new float[3],keyZ=new float[3];
        Piece drive,export,pad;
        Surface wagon,board,summit;
        boolean reached,visited;
        int notes;
        float travel;
        final float[][] obstacles;
        Area(int i){
            id=i;kind=TYPE[i];code=CODES[i];flip=(i/7+i%7/2)%2==0?1:-1;
            obstacles=Interiors.obstacles(i);
            for(int k=0;k<3;k++){
                int j=(k+i/7)%3;
                keyX[k]=flip*(j-1)*1.14f;
                keyZ[k]=j==1?2.41f:2.56f;
            }
        }
        Surface block(int type,float x,float z,float w,float d,float top){
            Surface s=new Surface(type,x*flip,z,w,d,top,0);surfaces.add(s);return s;
        }
        int done(){int n=0;for(Piece p:sockets)if(p.placed)n++;return n;}
        boolean tuned(){return notes==code.length();}
        boolean ready(){return reached&&(pad==null||pad.placed)&&tuned()&&done()==sockets.size();}
        boolean powered(){return drive!=null&&drive.placed;}
        boolean active(Surface s){return s.type!=WEDGE||pad.placed;}
        // Each board meets both landings exactly, including the top of the wardrobe.
        void join(Surface low,Surface high,float width){
            float from=low.z-low.d*.5f,to=high.z+high.d*.5f;
            surfaces.add(new Surface(INCLINE,low.x,(from+to)*.5f,width,from-to,low.h,high.h-low.h));
        }
        void flight(int count,float x,float start,float end,float rise){
            Surface prev=null;
            for(int i=0;i<count;i++){
                boolean last=i==count-1;
                summit=block(last?LEDGE:BOX,x,start+(end-start)*i/(count-1),last?1.22f:1.02f,
                    last?.60f:.30f,WEDGE_H+rise*i);
                if(prev!=null)join(prev,summit,kind==BRIDGE?.68f:.83f);
                prev=summit;
            }
        }
        void design(){
            if(kind==0)return;
            if(kind==TRAIN){
                wagon=block(WAGON,0,1.11f,.84f,.83f,.024f);
                summit=block(LEDGE,0,-2.27f,1.45f,.97f,.934f);
            }else if(kind==SPRING){
                board=block(BOARD,0,.29f,.95f,2.76f,.012f);
                summit=block(LEDGE,0,-1.68f,1.57f,1.18f,1.04f);
            }else if(kind==CLOSET){
                Surface first=block(BOX,-.60f,1.16f,1.00f,.33f,WEDGE_H);
                Surface mid=block(BOX,-.60f,-.72f,.98f,.30f,1.23f);
                join(first,mid,.87f);
                summit=block(CABINET,0,-3.05f,3.41f,1.20f,2.06f);
                join(mid,summit,.87f);
            }else if(kind==RAMP){
                surfaces.add(new Surface(INCLINE,-.36f*flip,.45f,.76f,2.48f,.005f,.51f));
                Surface landing=block(BOX,-.36f,-1.00f,.80f,.42f,.515f);
                summit=block(LEDGE,-.27f,-2.27f,1.16f,.74f,.78f);
                join(landing,summit,.76f);
            }else if(kind==BRIDGE){
                flight(id>=14?5:4,.31f,.85f,-2.30f,id>=14?.14f:.19f);
            }else if(id==0){
                flight(2,.39f,-.32f,-1.61f,.23f);
            }else {
                flight(id<14?3:4,-.31f,.82f,id<14?-1.94f:-2.24f,.20f);
            }
        }
    }
    final Area[] areas=new Area[28];
    final ArrayList<Piece> pieces=new ArrayList<Piece>();
    final Piece[] locks=new Piece[28], passage=new Piece[4], seal=new Piece[4];
    // Local objects share their motif with a destination socket. Later wings mix several materials.
    private static final String[] LOCAL={
        "Мяч Барни","Ступица паровоза","Чугунный утюг","Глобус","Бочонок специй","Валик шарманки","",
        "Апельсин","Груз пресса","Зелёная семечка","Печать","Пробка ванны","Зубчатый привод","",
        "Охра","Шпулька","Привод ленты","Свинцовый груз","Медбол","Чайница","",
        "Балласт","Храповик","Бобина","Малый Сатурн","Тубус","Шарик замка",""
    };
    private static final int[] FIRST={0,2,5,6,3,1,0, 0,5,3,4,6,2,0, 2,1,2,5,0,3,0, 5,2,6,6,3,7,0};
    private static final String[] EXPORT={
        "Медный барабан","Камертон","Аквамарин","Латунный вал","Мраморный шар","Алый буй","",
        "Сердечник","Изумруд","Лазурит","Часовая ось","Кварц","Лакированный мяч","",
        "Бронзовый ролик","Капля смолы","Бирюза","Корона","Лунный камень","Рубиновый шар","",
        "Сердце механизма","Нефрит","Сапфир","Солнечное колесо","Перламутр","",""
    };
    Piece add(int from,int to,int kind,String name,float x,float height,float z,float dx,float dz,int door){
        Piece p=new Piece(pieces.size(),from,to,kind,name,x,height,z,dx,dz,door);
        pieces.add(p);areas[to].sockets.add(p);
        if(door>=0)locks[door]=p;
        return p;
    }
    private static int localKind(Area a,int k,int export){
        // Leave the two inter-room pieces and the outbound key visually distinctive.
        while(k==export||(a.id%7<4&&(k==VIOLET||k==CYAN))||used(a,k))k=(k+1)%8;
        return k;
    }
    private static boolean used(Area a,int k){
        for(Piece p:a.sockets)if(p.kind==k)return true;
        return false;
    }
    House(){
        for(int i=0;i<28;i++){areas[i]=new Area(i);areas[i].design();}
        for(int wing=0;wing<4;wing++){
            int base=wing*7,hall=base+6;
            for(int slot=0;slot<6;slot++){
                int i=base+slot;
                Area a=areas[i];int f=a.flip;
                int color=slot==0?(i==21?RED:CORAL):slot==2?CYAN:slot==1?LIME:slot==3?SUN:slot==4?SNOW:RED;
                float lane=-1.40f*f;
                if(i==0)a.drive=add(i,i,RED,LOCAL[i],0,0,1.76f,-1.20f,-.83f,-1);
                else {
                    boolean reverse=(i%3==0);
                    a.drive=add(i,i,FIRST[i],LOCAL[i],lane,0,reverse?-1.95f:1.38f,
                            lane,reverse?1.32f:-1.68f,-1);
                }
                if(slot!=1&&slot!=3){
                    int k=localKind(a,(FIRST[i]+3+wing)%8,color);
                    add(i,i,k,SIGNS[k]+" · "+COLORS_RU[k],1.43f*f,0,-1.27f,1.43f*f,1.42f,-1);
                }
                if(wing>=1&&i!=26&&a.kind!=TRAIN){
                    int k=localKind(a,wing==1?SNOW:wing==2?RED:VIOLET,color);
                    add(i,i,k,"Тайник · "+SIGNS[k],-1.12f,0,-3.02f,1.03f,-3.02f,-1);
                }
                if(i==26)continue;
                int door=slot==0?base+1:slot==2?base+3:slot==1?base+4:slot==3?base+5:-1;
                float dx=door>=0?side(door)*1.98f:slot==4?-.82f:.82f;
                float dz=door>=0?doorZ(door)+1.10f:-9.19f;
                Surface top=a.summit;
                a.export=add(i,hall,color,EXPORT[i],top.x,top.h,top.z-.10f,dx,dz,door);
                if(slot==4)passage[wing]=a.export;
                if(slot==5)seal[wing]=a.export;
            }
            // A second circuit brings components from another room, through both thresholds.
            int src=base+2, dst=base+1;
            int f=areas[src].flip;
            add(src,dst,VIOLET,"Аметист "+(wing+1),1.42f*f,0,.18f,1.39f*areas[dst].flip,.94f,-1);
            src=base;dst=base+3;
            add(src,dst,CYAN,"Челнок "+(wing+1),-1.55f*areas[src].flip,0,.14f,1.43f*areas[dst].flip,-.83f,-1);
            if(wing>0){
                int prev=hall-7;
                add(prev,hall,INDIGO,"Компас "+(wing+1),-1.57f,0,-8.48f,1.35f,8.73f,-1);
            }
        }
        // Append to preserve the original piece order in H2 checkpoints.
        for(Area a:areas)if(a.kind==STAIR||a.kind==BRIDGE||a.kind==CLOSET){
            Surface first=a.surfaces.get(0);
            float sx=1.40f*a.flip*(a.id%7==2?-1:1);
            float tz=first.z+first.d*.5f+WEDGE_D*.5f;
            a.pad=new Piece(pieces.size(),a.id,a.id,PAD,"Пандус",sx,0,0,first.x,tz,-1);
            a.surfaces.add(new Surface(WEDGE,first.x,tz,WEDGE_W,WEDGE_D,0,WEDGE_H));
            pieces.add(a.pad);
        }
    }
    boolean complete(int i){
        Area a=areas[i];
        return a.kind!=0&&a.ready()&&(a.export==null||a.export.placed);
    }
    boolean exitReady(int wing){
        if(wing==3)return false;
        for(int j=0;j<6;j++)if(!complete(wing*7+j))return false;
        for(Piece p:areas[wing*7+6].sockets)if(!p.placed)return false;
        return true;
    }
    boolean unlocked(int id){
        if(id<0||id>=28)return false;
        if(hallId(id))return id==6||exitReady(id/7-1);
        if(id==26){
            for(int i=21;i<26;i++)if(!complete(i))return false;
            for(Piece p:areas[27].sockets)if(!p.placed)return false;
        }
        return locks[id]==null||locks[id].placed;
    }
    // Direct routes only. A foreign object cannot be marooned behind an unrelated door.
    boolean canCross(Piece p,int to){
        if(to<0||!unlocked(to))return false;
        if(p.dest==p.origin)return false;
        return to==p.dest||to==p.origin||to==hall(p.origin);
    }
}
