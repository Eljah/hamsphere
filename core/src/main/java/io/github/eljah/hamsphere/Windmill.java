package io.github.eljah.hamsphere;

import static java.lang.Math.*;

/**
 * Two tracked orbits, or a single desktop stroke mirrored onto both paws.
 * All positions are signed. Wrist orientation and button state never count as displacement.
 */
public final class Windmill {
    private static final float TURN=(float)(2*PI), WINDOW=3f, PAIR=.58f, GAP=.16f;
    private static final int IDLE=0, VR=1, DRAW=2, KEYS=3;
    private final Orbit[] hands={new Orbit(),new Orbit()};
    private int mode, previous=-1, steps, sign, missing;
    private float now, startTime, lastKey, lastTracked, lastSuccess=-1;
    private float phase, target, blend;
    private boolean drawing;

    /** Advance exactly once per frame, including frames without any pointer events. */
    public void tick(float dt){
        if(!(dt>=0)) {reset();return;}
        now+=dt;
        if(mode==VR){
            if(now-lastTracked>GAP)clearPair();
            for(Orbit h:hands)h.expire(now);
        }
        if(mode==DRAW && drawing && now-startTime>WINDOW)finish();
        if(mode==KEYS && (now-startTime>WINDOW||now-lastKey>1.1f))finish();
        boolean active=drawing || previous>=0 || now-lastSuccess<.14f;
        blend+=(active?1:-1)*dt*7;
        blend=max(0,min(1,blend));
        float delta=target-phase;
        float maxStep=dt*(mode==KEYS?13:21);
        phase+=max(-maxStep,min(maxStep,delta));
    }

    public void reset(){
        clearPair();
        now=lastTracked=0;lastSuccess=-1;
        mode=IDLE;drawing=false;previous=-1;steps=sign=0;
        blend=phase=target=0;
    }
    private void clearPair(){
        for(Orbit h:hands)h.clear();
        missing=0;
    }
    public float progress(){return min(progress(0),progress(1));}
    public float progress(int hand){
        if(now-lastSuccess<.18f)return 1;
        if(mode==VR)return hands[hand].progress;
        if(drawing)return hands[0].progress;
        return steps*.25f;
    }
    float weight(){return mode==VR?0:blend;}
    float offsetX(){return (float)sin(phase);}
    float offsetY(){return (float)cos(phase);}

    /** x right, y up, both in fractions of the shorter viewport side. */
    public void start(){
        reset();
        mode=DRAW;drawing=true;startTime=now;
    }
    public boolean draw(float x,float y){
        if(!drawing)return false;
        if(!finite(x)||!finite(y)){finish();return false;}
        Orbit path=hands[0];
        boolean full=path.add(x,y,now,.045f,null);
        if(path.count>1){
            float a=(float)atan2(x-path.cx,y-path.cy);
            float delta=a-target;
            target+=(float)atan2(sin(delta),cos(delta));
        }
        if(full){lastSuccess=now;drawing=false;return true;}
        return false;
    }
    public void finish(){
        drawing=false;steps=sign=0;previous=-1;
        clearPair();
    }
    /** Non-repeated key-down events, clockwise from up. Return to the first direction. */
    public boolean key(int direction){
        if(direction<0||direction>3){finish();return false;}
        if(mode!=KEYS){reset();mode=KEYS;}
        if(previous==direction)return false;
        int delta=(direction-previous+4)%4;
        int turn=delta==1?1:delta==3?-1:0;
        if(previous<0||turn==0||(sign!=0&&turn!=sign)){
            startTime=now;steps=sign=0;
            phase=target=direction*TURN/4;
        }else{
            sign=turn;steps++;
            target+=sign*TURN/4;
        }
        lastKey=now;previous=direction;
        if(steps<4)return false;
        steps=sign=0;startTime=now;lastSuccess=now;
        return true;
    }

    private static boolean finite(float x){return x>-10000 && x<10000;}
    private static boolean valid(float[] p){
        return p!=null&&p.length>=8&&p[7]>.5f&&finite(p[0])&&finite(p[1])&&finite(p[2]);
    }

    /**
     * LOCAL-space OpenXR poses [x,y,z,qx,qy,qz,qw,valid].
     * Subtract head translation, then project onto upright frontal axes using head yaw.
     * Left and right may rotate in opposite directions or start at different angles.
     */
    public boolean tracked(float[] head,float[] left,float[] right){
        if(mode!=VR){reset();mode=VR;}
        if(!valid(head)||!valid(left)||!valid(right)){
            if(++missing>10||now-lastTracked>GAP)clearPair();
            return false;
        }
        float rx=1-2*(head[4]*head[4]+head[5]*head[5]);
        float rz=2*(head[3]*head[5]-head[4]*head[6]);
        float mag=(float)sqrt(rx*rx+rz*rz);
        if(!(mag>.3f&&mag<1.1f)){clearPair();return false;}
        rx/=mag;rz/=mag;
        missing=0;lastTracked=now;
        for(int i=0;i<2;i++){
            float[] p=i==0?left:right;
            float x=p[0]-head[0],y=p[1]-head[1],z=p[2]-head[2];
            float depth=x*rz-z*rx;
            if(depth<.035f||x*x+y*y+z*z>1.80f){clearPair();return false;}
            Orbit orbit=hands[i];
            if(!orbit.done)orbit.add(x*rx+z*rz,y,now,.085f,p);
        }
        Orbit a=hands[0], b=hands[1];
        if(!a.done||!b.done)return false;
        // Do not pair consecutive independent one-arm gestures.
        boolean overlap=min(a.end,b.end)-max(a.begin,b.begin)>.12f;
        clearPair();
        if(overlap){lastSuccess=now;return true;}
        return false;
    }

    /**
     * Bounded sample history. Fit the centre from both extrema independently of
     * speed, then integrate signed angular increments. A reversal cancels its arc.
     */
    private static final class Orbit {
        private static final int CAP=512;
        private final float[] xs=new float[CAP],ys=new float[CAP],ts=new float[CAP];
        private final float[] heights=new float[CAP];
        int count;
        float progress,cx,cy,begin,end;
        boolean done;

        void clear(){count=0;progress=0;done=false;}
        void expire(float t){
            if(done){if(t-end>PAIR)clear();return;}
            if(count>0&&t-ts[count-1]>.58f){clear();return;}
            int from=0;
            while(from<count && t-ts[from]>WINDOW)from++;
            if(from>0)drop(from);
        }
        private void drop(int from){
            count-=from;
            System.arraycopy(xs,from,xs,0,count);
            System.arraycopy(ys,from,ys,0,count);
            System.arraycopy(ts,from,ts,0,count);
            System.arraycopy(heights,from,heights,0,count);
            progress=0;
        }

        boolean add(float x,float y,float t,float minRadius,float[] pose){
            boolean tracked=pose!=null;
            if(count>0){
                float dx=x-xs[count-1],dy=y-ys[count-1];
                if(dx*dx+dy*dy<minRadius*minRadius*.0016f)return false;
                if(tracked&&dx*dx+dy*dy>.26f*.26f)clear();
            }
            if(count==CAP){
                // High-rate pointer streams can fill the buffer before closure.
                // Keep the start and the whole sampled arc at half resolution.
                count=CAP/2;
                for(int i=1;i<count;i++){
                    xs[i]=xs[2*i];ys[i]=ys[2*i];ts[i]=ts[2*i];heights[i]=heights[2*i];
                }
            }
            if(tracked)heights[count]=pose[1];
            xs[count]=x;ys[count]=y;ts[count]=t;count++;
            if(count<2)return false;
            // A controller may approach the circle from rest. Find the nearest
            // earlier point that could close an entire orbit, ignoring the lead-in.
            float minX=x,maxX=x,minY=y,maxY=y,best=Float.MAX_VALUE;
            int candidate=-1;
            for(int i=count-2;i>=0;i--){
                minX=min(minX,xs[i]);maxX=max(maxX,xs[i]);
                minY=min(minY,ys[i]);maxY=max(maxY,ys[i]);
                float w=maxX-minX,h=maxY-minY;
                if(count-i<9 || min(w,h)<2*minRadius || (tracked && t-ts[i]<.23f))continue;
                // Compare distances in the original coordinate system. Normalising
                // by each arc's own bounds favours an older, wider head movement.
                // Keep the newer start on sub-millimetre ties, also in GWT doubles.
                float dx=xs[i]-x,dy=ys[i]-y,dist=dx*dx+dy*dy;
                if(dist+1e-7f<best){candidate=i;best=dist;}
            }
            cx=(minX+maxX)*.5f;cy=(minY+maxY)*.5f;
            float radius=(maxX-minX+maxY-minY)*.25f;
            progress=0;
            if(radius<minRadius*.4f)return false;
            if(!check(0,minRadius,tracked) && (candidate<=0||!check(candidate,minRadius,tracked))) return false;
            done=true;progress=1;end=t;
            return true;
        }

        private boolean check(int from,float minRadius,boolean tracked){
            float x0=xs[from],x1=x0,y0=ys[from],y1=y0;
            for(int i=from+1;i<count;i++){
                x0=min(x0,xs[i]);x1=max(x1,xs[i]);y0=min(y0,ys[i]);y1=max(y1,ys[i]);
            }
            float a=(x1-x0)*.5f,b=(y1-y0)*.5f;
            if(min(a,b)<.15f*minRadius)return false;
            float mx=(x0+x1)*.5f,my=(y0+y1)*.5f;
            float px=0,py=0,sweep=0,absolute=0;
            boolean shape=true;
            for(int i=from;i<count;i++){
                float x=(xs[i]-mx)/a,y=(ys[i]-my)/b;
                float r2=x*x+y*y;
                if(r2<.25f||r2>1.89f)shape=false;
                if(i>from){
                    float diff=(float)atan2(px*y-py*x,px*x+py*y);
                    if(abs(diff)>1.4f)shape=false;
                    sweep+=diff;absolute+=abs(diff);
                }
                px=x;py=y;
            }
            sweep=abs(sweep);
            if(shape&&absolute-sweep<1.5f)
                progress=max(progress,min(.99f,sweep/TURN*min(1,min(a,b)/minRadius)));
            if(count-from<9||min(a,b)<minRadius||min(a,b)<.53f*max(a,b))return false;
            if(!shape||absolute-sweep>1.5f||sweep<TURN-.065f)return false;
            if(tracked){
                // Require real vertical hand travel over this particular arc.
                // A head bob in front of idle controllers cannot satisfy it.
                float low=heights[from],high=low;
                for(int i=from+1;i<count;i++){
                    low=min(low,heights[i]);high=max(high,heights[i]);
                }
                if(ts[count-1]-ts[from]<.23f||high-low<.10f)return false;
            }
            float dx=(xs[from]-xs[count-1])/a,dy=(ys[from]-ys[count-1])/b;
            if(dx*dx+dy*dy>.24f)return false;
            begin=ts[from];
            return true;
        }
    }
}
