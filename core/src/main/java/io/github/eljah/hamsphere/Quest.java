package io.github.eljah.hamsphere;

import static io.github.eljah.hamsphere.House.*;
import static java.lang.Math.*;

/** One persistent physical world, simulated at 120 Hz on both targets. */
public final class Quest extends House.Body {
    public static final float R=.145f, STEP=1f/120;
    public static final String[] ROOMS=NAMES;
    public static final String[] WINGS={"Парадное крыло","Садовое крыло","Крыло мастеров","Мансарда"};
    public static final int TAP=1,FOUND=2,THUD=3,OPEN=4,LEFT=5,RIGHT=6,FAIL=7;
    public int room,strokes,jumps,cleared,misses,sound,plate=-1;
    public float yaw,look,spin,bank,turns,sideTurns,clock,gripL,gripR,wheelL,wheelR;
    public float toyX,toyZ,petX,petY,petZ,petYaw,petSpeed,flash,messageTime,alert;
    public boolean won,free,brake,rolling=true,journal;
    public String message="",objective="",clue="",detail="",nearby="";
    public boolean holding;
    Piece held;
    private boolean gripping,blockedGrip;
    House house;
    Area area;
    final Dangers danger=new Dangers();
    final boolean[] known=new boolean[28];
    final Piece[] active=new Piece[32];
    int count;
    private float since,remaining,infoTime,doorTime,backX,backZ,backYaw;
    private int last;
    boolean dirty,falling,leftSummit;
    public Quest(){super(R,1.4f,.135f,1.27f);newGame();}
    public void newGame(){
        grip(false);house=new House();jumps=strokes=misses=cleared=0;
        free=won=falling=journal=false;r=R;drag=1.27f;clock=remaining=0;
        for(int i=0;i<known.length;i++)known[i]=false;
        load(0);
    }
    /** Room entry and checkpoint restoration. Never used to award a puzzle solution. */
    void load(int id){
        grip(false);backX=0;backZ=hallId(id)?9.42f:3.10f;backYaw=0;
        enter(id);spawn();
    }
    void enter(int id){
        room=id;area=house.areas[id];area.visited=true;plate=-1;
        flash=.22f;since=2;last=-1;spin=bank=gripL=gripR=look=0;
        messageTime=0;doorTime=0;infoTime=0;dirty=true;
        brake=false;reindex();danger.enter(this);refresh();
    }
    void reindex(){
        count=0;
        for(Piece p:house.pieces)if(p.room==room)active[count++]=p;
    }
    void spawn(){
        releaseGrip();
        at(backX,0,backZ);yaw=backYaw;look=spin=bank=turns=sideTurns=0;
        falling=leftSummit=false;since=1;last=-1;plate=-1;doorTime=0;
        danger.enter(this);flash=.32f;infoTime=0;
    }
    void say(String text,int fx){message=text;messageTime=2.9f;sound=fx;}
    public void grip(boolean down){
        gripping=down;
        if(!down){blockedGrip=false;releaseGrip();}
    }
    void releaseGrip(){
        if(held==null)return;
        // Drop with the ball's translational speed, never the arm's tangential speed.
        if(!held.placed){held.vx=vx;held.vz=vz;}
        held=null;holding=false;blockedGrip=gripping;infoTime=0;dirty=true;
    }
    private void acquire(){
        if(held!=null||!gripping||blockedGrip||free||!ground||danger.inRecoil())return;
        float best=.235f,sn=(float)sin(yaw),cs=(float)cos(yaw);
        for(int i=0;i<count;i++){
            Piece p=active[i];
            if(p.placed||!p.ground||abs((p.y-p.r)-(y-r))>.135f)continue;
            if(p.kind==PAD&&y-r>=Physics.DECK-.001f)continue;
            float d=distance(p.x,p.z),gap=d-r-p.r;
            if(gap>best||(p.x-x)*sn-(p.z-z)*cs<.35f*d)continue;
            best=gap;held=p;
        }
        if(held!=null){holding=true;infoTime=0;}
    }
    private void guide(float dt){
        if(held==null)return;
        Piece p=held;
        if(!ground||p.placed||distance(p.x,p.z)>r+p.r+.34f||abs((p.y-p.r)-(y-r))>.22f){
            releaseGrip();return;
        }
        // Sweep an arc around the ball, even on a snap turn. Normal collision
        // resolution still handles the walls, other cargo and installed locks.
        float angle=(float)atan2(p.x-x,z-p.z),limit=8*dt;
        angle+=max(-limit,min(limit,wrap(yaw-angle)));
        float reach=r+p.r+.018f;
        float dx=x+reach*(float)sin(angle)-p.x,dz=z-reach*(float)cos(angle)-p.z;
        float scale=1/max(dt,(float)sqrt(dx*dx+dz*dz)/3.8f);
        p.vx=dx*scale;p.vz=dz*scale;
    }
    public void reset(){
        if(won){newGame();return;}
        releaseGrip();journal=false;
        for(Piece p:house.pieces)if(!p.placed&&p.room==room)p.restore();
        reindex();spawn();dirty=true;refresh();say("Свободные грузы вернулись на исходные места",THUD);
    }
    public float radius(){return r;}
    public float distance(float a,float b){return dist(x,z,a,b);}
    static float wrap(float a){return (float)atan2(sin(a),cos(a));}
    public void paw(int hand){
        if(won||journal)return;
        if(hand==0)gripL=1;else gripR=1;
        if(!ground||since<.075f)return;
        strokes++;
        float p=(last!=hand?.76f:.47f)*(free?1.26f:1);
        if(held!=null)p*=mass/(mass+.55f*held.mass);
        float grip=abs(vx)+abs(vz)>.08f?.72f:1;
        vx=grip*vx+p*(float)sin(yaw);vz=grip*vz-p*(float)cos(yaw);
        since=0;last=hand;sound=TAP;
    }
    /** A completed orbit is the only launch command. An unpowered board behaves like plain wood. */
    public boolean vault(){
        if(won||journal||!ground||free)return false;
        releaseGrip();
        boolean launch=support==Physics.TRAMPOLINE&&area.pad!=null&&area.pad.placed&&distance(area.pad.x,area.pad.z)<=.28f;
        boolean boost=support>=0&&area.surfaces.get(support).type==BOARD&&area.powered();
        float speed=launch?1.62f:boost?2.39f:1.92f+.40f*min(1,(float)sqrt(vx*vx+vz*vz));
        vx=speed*(float)sin(yaw);vz=-speed*(float)cos(yaw);
        vy=launch?4.06f:boost?5.15f:2.96f;ground=false;support=-1;
        jumps++;gripL=gripR=1;danger.noise=1.23f;sound=launch||boost?OPEN:THUD;since=0;
        return true;
    }
    public void book(){
        if(won){newGame();return;}
        grip(false);journal=!journal;brake=false;refresh();
    }
    public void advance(float dt){
        if(won||journal)return;
        remaining+=min(.125f,max(0,dt));
        while(remaining>=STEP&&!won){remaining-=STEP;step(STEP);}
        if(infoTime<=0){refresh();infoTime=.14f;}
    }
    private void transport(Piece p,int to){
        int from=p.room;
        Physics.transfer(p,from,to);p.room=to;dirty=true;
        say(p.name+" · "+ROOMS[to],OPEN);
    }
    private void cross(int to){
        if(held!=null&&held.room!=to)releaseGrip();
        int from=room;
        yaw=wrap(yaw+Physics.transfer(this,room,to));
        backX=x;backZ=z;
        backYaw=hallId(to)?hallId(from)?(to>from?0:(float)PI):side(from)>0?-(float)PI/2:(float)PI/2:0;
        enter(to);sound=OPEN;
    }
    private int moveObjects(float h){
        guide(h);
        int together=-1;
        for(int i=0;i<count;i++){
            Piece p=active[i];
            if(!p.placed)Physics.integrate(p,area,h,false);
        }
        for(int rep=0;rep<4;rep++){
            for(int i=0;i<count;i++){
                Piece p=active[i];Physics.contact(this,p);
                for(int j=i+1;j<count;j++)Physics.contact(p,active[j]);
                if(!p.placed)separate(p);
            }
            separate(this);
        }
        for(int i=count-1;i>=0;i--){
            Piece p=active[i];
            if(p.placed)continue;
            if(p.dest==room&&p.ground&&p.y<p.r+.06f&&dist(p.x,p.z,p.tx,p.tz)<(p.kind==PAD?.265f:.203f)){
                p.seat();if(p==held)releaseGrip();dirty=true;infoTime=0;
                say(p.kind==PAD?"Трамплин закреплён! Сделай круг лапами на его середине":p.name+(p.door>=0?" открывает дверь · "+ROOMS[p.door]:" на месте"),FOUND);
                continue;
            }
            int next=Physics.portal(p,room);
            if(next>=0&&next<28&&house.canCross(p,next)){
                // Only cross together if the player is also moving through the
                // same doorway. Merely turning the held cargo cannot change rooms.
                if(p!=held||Physics.approaching(this,room,next)){
                    if(p==held)together=next;
                    transport(p,next);active[i]=active[--count];continue;
                }
            }
            Physics.bounds(p,hallId(room));
        }
        return together;
    }
    private void separate(Body b){
        for(float[] wall:area.obstacles)
            if(b.y-b.r+.033f<(wall.length>4?wall[4]:2.8f))Physics.solid(b,wall[0],wall[1],wall[2],wall[3]);
        for(Surface s:area.surfaces)if(s.type!=WAGON&&s.on(b.x,b.z,b.r)&&s.top(b.z)>b.y-b.r+.033f)
            Physics.solid(b,s.x,s.z,s.w,s.d);
    }
    private void keypads(){
        if(area.tuned())return;
        int k=-1;
        if(ground&&y<r+.06f){
            for(int i=0;i<3;i++)if(distance(area.keyX[i],area.keyZ[i])<.194f){k=i;break;}
        }
        if(k>=0&&plate!=k){
            if(!known[room]){
                say("Нет шифра. Загляни в журнал",FAIL);
            }else if(area.code.charAt(area.notes)-'0'==k){
                area.notes++;sound=k==0?LEFT:k==1?RIGHT:FOUND;dirty=true;
                if(area.tuned())say("Музыкальный замок открыт",OPEN);
            }else{
                area.notes=0;say("Неверный ритм. Начни сначала",FAIL);
            }
            infoTime=0;
        }
        plate=k;
    }
    private void step(float h){
        clock+=h;since+=h;infoTime-=h;messageTime=max(0,messageTime-h);flash=max(0,flash-h*1.6f);
        gripL=max(0,gripL-h*3.75f);gripR=max(0,gripR-h*3.75f);
        float oldX=x,oldZ=z,oldY=y;
        Physics.carriage(area,h);
        acquire();
        boolean stopping=brake||(gripping&&held==null&&!blockedGrip);
        Physics.integrate(this,area,h,stopping);
        int together=moveObjects(h);
        if(together>=0){cross(together);return;}
        if(!free&&!danger.inRecoil()){
            int next=Physics.portal(this,room);
            if(next>=0&&next<28){
                if(house.unlocked(next)){cross(next);return;}
                if(doorTime<=0){say(reason(next),FAIL);doorTime=1.3f;}
            }
        }
        doorTime=max(0,doorTime-h);
        Physics.bounds(this,hallId(room));
        float dx=x-oldX,dz=z-oldZ,cs=(float)cos(yaw),sn=(float)sin(yaw);
        float a=(dx*sn-dz*cs)/R,b=(dx*cs+dz*sn)/R;
        if(!free&&ground){turns+=a;sideTurns+=b;}
        boolean downslope=support>=0&&area.surfaces.get(support).type==INCLINE&&vz>.13f;
        boolean tumble=rolling&&!free&&!stopping&&since>.30f&&ground&&
                (downslope||vx*vx+vz*vz>1.37f);
        if(tumble){spin=wrap(spin+a);bank=wrap(bank-b);}
        else {spin*=1-h*9;bank*=1-h*9;}
        keypads();
        if(!hallId(room)){
            if(!area.reached&&(area.pad==null||area.pad.placed)&&ground&&support>=0&&area.surfaces.get(support)==area.summit){
                area.reached=true;dirty=true;infoTime=0;say(room==26?"На шкафу!":"Верхняя площадка пройдена",FOUND);
            }
            if(room==26){
                if(ground)leftSummit=support>=0&&area.surfaces.get(support)==area.summit;
                if(!free&&area.ready()&&leftSummit&&!ground&&vy<0&&oldY>=2.04f+R)falling=true;
                if(falling&&ground){
                    falling=false;
                    if(y<R+.066f){
                        free=true;r=.045f;y=r;flash=.76f;dirty=true;drag=1.56f;
                        backX=x;backZ=z;backYaw=(float)atan2(-1.25f-x,z-3.58f);yaw=backYaw;look=0;
                        danger.grace=1.6f;say("Скорлупа лопнула! Беги в норку",THUD);
                    }
                }
                if(free&&!danger.inRecoil()&&distance(-1.25f,3.58f)<.205f&&ground){won=dirty=true;sound=OPEN;refresh();return;}
            }
        }
        danger.tick(this,area,h);
    }
    public int status(int i){
        if(i<0||i>=28||!house.unlocked(i)||!house.unlocked(hall(i)))return 0;
        if(i==26)return won?2:1;
        return house.complete(i)?2:1;
    }
    public String reason(int i){return Journal.reason(this,i);}
    public String contents(int i){return Journal.contents(this,i);}
    void refresh(){
        cleared=won?1:0;
        for(int i=0;i<26;i++)if(house.complete(i))cleared++;
        Journal.update(this);
        if(held!=null)nearby="В захвате · "+held.name+" → "+Journal.destination(held);
        else if(support==Physics.TRAMPOLINE)nearby=distance(area.pad.x,area.pad.z)<=.28f?
                "Трамплин · круг лапами по направлению стрелки":"Подкатись к центру трамплина";
    }
    String save(){
        // A checkpoint stores physical locations as well as solved latches, so backtracking is meaningful.
        StringBuilder out=new StringBuilder("H3");
        out.append(',').append(room).append(',').append(clock).append(',').append(strokes).append(',').append(jumps)
            .append(',').append(misses).append(',').append(free?1:0).append(',').append(won?1:0)
            .append(',').append(backX).append(',').append(backZ).append(',').append(backYaw);
        for(Area a:house.areas){
            int flags=(a.reached?1:0)|(a.visited?2:0)|(known[a.id]?4:0)|(a.notes<<3);
            out.append(',').append(flags);
        }
        for(Piece p:house.pieces){
            out.append(',').append(p.placed?-1:p.room);
            if(!p.placed)out.append(',').append(p.x).append(',').append(p.y).append(',').append(p.z);
        }
        return out.toString();
    }
    boolean restore(String encoded){
        if(encoded==null)return false;
        boolean legacy=encoded.startsWith("H2,");
        if(!legacy&&!encoded.startsWith("H3,"))return false;
        grip(false);
        try{
            String[] t=encoded.split(",");int n=1;
            int id=Integer.parseInt(t[n++]);clock=Float.parseFloat(t[n++]);strokes=Integer.parseInt(t[n++]);
            jumps=Integer.parseInt(t[n++]);misses=Integer.parseInt(t[n++]);free="1".equals(t[n++]);won="1".equals(t[n++]);
            r=free?.045f:R;drag=free?1.56f:1.27f;
            backX=Float.parseFloat(t[n++]);backZ=Float.parseFloat(t[n++]);backYaw=Float.parseFloat(t[n++]);
            for(Area a:house.areas){
                int v=Integer.parseInt(t[n++]);
                a.reached=(v&1)!=0;a.visited=(v&2)!=0;known[a.id]=(v&4)!=0;a.notes=min(a.code.length(),v>>3);
            }
            for(Piece p:house.pieces){
                if(legacy&&p.kind==PAD){
                    if(house.areas[p.origin].reached)p.seat();else p.restore();
                    continue;
                }
                int location=Integer.parseInt(t[n++]);if(location<0){p.seat();continue;}
                p.restore();p.room=location;
                p.x=Float.parseFloat(t[n++]);p.y=Float.parseFloat(t[n++]);p.z=Float.parseFloat(t[n++]);
                // Raised ledges would otherwise bury a key saved on its old shelf.
                if(legacy&&location==p.origin&&house.areas[location].pad!=null&&p.startY>0&&p.y>p.r+.1f)p.restore();
                if(location>=28||!(abs(p.x)<3.5f&&abs(p.z)<10.1f&&p.y>=0&&p.y<3.5f))throw new IllegalArgumentException();
            }
            if(n!=t.length||!(abs(backX)<3.4f&&abs(backZ)<10.2f))throw new IllegalArgumentException();
            enter(id);spawn();return true;
        }catch(RuntimeException corrupt){newGame();return false;}
    }
}
