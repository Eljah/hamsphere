package io.github.eljah.hamsphere;

import static java.lang.Math.*;
import static io.github.eljah.hamsphere.House.*;

/** A hunter follows sound and sight. He can catch the hamster but never supply an impulse. */
final class Dangers {
    static final int DOG=0,RABBIT=1,PARROT=2,CAT=3;
    int animal;
    float grace,targetX,targetZ,noise,search,swipe;
    int waypoint;
    void enter(Quest s){
        boolean hall=hallId(s.room);
        animal=hall||s.room==26||s.room>6&&(s.room%7==3||s.room%7==4)||s.room==23?CAT:
               s.room%7==0?DOG:s.room%7==1||s.room%7==4?RABBIT:PARROT;
        s.petX=hall?0:animal==CAT?1.51f:-1.04f;
        s.petZ=hall?-4.45f:animal==CAT?-1.01f:2.20f;
        s.petY=0;s.petYaw=0;s.petSpeed=0;s.alert=0;
        grace=hall?3.7f:3.1f;search=noise=swipe=0;waypoint=0;
    }
    private static boolean clear(Area a,float ax,float az,float bx,float bz){
        for(int i=1;i<=9;i++){
            float u=i*.1f,x=ax+(bx-ax)*u,z=az+(bz-az)*u;
            for(Surface surface:a.surfaces)if(surface.on(x,z,.00f)&&surface.top(z)>.27f)return false;
        }
        return true;
    }
    private boolean space(Area a,float x,float z){
        if(abs(x)>(a.kind==0?2.12f:1.84f)||abs(z)>(a.kind==0?9.53f:3.32f))return false;
        for(Surface s:a.surfaces)if(s.on(x,z,.085f)&&s.top(z)>.16f)return false;
        return true;
    }
    private void walk(Quest s,Area a,float tx,float tz,float velocity,float dt){
        float dx=tx-s.petX,dz=tz-s.petZ;
        s.petYaw=(float)atan2(dx,dz);
        float ds=velocity*dt;
        s.petSpeed=0;
        if(dx*dx+dz*dz<.002f)return;
        for(int i=0;i<7;i++){
            float theta=s.petYaw+((i+1)/2)*(i%2==0?.61f:-.61f);
            float x=s.petX+ds*(float)sin(theta),z=s.petZ+ds*(float)cos(theta);
            if(space(a,x,z)){s.petX=x;s.petZ=z;s.petYaw=theta;s.petSpeed=min(1,velocity*1.5f);return;}
        }
    }
    void tick(Quest s,Area a,float dt){
        float d=s.distance(s.petX,s.petZ);
        if(animal!=CAT){
            float u=s.clock*.74f+s.room;
            if(animal==PARROT){
                // Kesha circles a still-unread music box, then resumes a wider orbit.
                float cx=0,cz=-.26f,r=1.34f;
                for(int i=0;i<28;i++)if(riddleSource(i)==s.room&&!s.known[i]){
                    cx=riddleX(i);cz=-2.87f;r=.34f;break;
                }
                s.petX=cx+(float)cos(u)*r;s.petZ=cz+(float)sin(u)*r;
                s.petY=(r<1?.95f:1.44f)+.22f*(float)sin(1.9f*u);s.petYaw=-u;
            }else if(animal==RABBIT){
                // A second, smaller jumper demonstrates the take-off line without moving a piece.
                Surface first=a.surfaces.get(0);
                float progress=(1-(float)cos(u*1.38f))*.5f;
                s.petX=first.x+.25f*a.flip;
                s.petZ=first.z+1.06f*(1-progress);
                s.petY=progress*first.h+1.92f*progress*(1-progress);
                s.petSpeed=1;s.petYaw=sin(u*1.38f)>0?(float)PI:0;
            }else{
                float tx=(float)cos(u)*1.45f,tz=2.17f+.45f*(float)sin(u);
                for(int i=0;i<s.count;i++){
                    Piece p=s.active[i];
                    if(p.placed||p.dest==a.id||hallId(p.dest))continue;
                    tx=p.x;tz=p.z+.37f;break;
                }
                if(d<.74f){tx=s.petX>s.x?1.74f:-1.74f;tz=1.58f;}
                walk(s,a,tx,tz,d<.74f?1.05f:.55f,dt);
            }
            return;
        }
        boolean hall=a.kind==0;
        grace=max(0,grace-dt);noise=max(0,noise-dt);search=max(0,search-dt);swipe=max(0,swipe-3*dt);
        float angle=(float)atan2(s.x-s.petX,s.z-s.petZ);
        boolean heard=d<(noise>0?3.55f:abs(s.vx)+abs(s.vz)>1.16f?2.22f:.68f);
        boolean seen=d<(hall?3.6f:2.31f)&&cos(angle-s.petYaw)>.35f&&clear(a,s.x,s.z,s.petX,s.petZ);
        boolean safe=s.y-s.r>.47f;
        if(grace==0&&!safe&&(heard||seen||s.free)){
            targetX=s.x;targetZ=s.z;search=2.25f;
        }
        s.alert=grace>0?0:search>0?min(1,s.alert+dt*2.5f):max(0,s.alert-.42f*dt);
        if(search>0){
            float speed=s.free?.96f:.69f+s.room/7*.081f;
            walk(s,a,targetX,targetZ,speed,dt);
            if(!safe&&d<.285f&&clear(a,s.x,s.z,s.petX,s.petZ)&&grace<=0){
                swipe=1;s.capture();
            }
        }else{
            float px=(waypoint==0||waypoint==3?-1:1)*(hall?1.18f:1.62f);
            float pz=(waypoint<2?1:-1)*(hall?8.09f:2.51f);
            walk(s,a,px,pz,.53f,dt);
            if(dist(px,pz,s.petX,s.petZ)<.12f||s.petSpeed==0)waypoint=(waypoint+1)%4;
        }
    }
}
