package io.github.eljah.browser;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.backends.gwt.*;
import com.badlogic.gdx.backends.gwt.preloader.Preloader;
import io.github.eljah.hamsphere.*;

public class Launcher extends GwtApplication {
    public GwtApplicationConfiguration getConfig(){
        GwtApplicationConfiguration c=new GwtApplicationConfiguration(false);
        c.padVertical=0;c.padHorizontal=0;c.antialiasing=true;c.useAccelerometer=false;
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
        @Override public void create(){
            super.create();bind();
        }
        private native void bind() /*-{
          var self=this;
          $wnd.inputGame=$entry(function(cmd,x,y){
             self.@io.github.eljah.browser.Launcher.BrowserGame::command(IDD)(cmd,x||0,y||0);
          });
        }-*/;
        void command(int cmd,double x,double y){input(cmd,(float)x,(float)y);}
        @Override protected void updateHud(Quest q,float x,float y,boolean visible){
            String label=q.messageTime>0?q.message:"";
            present(q.room,Quest.ROOMS[q.room],q.stage,q.objective,q.canUse?q.action:"",label,q.loot,q.note,q.won,paused,
                q.rolling,q.bearing(),q.distance(q.goalX,q.goalZ),x,1-y,visible,q.strokes,q.misses,soundOn,q.gripL,q.gripR);
        }
        private native void present(int room,String name,int stage,String task,String use,String msg,int loot,int note,boolean won,
           boolean paused,boolean spin,float angle,float dist,float x,float y,boolean show,int taps,int misses,boolean sound,float l,float r) /*-{
          $wnd.paintGame(room,name,stage,task,use,msg,loot,note,won,paused,spin,angle,dist,x,y,show,taps,misses,sound,l,r);
        }-*/;
    }
}
