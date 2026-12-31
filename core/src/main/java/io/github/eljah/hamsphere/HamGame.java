package io.github.eljah.hamsphere;

import com.badlogic.gdx.*;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.*;
import static com.badlogic.gdx.math.MathUtils.*;

/** Shared game, renderer and checkpoints. The XR loop steps once, then renders the two views. */
public class HamGame extends ApplicationAdapter {
    private Renderer render;
    private HeadsetHud hud;
    private final Quest q=new Quest();
    protected boolean paused,soundOn=true;
    private final Matrix4 view=new Matrix4(),projection=new Matrix4(),palm=new Matrix4();
    private final Vector3 eye=new Vector3(),centre=new Vector3(),offset=new Vector3(),forward=new Vector3();
    private final Quaternion rot=new Quaternion();
    private final Sound[] sounds=new Sound[8];
    private Preferences prefs;
    private boolean vr,screenRoll,centreOnFrame;
    private final Vector3 origin=new Vector3(),lean=new Vector3();
    private final Windmill wind=new Windmill();
    private int hand,eyeId;
    private float saveDue;
    private float heading,turn,tilt;

    @Override public void create(){
        vr=Gdx.app.getType()==Application.ApplicationType.Android;
        prefs=Gdx.app.getPreferences("HamSphere-House");
        q.restore(prefs.getString("campaign",""));
        q.rolling=prefs.getBoolean("roll",!vr);
        soundOn=prefs.getBoolean("sound",true);
        render=new Renderer();render.wind=wind;
        if(vr)hud=new HeadsetHud();
        if(Gdx.audio!=null)for(int i=1;i<8;i++)sounds[i]=Gdx.audio.newSound(Gdx.files.internal("fx"+i+".wav"));
    }
    private void step(float dt){
        int old=q.room;
        q.advance(dt);
        if(old!=q.room){wind.reset();turn=tilt=0;}
        q.wheelL=wind.progress(0);q.wheelR=wind.progress(1);
        saveDue+=dt;
        if(q.dirty||saveDue>5)save();
        if(q.sound!=0&&soundOn&&sounds[q.sound]!=null)sounds[q.sound].play(q.sound==Quest.TAP?.32f:.65f);
        q.sound=0;
    }
    private void save(){
        if(prefs!=null){prefs.putString("campaign",q.save()).flush();q.dirty=false;saveDue=0;}
    }
    @Override public void pause(){q.grip(false);q.brake=false;save();wind.reset();}
    /** The same simulation survives all changes of presentation. */
    protected void browserVr(boolean enable){
        if(enable==vr)return;
        if(enable&&hud==null)hud=new HeadsetHud();
        if(enable){screenRoll=q.rolling;q.rolling=prefs.getBoolean("webVrRoll",false);}
        else q.rolling=screenRoll;
        vr=enable;
        centreOnFrame=enable;
        q.look=q.spin=q.bank=turn=tilt=q.wheelL=q.wheelR=0;
        q.grip(false);paused=q.brake=q.journal=false;
        wind.reset();lean.setZero();save();
    }
    protected void recenterVr(){centreOnFrame=true;wind.reset();}
    protected boolean screenCovered(){return false;}
    private String rollPreference(){
        return vr&&Gdx.app.getType()==Application.ApplicationType.WebGL?"webVrRoll":"roll";
    }
    public void setGrip(boolean down){q.grip(down);}
    public void setBrake(boolean braking){q.brake=braking;}
    public void toggleRoll(){q.rolling=!q.rolling;prefs.putBoolean(rollPreference(),q.rolling).flush();}
    public void input(int cmd,float a,float b){
        if(cmd==6){
            if(q.journal)q.journal=false;else paused=!paused;
            turn=tilt=0;q.grip(false);q.brake=false;wind.reset();save();return;
        }
        if(cmd==7){toggleRoll();return;}
        if(cmd==8){soundOn=!soundOn;prefs.putBoolean("sound",soundOn).flush();return;}
        if(cmd==9){q.reset();wind.reset();turn=tilt=0;paused=false;return;}
        if(cmd==10){q.newGame();wind.reset();turn=tilt=0;paused=false;return;}
        if(paused)return;
        if(cmd==3){q.book();wind.reset();turn=tilt=0;save();return;}
        if(q.journal||q.won)return;
        switch(cmd){
            case 0:case 1:q.paw(cmd);break;
            case 2:q.paw(hand=1-hand);break;
            case 12:wind.start();wind.draw(a,b);break;
            case 13:if(wind.draw(a,b))q.vault();break;
            case 14:wind.finish();break;
            case 15:if(wind.key((int)a))q.vault();break;
            case 16:wind.reset();break;
            case 4:turn=a;tilt=b;break;
            case 17:setGrip(a>0);break;
            case 5:q.brake=a>0;break;
            case 11:q.yaw+=a;q.look=clamp(q.look+b,-1.4f,1.4f);break;
        }
    }
    @Override public void render(){
        if(vr)return;
        int w=Gdx.graphics.getBackBufferWidth(),h=Gdx.graphics.getBackBufferHeight();
        if(w<1||h<1)return;
        float aspect=w/(float)h,dt=Math.min(.12f,Gdx.graphics.getDeltaTime());
        if(!paused&&!q.won&&!q.journal&&!screenCovered()){
            wind.tick(dt);
            q.yaw+=turn*dt*2.11f;q.look=clamp(q.look+tilt*dt*1.58f,-1.4f,1.4f);
            step(dt);
        }
        render.prepare(q,null,null,null,aspect);
        eye.set(q.x,q.y+.011f,q.z);
        projection.setToProjection(.006f,52,clamp(73+(1.35f-aspect)*18,68,91),aspect);
        view.idt().rotate(Vector3.Z,-q.bank*radiansToDegrees).rotate(Vector3.X,(q.spin-q.look)*radiansToDegrees)
            .rotate(Vector3.Y,q.yaw*radiansToDegrees).translate(-eye.x,-eye.y,-eye.z);
        render.draw(q,eye,view,projection,palm.idt(),0,0,w,h);
        updateHud(q,render.targetX,render.targetY,render.visible);
    }
    protected void updateHud(Quest state,float x,float y,boolean visible){}
    public void vrFrame(float dt,float[] head,float[] left,float[] right,boolean l,boolean r,float stick,boolean action,boolean reset){
        centre.set(head[0],head[1],head[2]);
        rot.set(head[3],head[4],head[5],head[6]).transform(forward.set(0,0,-1));
        heading=atan2(forward.x,-forward.z);
        if(centreOnFrame){
            origin.set(centre);turn=q.yaw-heading;centreOnFrame=false;
        }
        // Physical leaning adds parallax within the shell, without moving the player through walls.
        if(Gdx.app.getType()==Application.ApplicationType.WebGL){
            lean.set(centre).sub(origin).scl(.26f).limit(q.free?.023f:.054f);
            hud.browserTracking(left[7]<.5f||right[7]<.5f);
        }
        q.yaw=heading+turn;
        if(reset){q.reset();wind.reset();}
        if(action){q.book();wind.reset();save();}
        if(dt>0&&!q.journal&&!q.won){
            wind.tick(dt);
            if(l)q.paw(0);
            if(r)q.paw(1);
            if(wind.tracked(head,left,right))q.vault();
            q.yaw+=stick*dt*1.74f;
            step(dt);turn=q.yaw-heading;
        }
        eyeId=0;
        render.prepare(q,head,left,right,1);
    }
    public void vrEye(float[] pose,float[] proj,int w,int h){
        vrEye(pose,proj,0,0,w,h,eyeId++==0);
    }
    protected void vrEye(float[] pose,float[] proj,int x,int y,int w,int h,boolean leftEye){
        projection.set(proj);
        // Scale IPD and controller space together to experience the room at hamster scale.
        offset.set(pose[0],pose[1],pose[2]).sub(centre).scl(.26f);
        rot.set(pose[3],pose[4],pose[5],pose[6]).conjugate();
        palm.set(rot).translate(-offset.x,-offset.y,-offset.z);
        eye.set(offset).add(lean).rotateRad(Vector3.Y,-turn).add(q.x,q.y+.011f,q.z);
        view.set(rot).rotate(Vector3.Z,-q.bank*radiansToDegrees).rotate(Vector3.X,q.spin*radiansToDegrees)
            .rotate(Vector3.Y,turn*radiansToDegrees).translate(-eye.x,-eye.y,-eye.z);
        render.draw(q,eye,view,projection,palm,x,y,w,h);
        hud.setProjection(proj);
        hud.draw(q,w,h,render.targetX,render.targetY,render.visible,leftEye);
    }
    @Override public void resume(){if(render!=null)render.invalidate();}
    @Override public void dispose(){
        if(render!=null)render.dispose();
        if(hud!=null)hud.dispose();
        for(Sound sound:sounds)if(sound!=null)sound.dispose();
    }
}
