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
    private boolean vr;
    private int checkpoint,hand,eyeId;
    private float heading,turn,tilt;

    @Override public void create(){
        vr=Gdx.app.getType()==Application.ApplicationType.Android;
        prefs=Gdx.app.getPreferences("HamSphere-1");
        q.load(checkpoint=clamp(prefs.getInteger("room",0),0,4));
        q.rolling=prefs.getBoolean("roll",!vr);
        soundOn=prefs.getBoolean("sound",true);
        render=new Renderer();
        if(vr)hud=new HeadsetHud();
        if(Gdx.audio!=null)for(int i=1;i<8;i++)sounds[i]=Gdx.audio.newSound(Gdx.files.internal("fx"+i+".wav"));
    }
    private void step(float dt){
        q.advance(dt);
        if(checkpoint!=q.room){checkpoint=q.room;prefs.putInteger("room",checkpoint).flush();}
        if(q.sound!=0&&soundOn&&sounds[q.sound]!=null)sounds[q.sound].play(q.sound==Quest.TAP?.32f:.65f);
        q.sound=0;
    }
    public void setBrake(boolean braking){q.brake=braking;}
    public void toggleRoll(){q.rolling=!q.rolling;prefs.putBoolean("roll",q.rolling).flush();}
    public void input(int cmd,float a,float b){
        if(cmd==6){paused=!paused;turn=tilt=0;q.brake=false;return;}
        if(cmd==7){toggleRoll();return;}
        if(cmd==8){soundOn=!soundOn;prefs.putBoolean("sound",soundOn).flush();return;}
        if(cmd==9){q.reset();paused=false;return;}
        if(cmd==10){q.misses=q.strokes=0;q.load(0);paused=false;return;}
        if(paused)return;
        switch(cmd){
            case 0:case 1:q.paw(cmd);break;
            case 2:q.paw(hand=1-hand);break;
            case 3:q.use();break;
            case 4:turn=a;tilt=b;break;
            case 5:q.brake=a>0;break;
            case 11:q.yaw+=a;q.look=clamp(q.look+b,-1.4f,1.4f);break;
        }
    }
    @Override public void render(){
        int w=Gdx.graphics.getBackBufferWidth(),h=Gdx.graphics.getBackBufferHeight();
        if(w<1||h<1)return;
        float aspect=w/(float)h,dt=Math.min(.12f,Gdx.graphics.getDeltaTime());
        if(!paused&&!q.won){
            q.yaw+=turn*dt*2.11f;q.look=clamp(q.look+tilt*dt*1.58f,-1.4f,1.4f);
            step(dt);
        }
        render.prepare(q,null,null,null,aspect);
        eye.set(q.x,q.y+.011f,q.z);
        projection.setToProjection(.006f,52,clamp(73+(1.35f-aspect)*18,68,91),aspect);
        view.idt().rotate(Vector3.Z,-q.bank*radiansToDegrees).rotate(Vector3.X,(q.spin-q.look)*radiansToDegrees)
            .rotate(Vector3.Y,q.yaw*radiansToDegrees).translate(-eye.x,-eye.y,-eye.z);
        render.draw(q,eye,view,projection,palm.idt(),w,h);
        updateHud(q,render.targetX,render.targetY,render.visible);
    }
    protected void updateHud(Quest state,float x,float y,boolean visible){}
    public void vrFrame(float dt,float[] head,float[] left,float[] right,boolean l,boolean r,float stick,boolean action,boolean reset){
        centre.set(head[0],head[1],head[2]);
        rot.set(head[3],head[4],head[5],head[6]).transform(forward.set(0,0,-1));
        heading=atan2(forward.x,-forward.z);
        q.yaw=heading+turn;
        if(reset)q.reset();
        if(l)q.paw(0);
        if(r)q.paw(1);
        if(action)q.use();
        q.yaw+=stick*dt*1.74f;
        step(dt);turn=q.yaw-heading;eyeId=0;
        render.prepare(q,head,left,right,1);
    }
    public void vrEye(float[] pose,float[] proj,int w,int h){
        projection.set(proj);
        // Scale IPD and controller space together to experience the room at hamster scale.
        offset.set(pose[0],pose[1],pose[2]).sub(centre).scl(.26f);
        rot.set(pose[3],pose[4],pose[5],pose[6]).conjugate();
        palm.set(rot).translate(-offset.x,-offset.y,-offset.z);
        eye.set(offset).rotateRad(Vector3.Y,-turn).add(q.x,q.y+.011f,q.z);
        view.set(rot).rotate(Vector3.Z,-q.bank*radiansToDegrees).rotate(Vector3.X,q.spin*radiansToDegrees)
            .rotate(Vector3.Y,turn*radiansToDegrees).translate(-eye.x,-eye.y,-eye.z);
        render.draw(q,eye,view,projection,palm,w,h);
        hud.setProjection(proj);
        hud.draw(q,w,h,render.targetX,render.targetY,render.visible,eyeId++==0);
    }
    @Override public void resume(){if(render!=null)render.invalidate();}
    @Override public void dispose(){
        if(render!=null)render.dispose();
        if(hud!=null)hud.dispose();
        for(Sound sound:sounds)if(sound!=null)sound.dispose();
    }
}
