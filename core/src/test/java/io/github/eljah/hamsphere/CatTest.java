package io.github.eljah.hamsphere;

import org.junit.Test;
import static org.junit.Assert.*;

public class CatTest {
    private static Quest setup(int room,float x,float z,float catX,float catZ){
        Quest s=new Quest();s.load(room);
        s.at(x,0,z);s.petX=catX;s.petZ=catZ;s.danger.grace=0;
        return s;
    }
    private static void ticks(Quest s,int n){
        for(int i=0;i<n;i++)s.advance(Quest.STEP);
    }

    @Test public void swipeChangesVelocityAndRecoilSeparatesBothActorsWithoutWarp(){
        Quest s=setup(6,.225f,0,0,0);
        s.yaw=.86f;s.vx=-.5f;
        ticks(s,1);
        assertEquals(1,s.misses);
        assertEquals(.225f,s.x,.006f);assertEquals(0,s.z,.001f);
        assertEquals(.86f,s.yaw,.001f);assertTrue(s.vx>1);
        assertTrue(s.danger.swipe>0);assertEquals(0,s.alert,0);
        ticks(s,18);
        assertTrue(s.petX<0);assertTrue(s.petY>0);assertTrue(s.x>.225f);
        ticks(s,28);
        assertEquals(-.28f,s.petX,.005f);assertEquals(0,s.petY,.0001f);
        assertTrue(s.x-.225f>-s.petX);
        ticks(s,960);
        assertEquals("No repeated strikes on an idle hamster",1,s.misses);
    }
    @Test public void aNewChaseRequiresBothTimeAndClearance(){
        Quest s=setup(6,.21f,0,0,0);
        ticks(s,60);s.push(0,.76f,true);ticks(s,80);
        assertTrue(s.danger.grace>0);assertEquals(0,s.alert,0);
        assertFalse(s.danger.inRecoil());
        s.at(s.petX+.21f,0,s.petZ);ticks(s,420);
        assertEquals(0,s.danger.grace,0);assertEquals(1,s.misses);
        assertEquals(0,s.alert,0);
        s.at(s.petX+1,0,s.petZ);ticks(s,3);
        assertTrue(s.alert>0);
        s.at(s.petX+.21f,0,s.petZ);ticks(s,1);
        assertEquals(2,s.misses);
    }
    @Test public void hitCannotSendHamsterThroughAnOpenDoor(){
        Quest s=setup(6,-2.27f,6.60f,-2.06f,6.60f);
        assertTrue(s.house.unlocked(0));
        ticks(s,100);
        assertEquals(1,s.misses);assertEquals(6,s.room);
        assertTrue(s.x>=-2.54f+s.r-.0001f);
    }
    @Test public void recoilStopsShortOfCargoAndCannotCarryIt(){
        Quest s=setup(6,.22f,0,0,0);
        House.Piece p=s.active[0];p.at(-.35f,0,0);
        ticks(s,60);
        assertTrue(s.petX<0);assertTrue(s.petX>p.x+p.r);
        assertEquals(-.35f,p.x,.0001f);assertEquals(0,p.vx,0);
        assertFalse(p.placed);
    }
    @Test public void finalChaseDoesNotRestartOrWinFromAnInvoluntarySlide(){
        Quest s=setup(26,-1.25f,3.20f,-1.25f,2.99f);
        s.free=true;s.r=.045f;s.y=s.r;s.drag=1.56f;
        ticks(s,180);
        assertEquals(1,s.misses);assertEquals(26,s.room);assertTrue(s.free);
        assertTrue(s.distance(-1.25f,3.58f)<.205f);
        assertFalse(s.won);
        s.yaw=(float)Math.PI;s.push(1,.76f,true);ticks(s,5);
        assertTrue(s.won);
    }
}
