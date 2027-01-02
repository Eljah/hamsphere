package io.github.eljah.hamsphere;

import static java.lang.Math.*;
import static io.github.eljah.hamsphere.House.*;

/** Fixed-step translational rigid bodies. All support heights are shared with the models. */
final class Physics {
    static final float G=9.81f;
    private Physics(){}
    static void carriage(Area a,float dt){
        if(a.board!=null&&a.powered())
            a.board.delta=min(a.summit.h-a.board.h,a.board.delta+.38f*dt);
        if(a.wagon==null)return;
        Surface w=a.wagon;
        w.oldZ=w.z;w.oldH=w.h;
        if(a.powered())a.travel=(a.travel+dt)%10;
        float u=a.travel<2?0:a.travel<5?(a.travel-2)/3:a.travel<7?1:(10-a.travel)/3;
        u=u*u*(3-2*u); w.z=1.11f-2.48f*u;w.h=.024f+.91f*u;
    }
    static void integrate(Body p,Area a,float dt,boolean braking){
        boolean player=p instanceof Quest;
        boolean grounded=p.ground;
        if(grounded&&p.support>=0){
            Surface s=a.surfaces.get(p.support);
            p.z+=s.z-s.oldZ;p.y+=s.h-s.oldH;
            if(s.delta>0&&!braking){
                float k=s.delta/s.d;
                // Contact with the shell gives traction while climbing, then gravity takes over.
                float slip=player&&p.vz<0&&((Quest)p).pushing()?.30f:1;
                p.vz+=G*(5f/7)*k/(1+k*k)*dt*slip;
            }
        }
        if(grounded){
            float f=max(0,1-(braking?16:p.drag)*dt);
            p.vx*=f;p.vz*=f;
            if((braking||p.support<0||a.surfaces.get(p.support).delta==0)&&abs(p.vx)+abs(p.vz)<.019f)p.vx=p.vz=0;
        }
        float oldY=p.y-p.r;
        p.x+=p.vx*dt;p.z+=p.vz*dt;
        p.vy-=G*dt;p.y+=p.vy*dt;
        float floor=0;
        int support=-1;
        for(int i=0;i<a.surfaces.size();i++){
            Surface s=a.surfaces.get(i);
            if(!a.active(s)||!s.on(p.x,p.z,extentZ(p)))continue;
            float top=s.top(p.z);
            if(oldY+.032f<top) {
                if(wall(p,a,s,oldY))solid(p,s.x,s.z,s.w,s.d);
            }else if(s.on(p.x,p.z,p.r*.23f)&&top>floor){
                support=i;floor=top;
            }
        }
        for(float[] b:a.obstacles){
            float top=b.length>4?b[4]:2.8f;
            if(oldY+.032f<top)solid(p,b[0],b[1],b[2],b[3]);
            else if(top>floor&&abs(p.x-b[0])<b[2]*.5f+p.r*.23f&&abs(p.z-b[1])<b[3]*.5f+p.r*.23f){
                floor=top;support=-1;
            }
        }
        p.ground=false;p.support=-1;
        if(p.vy<=0&&p.y-p.r<=floor+(grounded?.024f:.001f)){
            p.y=p.r+floor;
            if(p.vy< -1.1f&&!player&&p.bounce>.1f){
                p.vy=-p.vy*p.bounce;
            }else{
                if(!grounded&&p.vy< -1.6f&&player){p.vx*=.19f;p.vz*=.19f;}
                p.vy=0;p.ground=true;p.support=support;
            }
        }
        if(!player&&grounded&&!wedge(p)){
            float speed=(float)sqrt(p.vx*p.vx+p.vz*p.vz);
            if(speed>.03f){p.axis=(float)atan2(p.vx,-p.vz);p.roll-=speed*dt/p.r;}
        }
    }
    private static boolean wedge(Body p){return p instanceof Piece&&((Piece)p).kind==PAD;}
    static float extentZ(Body p){return wedge(p)?WEDGE_D*.5f:p.r;}
    // Do not block the ball's leading rim against a landing while its centre
    // is still on the adjoining slope. Side faces remain solid.
    static boolean wall(Body p,Area a,Surface s,float base){
        if(s.type==WAGON||!a.active(s)||base+.032f>=s.top(p.z))return false;
        float edge=s.z+s.d*.5f;
        if(p.z>=edge-.035f&&p.z<=edge+p.r+.002f)
            for(Surface ramp:a.surfaces)
                if(ramp.delta>0&&a.active(ramp)&&abs(ramp.z-ramp.d*.5f-edge)<.002f&&
                   abs(ramp.h+ramp.delta-s.h)<.002f&&ramp.on(p.x,p.z,.035f)&&base+.033f>=ramp.top(p.z))
                    return false;
        return true;
    }
    static void solid(Body p,float cx,float cz,float w,float d){
        float dx=p.x-cx,dz=p.z-cz;
        float px=w*.5f+p.r-abs(dx),pz=d*.5f+extentZ(p)-abs(dz);
        if(px<=0||pz<=0)return;
        if(px<pz){p.x+=dx<0?-px:px;if(p.vx*dx<0)p.vx*=-p.bounce;}
        else{p.z+=dz<0?-pz:pz;if(p.vz*dz<0)p.vz*=-p.bounce;}
    }
    /** Equal and opposite impulses, with the socket acting as a fixed support after engagement. */
    static void contact(Body a,Piece b){
        float dy=b.y-a.y,dx=b.x-a.x,dz=b.z-a.z,sum=a.r+b.r;
        // Loose wedges slide as rectangular crates. Docked wedges are sloping surfaces.
        Piece pad=b.kind==PAD?b:a instanceof Piece&&((Piece)a).kind==PAD?(Piece)a:null;
        if(pad!=null){
            Body other=pad==b?a:b;
            if(pad.placed||other.y-other.r>=WEDGE_H)return;
            sum=other.r;dy=0;
            dx=signum(dx)*max(0,abs(dx)-WEDGE_W*.5f);
            dz=signum(dz)*max(0,abs(dz)-WEDGE_D*.5f);
        }
        if(abs(dy)>=sum||abs(dx)>=sum||abs(dz)>=sum)return;
        float d2=dx*dx+dz*dz,projected=sum*sum-dy*dy;
        if(d2>=projected)return;
        float d=(float)sqrt(d2),nx=d<.0001f?1:dx/d,nz=d<.0001f?0:dz/d;
        float overlap=(float)sqrt(projected)-d;
        float ia=a instanceof Piece&&((Piece)a).placed?0:1/a.mass;
        float ib=b.placed?0:1/b.mass;
        if(ia+ib<.0001f)return;
        float separate=overlap/(ia+ib);
        a.x-=nx*separate*ia;a.z-=nz*separate*ia;
        b.x+=nx*separate*ib;b.z+=nz*separate*ib;
        float relative=(a.vx-b.vx)*nx+(a.vz-b.vz)*nz;
        if(relative<=0)return;
        float impulse=(1+min(a.bounce,b.bounce))*relative/(ia+ib);
        a.vx-=nx*impulse*ia;a.vz-=nz*impulse*ia;
        b.vx+=nx*impulse*ib;b.vz+=nz*impulse*ib;
        // Rubber shell drags the pushed object tangentially. A glancing blow still deflects it.
        float tangent=(a.vz-b.vz)*nx-(a.vx-b.vx)*nz;
        float friction=max(-impulse*.6f,min(impulse*.6f,tangent*.83f/(ia+ib)));
        a.vx+=nz*friction*ia;a.vz-=nx*friction*ia;
        b.vx-=nz*friction*ib;b.vz+=nx*friction*ib;
    }
    static void bounds(Body b,boolean hall){
        float limitX=(hall?2.54f:3.16f)-b.r,limitZ=(hall?9.94f:3.66f)-extentZ(b);
        if(abs(b.x)>limitX){
            if(b.x*b.vx>0)b.vx*=-max(.22f,b.bounce);
            b.x=b.x<0?-limitX:limitX;
        }
        if(abs(b.z)>limitZ){
            if(b.z*b.vz>0)b.vz*=-max(.22f,b.bounce);
            b.z=b.z<0?-limitZ:limitZ;
        }
    }
    /** A body must actually cross the threshold, so visiting a socket or looking at a door never teleports it. */
    static int portal(Body p,int room){
        float gate=.61f-p.r;
        if(p.y+p.r>2.16f)return -1;
        if(!hallId(room))return p.z>=3.65f-p.r&&abs(p.x)<gate&&p.vz>.012f?hall(room):-1;
        if(abs(p.x)>=2.53f-p.r&&p.vx*p.x>.01f){
            int j=p.z>3.3f?0:p.z> -3.3f?2:4;
            int slot=room-6+j+(p.x>0?1:0);
            if(abs(p.z-doorZ(slot))<gate)return slot;
        }
        if(abs(p.x)<gate){
            if(p.z<=-9.93f+p.r&&p.vz<-.012f)return room+7;
            if(p.z>=9.93f-p.r&&p.vz>.012f)return room-7;
        }
        return -1;
    }
    static boolean approaching(Body p,int from,int to){
        float gate=.61f-p.r;
        if(!hallId(from))return p.vz>.03f&&abs(p.x)<gate&&p.z>3.12f;
        if(!hallId(to))return p.vx*side(to)>.03f&&abs(p.z-doorZ(to))<gate&&p.x*side(to)>2;
        int direction=to>from?-1:1;
        return p.vz*direction>.03f&&abs(p.x)<gate&&p.z*direction>9.40f;
    }
    static float transfer(Body p,int from,int to){
        float angle=0;boolean player=p instanceof Quest;
        float t=player?.27f:.63f;
        if(hallId(to)&&hallId(from)){
            p.z=from<to?10-t:-10+t;
        }else if(hallId(to)){
            int side=side(from);
            p.z=doorZ(from)+side*p.x;
            p.x=side*(2.60f-t);
            angle=side*(float)PI*.5f;
        }else{
            int side=side(to);
            p.x=side*(p.z-doorZ(to));
            p.z=3.75f-t;
            angle=-side*(float)PI*.5f;
        }
        float cs=(float)cos(angle),sn=(float)sin(angle);
        float old=p.vx;
        p.vx=(old*cs-p.vz*sn)*.56f;p.vz=(old*sn+p.vz*cs)*.56f;
        p.y=p.r;p.vy=0;p.ground=true;p.support=-1;
        return angle;
    }
}
