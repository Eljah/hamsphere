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
        q.push(1,.76f,true);ticks(q,130);
        p.at(q.x,0,q.z-.29f);q.brake=true;ticks(q,5);assertNull(q.held);
        q.grip(false);q.grip(true);ticks(q,2);assertSame(p,q.held);
    }
    @Test public void looseWedgeHasSolidLongSidesAndCanBePushedWithoutGrip(){
        Quest q=new Quest();Piece p=q.area.pad;
        q.at(p.x+WEDGE_W*.5f+q.r+.025f,0,p.z+.44f);q.yaw=-(float)PI/2;
        walk(q,2);assertTrue(p.x<p.startX-.02f);
        assertTrue(q.x-p.x>=WEDGE_W*.5f+q.r-.001f);
        assertFalse(p.placed);assertTrue(q.ground);assertEquals(0,q.vy,0);
    }
    @Test public void resetWhileRunningDoesNotPushRestoredCargo(){
        Quest q=new Quest();Piece ball=q.area.drive;
        q.at(0,0,ball.z+.29f);q.grip(true);ticks(q,8);walk(q,1);
        assertTrue(q.holding);assertTrue(q.vz<0);
        q.reset();ticks(q,60);
        assertEquals(ball.startZ,ball.z,.001);assertFalse(q.holding);
    }
    @Test public void allElevenWedgesCanBeMovedToTheStepAndStayInPlace(){
        int ramps=0;
        for(int id=0;id<28;id++){
            Quest q=new Quest();q.load(id);Area a=q.area;Piece p=a.pad;
            if(p==null)continue;
            ramps++;q.danger.grace=300;
            q.at(p.tx,0,p.tz);q.brake=true;ticks(q,30);
            assertEquals(NAMES[id],-1,q.support);assertFalse(p.placed);
            // Move from the actual start along the aisle, then steer towards the outline.
            q.at(p.x,0,p.z-.78f);aim(q,p.x,p.z);q.grip(true);ticks(q,20);
            assertSame(NAMES[id],p,q.held);
            boolean turned=false;
            for(int step=0;step<80&&!p.placed;step++){
                assertSame(NAMES[id]+" step "+step,p,q.held);
                if(q.z>p.tz-.05f)turned=true;
                aim(q,turned?p.tx:p.startX,p.tz+.07f);
                q.brake=false;q.push(step%2,.70f,true);ticks(q,22);
                q.brake=true;ticks(q,35);
            }
            assertTrue(NAMES[id]+" "+p.x+","+p.z+" -> "+p.tx+","+p.tz,p.placed);assertNull(q.held);
            q.grip(false);q.reset();assertTrue(p.placed);
            Quest restored=new Quest();assertTrue(restored.restore(q.save()));assertTrue(restored.area.pad.placed);
        }
        assertEquals(11,ramps);
    }
    @Test public void h3RetainsCargoAndDockedRampsAndResetsLooseOnes(){
        Quest q=new Quest();q.area.pad.seat();q.area.reached=true;q.strokes=19;
        q.area.drive.at(-.74f,0,1.05f);
        q.house.areas[4].pad.at(1.50f,0,2.20f);
        q.area.export.at(.39f,.954f,-1.17f);
        String old=q.save().replaceFirst("H4","H3").replaceFirst(",19,0,",",19,8,");
        Quest b=new Quest();assertTrue(b.restore(old));
        assertEquals(19,b.strokes);assertTrue(b.area.reached);assertTrue(b.area.pad.placed);
        assertEquals(b.area.pad.tz,b.area.pad.z,.0001);
        assertEquals(b.area.summit.h,b.area.export.y-b.area.export.r,.0001);
        assertEquals(-.74f,b.area.drive.x,.0001f);
        Piece loose=b.house.areas[4].pad;
        assertFalse(loose.placed);assertEquals(loose.startZ,loose.z,0);
    }
    @Test public void theRampCannotLaunchOrAccelerateThePlayerUnderBrake(){
        Quest q=new Quest();Piece p=q.area.pad;p.seat();
        q.at(p.tx,WEDGE_H*.5f,p.tz);q.brake=true;ticks(q,240);
        assertEquals(p.tz,q.z,.0001);assertEquals(WEDGE_H*.5f,q.y-q.r,.0001);
        assertEquals(0,q.vy,0);assertEquals(0,q.vz,0);
        q.brake=false;
        for(int i=0;i<120;i++){
            float y=q.y;ticks(q,1);
            assertTrue(q.ground);assertTrue(q.y<=y+.00001f);assertEquals(0,q.vy,0);
        }
        assertTrue(q.z>p.tz+.42f);
    }
    @Test public void h2UpgradeKeepsSolvedClimbsAndRepositionsOldShelfCargo(){
        Quest q=new Quest();q.area.reached=true;q.area.drive.seat();
        q.area.export.at(.39f,.528f,-1.27f);
        String old=q.save().replaceFirst("H4","H2");
        for(int i=0;i<11*4;i++)old=old.substring(0,old.lastIndexOf(','));
        Quest b=new Quest();assertTrue(b.restore(old));
        assertTrue(b.area.pad.placed);assertTrue(b.area.drive.placed);assertTrue(b.area.reached);
        assertFalse(b.house.areas[4].pad.placed);
        assertEquals(b.area.summit.h+b.area.export.r,b.area.export.y,.001f);
        assertTrue(b.save().startsWith("H4,"));
    }
}
