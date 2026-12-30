package io.github.eljah.hamsphere;

import org.junit.Test;

import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;

/** Headless playthroughs use only the player's controls, including the way to the next room. */
public class QuestTest {
    private final Quest q=new Quest();
    private float dt=1f/60;
    private int hand;
    private float nextStroke,highest,mostSpin;

    private void frame(){
        q.advance(dt);
        highest=Math.max(highest,q.y);
        mostSpin=Math.max(mostSpin,Math.max(Math.abs(q.spin),Math.abs(q.bank)));
        assertTrue(Float.isFinite(q.x)&&Float.isFinite(q.y)&&Float.isFinite(q.z));
        assertTrue(q.y>=q.radius()-.001f);
    }

    private String state(){
        return "room="+q.room+", stage="+q.stage+", pos="+q.x+","+q.y+","+q.z+
            ", goal="+q.objective+", time="+q.clock;
    }

    private void waitFor(BooleanSupplier condition,float seconds){
        for(int i=0;i<seconds/dt&&!condition.getAsBoolean();i++)frame();
        assertTrue(state(),condition.getAsBoolean());
    }

    private void stop(){
        q.brake=true;
        for(int i=0;i<.3f/dt;i++)frame();
        q.brake=false;
    }

    // Turn at most as fast as the VR stick, then take alternating steps at 5 Hz.
    private void follow(){
        int room=q.room,stage=q.stage;
        for(int i=0;i<14/dt;i++){
            if(q.room!=room||q.stage!=stage||q.canUse||q.won){
                q.brake=false;
                return;
            }
            float angle=q.bearing();
            q.yaw+=Math.max(-1.74f*dt,Math.min(1.74f*dt,angle));
            q.brake=Math.abs(angle)>.16f;
            if(!q.brake&&q.clock>=nextStroke){
                q.paw(hand);
                hand=1-hand;
                nextStroke=q.clock+.2f;
            }
            frame();
        }
        fail("Target never reached: "+state());
    }

    private void leave(int room){
        assertTrue(state(),q.doorOpen());
        assertEquals((1<<(room+1))-1,q.loot);
        if(room==1)waitFor(()->q.room==2,4); // no input on the gravity ramp
        else follow();
        assertEquals(state(),room+1,q.room);
        assertFalse(q.doorOpen());
        assertEquals(0,q.stage);
    }

    private void interact(){
        assertTrue(state(),q.canUse);
        q.use();
        assertTrue(state(),q.locked);
        assertFalse(q.canUse);
    }

    @Test public void onePressCannotSustainMotion(){
        float start=q.z;
        q.use();
        waitFor(()->q.clock>1,2);
        assertEquals(start,q.z,0);
        q.paw(0);
        q.paw(1); // same frame
        waitFor(()->q.clock>5,5);
        assertEquals(1,q.strokes);
        assertTrue(q.z<start);
        assertTrue(Math.abs(q.vz)<.01f);
        assertEquals(0,q.stage);
        assertEquals(0,q.loot);
    }

    @Test public void brakeStopsTheSphereAndResetClearsMotion(){
        q.paw(1);
        waitFor(()->q.clock>.15f,1);
        float before=q.z;
        stop();
        assertEquals(0,q.vz,.001f);
        assertTrue(before-q.z<.06f);
        q.reset();
        assertEquals(3.05f,q.z,.001f);
        assertEquals(0,q.turns,0);
        assertFalse(q.locked);
    }

    @Test public void furnitureStopsTheBallEvenAtLowFrameRates(){
        dt=1f/15;
        float stopX=Float.POSITIVE_INFINITY;
        for(float[] box:q.obstacles){
            if(box[0]>0&&Math.abs(q.z-box[1])<box[3]*.5f+q.radius())
                stopX=Math.min(stopX,box[0]-box[2]*.5f-q.radius());
        }
        assertTrue("A table should stand to the right of spawn",Float.isFinite(stopX));
        for(int i=0;i<15;i++){
            q.yaw+=(float)Math.PI/30;
            frame();
        }
        float furthest=0;
        for(int i=0;i<72;i++){
            if(i%3==0)q.paw((i/3)%2);
            frame();
            furthest=Math.max(furthest,q.x);
            assertTrue(q.x<=stopX+.001f);
        }
        assertEquals(stopX,furthest,.005f);
        assertEquals(0,q.stage);
    }

    @Test public void fullRunWithMistakesAndRecovery(){
        play(true);
    }

    @Test public void comfortRunWithoutMistakes(){
        dt=1f/90;
        q.rolling=false;
        play(false);
        assertEquals(0,mostSpin,0);
    }

    private void play(boolean mistakes){
        follow(); // ball to puppy
        assertEquals(1,q.stage);
        waitFor(()->q.stage==2,3);
        assertTrue(q.petZ<0);
        follow(); // clockwork key
        leave(0);

        q.use(); // cannot start the train before finding the carrot
        assertEquals(0,q.stage);
        follow();
        assertEquals(1,q.stage);
        stop();
        follow();
        interact();
        int strokes=q.strokes;
        q.paw(1);
        assertEquals(strokes,q.strokes);
        waitFor(()->q.stage==4,6);
        assertEquals(1,q.train(),0);
        assertTrue(highest>.75f);
        leave(1);
        if(q.rolling)assertTrue("Ramp should turn the horizon",mostSpin>1);

        highest=0;
        follow(); // seesaw
        interact();
        waitFor(()->q.stage==2,2);
        assertTrue(q.vy>0);
        waitFor(()->q.stage==3,2);
        assertTrue(highest>1);
        assertEquals(Quest.R,q.y,.001f);
        follow(); // bell
        leave(2);

        follow();
        interact();
        if(mistakes){
            q.paw(0);
            assertEquals(1,q.note);
            q.paw(0);
            assertEquals(Quest.FAIL,q.sound);
            assertEquals(0,q.note);
            assertTrue(q.locked);
            assertEquals(7,q.loot);
        }
        for(int note:new int[]{0,1,1,0}){
            for(int i=0;i<.24f/dt;i++)frame();
            q.paw(note);
        }
        assertEquals(2,q.stage);
        waitFor(()->!q.locked,3);
        follow(); // feather
        leave(3);

        follow(); // lure cat to the basket
        interact();
        waitFor(()->q.stage==2,6);
        assertTrue(q.y>2);
        assertFalse(q.free);
        follow(); // roll off the wardrobe
        assertEquals(3,q.stage);
        assertFalse(q.free);
        waitFor(()->q.free,2);
        assertEquals(.045f,q.radius(),.001f);
        if(mistakes){
            float landingX=q.x,landingZ=q.z;
            waitFor(()->q.misses==1,8);
            assertEquals(Quest.FAIL,q.sound);
            assertEquals(landingX,q.x,.01f);
            assertEquals(landingZ,q.z,.01f);
            assertTrue(q.free);
        }
        follow();
        assertTrue(state(),q.won);
        assertEquals(mistakes?1:0,q.misses);
        assertEquals(15,q.loot);
        q.use();
        assertFalse(q.won);
        assertFalse(q.free);
        assertEquals(0,q.room);
        assertEquals(0,q.misses);
        assertEquals(0,q.loot);
    }
}
