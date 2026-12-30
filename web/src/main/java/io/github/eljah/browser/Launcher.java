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
                q.rolling,q.won,paused,q.journal,soundOn,q.gripL,q.gripR,q.wheelL,q.wheelR,q.alert);
        }
        private native void entry(int id,String wing,String name,int status,String reason,String contents) /*-{
            $wnd.bookGame(id,wing,name,status,reason,contents);
        }-*/;
        private native void present(int room,String wing,String name,int status,String objective,String clue,String detail,
            String nearby,String message,int cleared,float clock,int misses,int strokes,int jumps,
            boolean rolling,boolean won,boolean paused,boolean journal,boolean sound,
            float left,float right,float wheelL,float wheelR,float alert) /*-{
            $wnd.paintGame({room:room,wing:wing,name:name,status:status,objective:objective,clue:clue,detail:detail,
                nearby:nearby,message:message,cleared:cleared,clock:clock,misses:misses,strokes:strokes,jumps:jumps,
                rolling:rolling,won:won,paused:paused,journal:journal,sound:sound,
                left:left,right:right,wheelL:wheelL,wheelR:wheelR,alert:alert});
        }-*/;
    }
}
