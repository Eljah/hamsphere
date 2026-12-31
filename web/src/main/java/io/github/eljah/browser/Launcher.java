package io.github.eljah.browser;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.gwt.*;
import com.badlogic.gdx.backends.gwt.preloader.Preloader;
import io.github.eljah.hamsphere.*;

public class Launcher extends GwtApplication {
    public GwtApplicationConfiguration getConfig(){
        GwtApplicationConfiguration c=new GwtApplicationConfiguration(false);
        c.padVertical=0;c.padHorizontal=0;c.antialiasing=true;c.useAccelerometer=false;
        c.xrCompatible=true;
        return c;
    }
    public Preloader.PreloaderCallback getPreloaderCallback(){
        return new Preloader.PreloaderCallback(){
            public void update(Preloader.PreloaderState state){}
            public void error(String file){log("asset",file);}
        };
    }
    public ApplicationListener createApplicationListener(){return new BrowserGame();}
    static class BrowserGame extends HamGame {
        // WebXR fills these arrays in place. The projection is a Java float[] for Matrix4.set.
        private final float[] head=new float[8],left=new float[8],right=new float[8];
        private final float[] eye=new float[8],projection=new float[16];
        private boolean immersive;
        @Override public void create(){
            super.create();
            bind(((GwtGraphics)Gdx.graphics).getContext(),head,left,right,eye,projection);
        }
        @Override protected native boolean screenCovered() /*-{
            return !!$wnd.hamVRPrompt;
        }-*/;
        private native void bind(Object gl,float[] head,float[] left,float[] right,float[] eye,float[] projection) /*-{
          var self=this;
          $wnd.inputGame=$entry(function(cmd,x,y){
             self.@io.github.eljah.browser.Launcher.BrowserGame::command(IDD)(cmd,x||0,y||0);
          });
          if(!$wnd.hamVR)return;
          $wnd.hamVR.attach(gl,{
             head:head, left:left, right:right, eye:eye, projection:projection,
             mode:function(active){
                self.@io.github.eljah.browser.Launcher.BrowserGame::mode(Z)(active);
             },
             recenter:function(){
                self.@io.github.eljah.browser.Launcher.BrowserGame::resetTracking()();
             },
             update:function(dt,buttons,stick){
                self.@io.github.eljah.browser.Launcher.BrowserGame::update(DID)(dt,buttons,stick);
             },
             draw:function(x,y,w,h,leftEye){
                self.@io.github.eljah.browser.Launcher.BrowserGame::draw(IIIIZ)(x,y,w,h,leftEye);
             }
          });
        }-*/;
        private void mode(boolean active){browserVr(active);immersive=active;bookOpen=false;}
        private void resetTracking(){recenterVr();}
        private void update(double dt,int buttons,double stick){
            setGrip((buttons&4)!=0);
            setBrake((buttons&128)!=0);
            if((buttons&32)!=0)toggleRoll();
            vrFrame((float)dt,head,left,right,(buttons&1)!=0,(buttons&2)!=0,
                    (float)stick,(buttons&8)!=0,(buttons&16)!=0);
        }
        private void draw(int x,int y,int w,int h,boolean leftEye){
            vrEye(eye,projection,x,y,w,h,leftEye);
        }
        private void command(int cmd,double x,double y){if(!immersive)input(cmd,(float)x,(float)y);}
        private boolean bookOpen;
        @Override protected void updateHud(Quest q,float x,float y,boolean visible){
            if(q.journal&&!bookOpen) {
                for(int id=0;id<Quest.ROOMS.length;id++){
                    entry(id,Quest.WINGS[id/7],Quest.ROOMS[id],q.status(id),q.reason(id),q.contents(id));
                }
            }
            bookOpen=q.journal;
            present(q.room,Quest.WINGS[q.room/7],Quest.ROOMS[q.room],q.status(q.room),q.objective,q.clue,
                q.detail,q.nearby,q.messageTime>0?q.message:"",q.cleared,q.clock,q.misses,q.strokes,q.jumps,
                q.rolling,q.won,paused,q.journal,soundOn,q.holding,q.gripL,q.gripR,q.wheelL,q.wheelR,q.alert);
        }
        private native void entry(int id,String wing,String name,int status,String reason,String contents) /*-{
            $wnd.bookGame(id,wing,name,status,reason,contents);
        }-*/;
        private native void present(int room,String wing,String name,int status,String objective,String clue,String detail,
            String nearby,String message,int cleared,float clock,int misses,int strokes,int jumps,
            boolean rolling,boolean won,boolean paused,boolean journal,boolean sound,boolean holding,
            float left,float right,float wheelL,float wheelR,float alert) /*-{
            $wnd.paintGame({room:room,wing:wing,name:name,status:status,objective:objective,clue:clue,detail:detail,
                nearby:nearby,message:message,cleared:cleared,clock:clock,misses:misses,strokes:strokes,jumps:jumps,
                rolling:rolling,won:won,paused:paused,journal:journal,sound:sound,holding:holding,
                left:left,right:right,wheelL:wheelL,wheelR:wheelR,alert:alert});
        }-*/;
    }
}
