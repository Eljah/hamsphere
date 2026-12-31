package io.github.eljah.hamsphere;

import org.junit.Test;
import static java.lang.Math.*;
import static org.junit.Assert.*;
import static io.github.eljah.hamsphere.House.*;

/** Inputs and collisions drive the simulation. Fixtures isolate individual puzzle stages. */
public class QuestTest {
    static void ticks(Quest q,int steps){
        for(int i=0;i<steps;i++)q.advance(Quest.STEP);
    }
    static void aim(Quest q,float x,float z){q.yaw=(float)atan2(x-q.x,q.z-z);}
    static void walk(Quest q,int steps){
        for(int i=0;i<steps;i++){q.paw(i%2);ticks(q,20);}
    }
    static void circle(Quest q){
        Windmill w=new Windmill();
        for(int i=0;i<4;i++){w.tick(.16f);assertFalse(w.key(i));}
        w.tick(.16f);
        assertTrue(w.key(0));assertTrue(q.vault());assertFalse(q.vault());
    }
    @Test public void proximityAndJournalNeverCollectCargo(){
        Quest q=new Quest();
        Piece p=q.area.drive;
        q.at(0,0,p.z+.268f);ticks(q,200);
        q.book();float t=q.clock;walk(q,5);
        assertEquals(t,q.clock,0);assertFalse(q.vault());q.book();
        assertEquals(0,p.x,0);assertEquals(p.startZ,p.z,0);assertFalse(p.placed);
        assertEquals(0,q.strokes);assertEquals(0,q.cleared);
    }
    @Test public void pushAtAnAngleSeatsOnlyTheMatchingBody(){
        Quest q=new Quest();Piece p=q.area.drive;
        q.at(.29f,0,2.34f);aim(q,p.tx,p.tz);
        for(int i=0;i<18;i++){
            q.paw(i%2); ticks(q,20);
            assertTrue(q.distance(p.x,p.z)>=.253f);
        }
        assertTrue(p.placed);assertEquals(1,q.area.done());
        assertFalse(q.house.unlocked(1));assertFalse(q.house.complete(0));
        q.reset();assertTrue(p.placed);assertEquals(p.tx,p.x,0);
        Piece wrong=q.area.sockets.get(1);
        wrong.at(p.tx,0,p.tz);ticks(q,20);
        assertFalse(wrong.placed);assertTrue(dist(wrong.x,wrong.z,p.x,p.z)>.205f);
    }
    @Test public void heavierCargoAcceleratesMoreSlowlyAndConservesMomentum(){
        Quest q=new Quest();
        float light=0;
        for(Piece p:new Piece[]{q.area.drive,q.house.areas[2].drive}){
            q.at(0,0,0);q.vx=1;
            p.at(.207f,0,0);
            Physics.contact(q,p);
            assertEquals(q.mass,q.mass*q.vx+p.mass*p.vx,.0001f);
            assertTrue(p.vx>0);
            if(light==0)light=p.vx;else assertTrue(light>p.vx);
        }
    }
    @Test public void allClimbsReachTheirRealSummitsUsingFullTurns(){
        Quest q=new Quest();int rooms=0;
        for(Area a:q.house.areas){
            if(a.kind==0)continue;
            rooms++;q.load(a.id);q.danger.grace=600;q.brake=true;
            for(Piece p:a.sockets)p.seat();
            q.reindex();
            for(int i=0;i<a.surfaces.size();i++){
                Surface s=a.surfaces.get(i);
                if(i==0){
                    if(a.pad!=null){a.pad.seat();q.at(a.pad.x,0,a.pad.z);}
                    else q.at(s.x,0,s.z+(s.type==BOARD||s.type==WAGON?0:s.type==INCLINE?1.29f:.94f));
                    ticks(q,5);
                }
                if(s.type==WAGON)ticks(q,650);
                else if(s.type==INCLINE){
                    q.brake=false;aim(q,s.x,-1.16f);walk(q,14);q.brake=true;ticks(q,80);i++;
                }else if(s.type!=BOARD){aim(q,s.x,s.z);circle(q);ticks(q,130);}
                assertEquals(NAMES[a.id]+" step "+i,i,q.support);
            }
            assertTrue(NAMES[a.id],a.reached);assertTrue(q.ground);
        }
        assertEquals(24,rooms);
    }
    @Test public void springAndRailwayActuallyRequireTheirWeights(){
        Quest q=new Quest();q.load(1);ticks(q,650);assertEquals(.024f,q.area.wagon.h,.001f);
        q.load(2);q.at(0,0,.39f);ticks(q,5);assertEquals(0,q.support);
        circle(q);ticks(q,120);assertFalse(q.area.reached);
        q.area.drive.seat();q.at(0,0,.39f);ticks(q,5);circle(q);ticks(q,120);
        assertTrue(q.area.reached);
    }
    @Test public void rampRollsUnderGravityAndComfortOptionLeavesTrajectoryIntact(){
        Quest q=new Quest(),b=new Quest();
        for(Quest v:new Quest[]{q,b}){
            v.rolling=v==q;v.load(3);
            Surface s=v.area.surfaces.get(0);v.at(s.x,s.top(0),0);ticks(v,92);
            assertTrue(v.vz>.35f);
        }
        assertEquals(q.z,b.z,.001f);
        assertTrue(abs(q.spin)>.15f);assertEquals(0,b.spin,0);
    }
    @Test public void walkOutOfLivingRoomAndThroughOpenHallDoor(){
        Quest q=new Quest();q.yaw=(float)PI;walk(q,4);
        assertEquals(6,q.room);assertTrue(q.vx>0);
        q.at(2.23f,0,6.6f);q.yaw=(float)PI/2;walk(q,3);
        assertEquals(6,q.room);assertTrue(q.x<2.41f);
        q.at(-2.13f,0,0);q.yaw=-(float)PI/2;walk(q,3);
        assertEquals(2,q.room);assertEquals(0,q.yaw,.001f);assertTrue(q.vz<0);
    }
    @Test public void payloadRollsThroughThresholdAndUnlocksDoorOnlyWhenSeated(){
        Quest q=new Quest();Piece key=q.area.export;
        key.at(0,0,3.12f);q.at(0,0,2.77f);q.yaw=(float)PI;
        walk(q,9);assertEquals(6,key.room);assertEquals(6,q.room);assertTrue(key.x>q.x);
        assertFalse(q.house.unlocked(1));
        key.at(.45f,0,key.tz);q.at(0,0,key.tz);q.yaw=(float)PI/2;
        q.danger.grace=60;walk(q,20);
        assertTrue(key.placed);assertTrue(q.house.unlocked(1));
        q.at(2.23f,0,6.6f);q.yaw=(float)PI/2;walk(q,3);assertEquals(1,q.room);
    }
    @Test public void saveRetainsLooseCargoOnOtherSideOfDoorAndSolvedLocks(){
        Quest q=new Quest();q.house.areas[0].drive.seat();Piece key=q.area.export;
        key.at(.25f,0,3.55f);key.vz=1;ticks(q,2);assertEquals(6,key.room);
        q.known[3]=true;q.house.areas[3].notes=2;q.house.areas[2].reached=true;
        Quest b=new Quest();assertTrue(b.restore(q.save()));
        assertEquals(6,b.area.export.room);assertEquals(key.x,b.area.export.x,.001f);
        assertTrue(b.known[3]);assertTrue(b.area.drive.placed);assertTrue(b.house.areas[2].reached);
        assertEquals(2,b.house.areas[3].notes);assertFalse(b.restore("H2,1,junk"));assertEquals(0,b.room);
    }
    @Test public void sequenceResetsOnWrongFloorPlateAndPlaquesAreInOtherRooms(){
        Quest q=new Quest();int codes=0;
        for(Area a:q.house.areas)if(!a.code.isEmpty()){
            codes++;int i=a.id;assertNotEquals(i,riddleSource(i));
            q.load(riddleSource(i));q.at(riddleX(i),0,-3.40f);ticks(q,21);assertTrue(q.known[i]);
            q.load(i);int first=a.code.charAt(0)-'0';
            press(q,first);assertEquals(1,a.notes);
            press(q,3-first-(a.code.charAt(1)-'0'));assertEquals(0,a.notes);
            for(int j=0;j<a.code.length();j++)press(q,a.code.charAt(j)-'0');
            assertTrue(a.tuned());
        }
        assertEquals(17,codes);
    }
    static void press(Quest q,int i){q.at(q.area.keyX[i],0,q.area.keyZ[i]);ticks(q,2);}
    @Test public void everyLockHasReachablePrerequisites(){
        House h=new House();int pieces=0;
        assertFalse(h.unlocked(26));assertFalse(h.unlocked(13));
        // Progress only via accessible source, corridor and destination. No bypass of a closed wing.
        for(int pass=0;pass<40;pass++){
            for(Area a:h.areas)if(h.unlocked(hall(a.id))&&h.unlocked(a.id)){
                a.visited=true;
                if(!a.tuned()&&h.areas[riddleSource(a.id)].visited)a.notes=a.code.length();
                if(a.done()==a.sockets.size())a.reached=true;
            }
            for(Piece p:h.pieces)if(!p.placed&&h.areas[p.origin].visited&&h.areas[p.dest].visited){
                if(p.dest!=p.origin){
                    assertTrue(h.canCross(p,p.dest));
                    if(!hallId(p.origin))assertTrue(h.canCross(p,hall(p.origin)));
                }
                if(h.areas[p.origin].export==p&&!h.areas[p.origin].ready())continue;
                p.seat();pieces++;
            }
        }
        assertEquals(99,pieces);
        for(Area a:h.areas)if(a.kind!=0){
            assertTrue(NAMES[a.id],h.complete(a.id));
            for(Piece p:a.sockets)for(Piece other:a.sockets)if(p!=other)assertNotEquals(p.kind,other.kind);
        }
    }
    @Test public void hunterClosesInButCannotPushPiecesOrUnlockDoors(){
        Quest q=new Quest();q.load(6);
        q.at(0,0,-3.7f);q.petX=0;q.petZ=-4.45f;q.danger.grace=0;q.danger.noise=1;
        ticks(q,170);assertEquals(1,q.misses);assertFalse(q.house.unlocked(1));assertEquals(0,q.cleared);
        for(Piece p:q.house.pieces){assertFalse(p.placed);assertEquals(0,p.vx,0);assertEquals(0,p.vz,0);}
    }
    @Test public void wardrobeRequiresUninterruptedDropThenEscapeOnFoot(){
        Quest q=new Quest();q.load(26);q.danger.grace=20;
        Area a=q.area;a.reached=true;a.notes=a.code.length();
        for(Piece p:a.sockets)p.seat();
        a.pad.seat();q.at(.60f,a.summit.h,-2.69f);q.yaw=(float)PI;
        ticks(q,3);assertFalse(q.free);circle(q);ticks(q,145);
        assertFalse("The stack catches a fall on the wrong side",q.free);
        q.at(-1.14f,a.summit.h,-2.69f);q.yaw=(float)PI;
        ticks(q,3);circle(q);ticks(q,145);
        assertTrue(q.free);assertFalse(q.won);assertTrue(q.r<Quest.R);
        q.at(-1.25f,0,3.08f);q.yaw=(float)PI;walk(q,4);assertTrue(q.won);
    }
    @Test public void returningThroughDoorsPreservesHeadingAndLateralOffset(){
        for(int id=0;id<28;id++){
            if(hallId(id))continue;
            Quest q=new Quest();q.load(id);q.at(.28f,0,3.51f);q.vz=.8f;
            assertEquals(hall(id),Physics.portal(q,id));
            float angle=Physics.transfer(q,id,hall(id));
            assertEquals(doorZ(id)+side(id)*.28f,q.z,.001f);
            q.x=side(id)*2.394f;q.vx=-q.vx;
            assertEquals(id,Physics.portal(q,hall(id)));
            assertEquals(0,angle+Physics.transfer(q,hall(id),id),.001f);
            assertEquals(.28f,q.x,.001f);assertTrue(q.vz<0);
        }
    }
    @Test public void eachOfThe54LocalPiecesCanBePushedIntoItsOwnSocket(){
        int success=0;
        Quest q=new Quest();
        // Move obstructing pieces aside to test each trajectory independently.
        for(Piece p:q.house.pieces)if(p.origin==p.dest&&p.kind!=PAD){
            q.load(p.origin);q.active[0]=p;q.count=1;q.danger.grace=120;
            float d=dist(p.x,p.z,p.tx,p.tz);
            q.at(p.x+.43f*(p.x-p.tx)/d,0,p.z+.43f*(p.z-p.tz)/d);
            aim(q,p.tx,p.tz);
            for(int i=0;i<56&&!p.placed;i++)walk(q,2);
            assertTrue(p.name+" in "+NAMES[p.origin],p.placed);success++;
        }
        assertEquals(54,success);
    }
    @Test public void locksNeedThePlaqueEvenWhenThePlayerGuessesTheSequence(){
        Quest q=new Quest();q.load(24);
        for(char c:q.area.code.toCharArray())press(q,c-'0');
        assertFalse(q.area.tuned());assertEquals(0,q.area.notes);
        assertTrue(riddleSource(24)/7<24/7);
    }
    @Test public void pushingAKeyAlongTwoThresholdsNeverPutsItInAnUnrelatedRoom(){
        Quest q=new Quest();Piece shuttle=null;
        for(Piece p:q.house.pieces)if(p.origin==0&&p.dest==3)shuttle=p;
        assertNotNull(shuttle);assertFalse(q.house.canCross(shuttle,3));assertFalse(q.house.canCross(shuttle,2));
        q.house.locks[3].seat();
        shuttle.at(0,0,3.12f);q.at(0,0,2.77f);q.yaw=(float)PI;walk(q,9);
        assertEquals(6,shuttle.room);assertEquals(6,q.room);
        shuttle.at(1.73f,0,doorZ(3));q.at(1.40f,0,doorZ(3));q.yaw=(float)PI/2;walk(q,10);
        assertEquals(3,shuttle.room);assertEquals(3,q.room);
        assertFalse(shuttle.placed);
        q.reset();assertEquals(0,shuttle.room);assertTrue(q.house.unlocked(3));
    }
}
