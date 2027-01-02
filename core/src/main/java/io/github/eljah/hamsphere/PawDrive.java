package io.github.eljah.hamsphere;

import static java.lang.Math.*;

/**
 * Two independent paws pushing against the lower inside of the ball. A
 * positive arc runs down and back towards the body. The return is unloaded.
 * Samples are displacements, not button states or elapsed hold times.
 */
final class PawDrive {
    private static final float ARC=.77f;         // radians of useful contact per stroke
    private static final float DRAG=.135f;       // fraction of the shorter screen side
    private static final float IMPULSE=1.10f;    // m/s added by a full stroke
    private static final float SLACK=.10f;      // ignore the first ~3 cm of tracking noise
    private static final float RECOVERY=.18f;   // a distinct forward motion re-arms the paw
    private final Paw[] paws={new Paw(),new Paw()};
    private float dt;
    private boolean xr,sampled;

    void reset(){
        for(Paw p:paws)p.clear();
        xr=sampled=false;
    }

    /** Once per simulation frame, before tracked() and take(). */
    void tick(float seconds){
        if(!(seconds>=0&&seconds<=.15f)){reset();dt=0;return;}
        dt=seconds;
        if(xr&&!sampled)reset();
        sampled=false;
        for(Paw p:paws){
            p.began=false;
            if(!xr){
                // Retain short swipes captured entirely between two rendered frames.
                boolean active=p.dragging||p.pending>0;
                p.weight=clip(p.weight+(active?1:-1)*dt*14);
                if(!active&&p.weight==0)p.position=0;
            }
        }
    }

    private static boolean finite(float n){return n>-10000&&n<10000;}
    private static boolean valid(float[] p){
        return p!=null&&p.length>=8&&p[7]>.5f&&finite(p[0])&&finite(p[1])&&finite(p[2]);
    }
    private static float clip(float n){return max(0,min(1,n));}

    /** LOCAL-space poses [x,y,z,qx,qy,qz,qw,valid] in metres. */
    void tracked(float[] h,float[] left,float[] right){
        if(!xr){reset();xr=true;}
        sampled=true;
        if(!valid(h)){reset();return;}
        // Project the headset forward vector onto the horizontal plane.
        float fx=-2*(h[3]*h[5]+h[4]*h[6]),fz=2*(h[3]*h[3]+h[4]*h[4])-1;
        float len=(float)sqrt(fx*fx+fz*fz);
        if(!(len>.15f&&len<1.01f)){reset();return;}
        fx/=len;fz/=len;
        paws[0].sample(h,left,fx,fz,dt);
        paws[1].sample(h,right,fx,fz,dt);
    }

    /** Screen Y increases downwards. A single captured pointer can make many strokes. */
    void start(int hand,float y){
        if(xr)reset();
        if(hand<0||hand>1||!finite(y))return;
        Paw p=paws[hand];
        p.dragging=true;p.pointer=y;p.position=0;p.recover();
    }
    void draw(int hand,float y){
        if(hand<0||hand>1)return;
        Paw p=paws[hand];
        if(!p.dragging)return;
        if(!finite(y)){p.clear();return;}
        p.slide((y-p.pointer)/DRAG);
        p.pointer=y;
    }
    void finish(int hand){
        if(hand>=0&&hand<=1)paws[hand].dragging=false;
    }

    /** Read once per hand per frame. The short pointer queue smooths coalesced events. */
    float take(int hand){
        Paw p=paws[hand];
        float impulse=xr?p.pending:min(p.pending,dt*10);
        p.began=impulse>0&&p.first;
        if(impulse>0)p.first=false;
        p.pending-=impulse;
        return impulse;
    }
    boolean began(int hand){return paws[hand].began;}
    float progress(int hand){return paws[hand].position;}
    float weight(int hand){return paws[hand].weight;}
    float offsetY(int hand){return 1-2*paws[hand].position;}

    private static final class Paw {
        boolean tracking,dragging,first,began;
        float x,y,z,rx,ry,rz,angle,pointer;
        float travel,peak,pending,position,weight;

        void clear(){
            tracking=dragging=first=began=false;
            pending=position=weight=0;
            recover();
        }
        void recover(){travel=peak=0;}

        // Compare with the furthest point already paid out, so holding a
        // controller still or jittering around that point cannot build speed.
        void slide(float delta){
            position=clip(position+delta);
            travel=clip(travel+delta);
            if(peak-travel>=RECOVERY){recover();return;}
            float from=max(SLACK,peak);
            if(travel>from){
                if(peak<=SLACK)first=true;
                pending=min(IMPULSE,pending+(travel-from)*(IMPULSE/(1-SLACK)));
            }
            peak=max(peak,travel);
        }

        private static float arc(float down,float forward){
            return (float)atan2(down,forward);
        }

        void sample(float[] head,float[] p,float fx,float fz,float dt){
            if(!valid(p)){clear();return;}
            float dx=p[0]-head[0],dy=p[1]-head[1],dz=p[2]-head[2];
            float depth=dx*fx+dz*fz;
            float radius2=dy*dy+depth*depth;
            // Contact starts below chest level and ends by the hips. This
            // works seated or standing and does not depend on floor height.
            if(dy>-.165f||depth<-.025f||radius2<.055f||dx*dx+dy*dy+dz*dz>1.56f||-dy<.31f*depth){
                clear();return;
            }
            float current=arc(-dy,depth);
            if(tracking){
                float mx=p[0]-x,my=p[1]-y,mz=p[2]-z;
                float maxStep=min(.22f,.032f+4.3f*dt);
                if(dt<=0||mx*mx+my*my+mz*mz>maxStep*maxStep)clear();
                else{
                    // Measure signed arc in the old and current facing axes,
                    // then also with the head fixed. Accept only the component
                    // shared by all three. This cancels pure look, lean, and
                    // rigid movement of the player and both controllers.
                    float local=current-angle;
                    float relative=current-arc(-ry,rx*fx+rz*fz);
                    float physical=current-arc(-dy+my,depth-mx*fx-mz*fz);
                    float delta=local>0?max(0,min(local,min(relative,physical))):
                                        min(0,max(local,max(relative,physical)));
                    slide(delta/ARC);
                }
            }
            x=p[0];y=p[1];z=p[2];rx=dx;ry=dy;rz=dz;angle=current;tracking=true;
        }
    }
}
