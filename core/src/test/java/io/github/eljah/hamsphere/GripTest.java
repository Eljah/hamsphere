package io.github.eljah.hamsphere;

import org.junit.Test;
import static java.lang.Math.*;
import static org.junit.Assert.*;
import static io.github.eljah.hamsphere.House.*;
import static io.github.eljah.hamsphere.QuestTest.*;

public class GripTest {
    @Test public void turnsThroughFullCircleWithoutSwitchingOrThrowing(){
        Quest q=new Quest();
        Piece ball=q.area.drive;
        q.at(0,0,ball.z+.29f);q.grip(true);ticks(q,8);
        assertSame(ball,q.held);assertTrue(q.holding);
        for(int i=1;i<=180;i++){
            q.yaw=(float)(i*PI/90);ticks(q,1);
            assertSame(ball,q.held);
            assertEquals(q.x+.279*sin(q.yaw),ball.x,.006);
            assertEquals(q.z-.279*cos(q.yaw),ball.z,.006);
        }
        q.yaw=(float)PI;ticks(q,1);
        assertTrue("Half turn must sweep an arc",q.z-ball.z>.25f);
        ticks(q,60);assertTrue(ball.z>q.z+.25f);
        q.yaw=0;ticks(q,11);q.grip(false);
        float x=ball.x,z=ball.z;ticks(q,60);
        assertFalse(q.holding);assertNull(q.held);
        assertEquals(x,ball.x,.001);assertEquals(z,ball.z,.001);
    }
    @Test public void cannotPullFromBehindOrThroughAHighStep(){
        Quest q=new Quest();Piece ball=q.area.drive;
        q.at(ball.x,0,ball.z-.29f);q.grip(true);q.vx=.45f;ticks(q,24);
        assertNull(q.held);assertTrue(q.vx<.03f);
        q.grip(false);q.at(.39f,0,.358f);ball.at(.66f,0,.358f);
        q.yaw=(float)PI/2;q.grip(true);ticks(q,10);assertSame(ball,q.held);
        q.yaw=0;ticks(q,90);
        Surface s=q.area.surfaces.get(0);
        assertTrue(ball.z>=s.z+s.d/2+ball.r-.001f);
        q.book();assertFalse(q.holding);q.book();ticks(q,12);assertNull(q.held);
    }
    @Test public void squeezeAcrossAnOpenDoorKeepsTheSameKey(){
        Quest q=new Quest();Piece key=q.area.export;
        q.at(0,0,2.82f);key.at(0,0,3.12f);q.yaw=(float)PI;
        q.grip(true);ticks(q,8);walk(q,9);
        assertEquals(6,q.room);assertEquals(q.room,key.room);
        assertSame(key,q.held);assertTrue(key.x>q.x);
        q.yaw=0;ticks(q,55);assertSame(key,q.held);assertTrue(key.z<q.z);
        q.reset();assertFalse(q.holding);assertEquals(0,key.room);
    }
    @Test public void catBreaksGripAndSqueezeCannotGrabAgainUntilReleased(){
        Quest q=new Quest();q.load(6);Piece p=q.active[0];
        q.at(0,0,0);p.at(0,0,-.29f);q.grip(true);ticks(q,8);assertSame(p,q.held);
        q.petX=-.20f;q.petZ=0;q.danger.grace=0;ticks(q,1);
        assertEquals(1,q.misses);assertFalse(q.holding);assertNull(q.held);
        q.paw(1);ticks(q,130);
        p.at(q.x,0,q.z-.29f);q.brake=true;ticks(q,5);assertNull(q.held);
        q.grip(false);q.grip(true);ticks(q,2);assertSame(p,q.held);
    }
    @Test public void aLooseDeckSupportsWeightButHasNoBoost(){
        Quest q=new Quest();Piece pad=q.area.pad;
        q.at(pad.x,.42f,pad.z);q.ground=false;ticks(q,60);
        assertTrue(q.ground);assertEquals(Physics.DECK,q.y-q.r,.001);
        q.grip(true);ticks(q,6);assertFalse(q.holding);
        circle(q);assertEquals(2.96f,q.vy,.001f);assertFalse(pad.placed);
    }
    @Test public void resetWhileRunningDoesNotPushRestoredCargo(){
        Quest q=new Quest();Piece ball=q.area.drive;
        q.at(0,0,ball.z+.29f);q.grip(true);ticks(q,8);walk(q,1);
        assertTrue(q.holding);assertTrue(q.vz<0);
        q.reset();ticks(q,60);
        assertEquals(ball.startZ,ball.z,.001);assertFalse(q.holding);
    }
    @Test public void allElevenTrampolinesNeedMovingAndAFullTurn(){
        int ramps=0;
        for(int id=0;id<28;id++){
            Quest q=new Quest();q.load(id);Area a=q.area;Piece p=a.pad;
            if(p==null)continue;
            ramps++;q.danger.grace=300;
            q.at(p.tx,0,p.tz);q.brake=true;circle(q);ticks(q,135);
            assertEquals(NAMES[id],-1,q.support);assertFalse(p.placed);
            // Get behind the actual loose trampoline. Follow the aisle, then
            // turn towards the marked ring, using only strokes, grip and brakes.
            q.at(p.x,0,p.z-.50f);aim(q,p.x,p.z);q.grip(true);ticks(q,20);
            assertSame(p,q.held);
            float x=p.startX;
            for(int step=0;step<76&&!p.placed;step++){
                assertSame(NAMES[id],p,q.held);
                if(q.z>p.tz-.04f)x=p.tx;
                aim(q,x,p.tz);
                q.brake=false;q.paw(step%2);ticks(q,22);
                q.brake=true;ticks(q,35);
            }
            assertTrue(NAMES[id],p.placed);assertNull(q.held);
            q.grip(false);q.brake=false;aim(q,p.tx,p.tz);
            for(int i=0;i<9&&q.distance(p.x,p.z)>.19f;i++){q.paw(i%2);ticks(q,12);}
            q.brake=true;ticks(q,55);
            assertEquals(NAMES[id],Physics.TRAMPOLINE,q.support);
            Surface first=a.surfaces.get(0);aim(q,first.x,first.z);
            circle(q);ticks(q,140);assertEquals(NAMES[id],0,q.support);
            q.reset();assertTrue(p.placed);
            Quest restored=new Quest();assertTrue(restored.restore(q.save()));assertTrue(restored.area.pad.placed);
        }
        assertEquals(11,ramps);
    }
    @Test public void h2UpgradeKeepsSolvedClimbsAndRepositionsOldShelfCargo(){
        Quest q=new Quest();q.area.reached=true;q.area.drive.seat();
        q.area.export.at(.39f,.528f,-1.27f);
        String old=q.save().replaceFirst("H3","H2");
        for(int i=0;i<11*4;i++)old=old.substring(0,old.lastIndexOf(','));
        Quest b=new Quest();assertTrue(b.restore(old));
        assertTrue(b.area.pad.placed);assertTrue(b.area.drive.placed);assertTrue(b.area.reached);
        assertFalse(b.house.areas[4].pad.placed);
        assertEquals(b.area.summit.h+b.area.export.r,b.area.export.y,.001f);
        assertTrue(b.save().startsWith("H3,"));
    }
}
