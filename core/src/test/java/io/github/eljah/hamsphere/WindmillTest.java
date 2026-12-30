package io.github.eljah.hamsphere;

import org.junit.Test;
import static org.junit.Assert.*;
import static java.lang.Math.*;

/** Synthetic LOCAL-space poses. Movement is in metres, clocks in seconds. */
public class WindmillTest {
    static final double TAU=2*PI;
    final Windmill wind=new Windmill();
    final float[] head={0,1.58f,0,0,0,0,1,1};
    final float[] left=head.clone(),right=head.clone();

    private void arm(float[] p, int side, double phase, double radius){
        double c=1-2*head[4]*head[4],s=2*head[4]*head[6];
        double lateral=side*.21+radius*cos(phase),depth=.41+.045*cos(phase);
        p[0]=(float)(head[0]+c*lateral-s*depth);
        p[1]=(float)(head[1]-.18+radius*sin(phase));
        p[2]=(float)(head[2]-s*lateral-c*depth);
    }
    private boolean sample(double a,double b,float dt){
        arm(left,-1,a,.15);arm(right,1,b,.13);
        wind.tick(dt);return wind.tracked(head,left,right);
    }
    private int circle(int steps,int direction,float dt){
        int count=0;
        for(int i=0;i<=steps;i++)if(sample(i*TAU/steps,direction*i*TAU/steps,dt))count++;
        return count;
    }

    @Test public void eitherDirectionAndMirroredAtQuestFrameRates(){
        for(int hz:new int[]{60,72,90,120})
            for(int d:new int[]{-1,1}){
                wind.reset();
                assertEquals(1,circle(hz,d,1f/hz));
                assertEquals(1,wind.progress(),0);
                for(int i=0;i<30;i++)assertFalse(sample(0,0,1f/hz));
                assertEquals(0,wind.progress(),0);
            }
    }
    @Test public void independentPhaseAndChangingReferenceFrame(){
        int count=0;
        for(int i=0;i<=90;i++){
            double a=TAU*i/90;
            head[0]=(float)sin(a*.5);head[1]=1.65f+i*.002f;head[2]=-.007f*i;
            head[4]=(float)sin(1.12+a*.06);head[6]=(float)cos(1.12+a*.06);
            if(sample(a+.71,-a+2.2,1f/90))count++;
        }
        assertEquals(1,count);
    }
    @Test public void allowsApproachAndBriefDropouts(){
        assertFalse(sample(-.90,1.20,1f/72));
        int count=0;
        for(int i=0;i<=72;i++){
            right[7]=i>24&&i<30?0:1;
            if(sample(TAU*i/72,-TAU*i/72,1f/72))count++;
        }
        assertEquals(1,count);
    }
    @Test public void comfortableSmallCirclesMayStartAtTheCentre(){
        int count=0;
        for(int i=-1;i<=72;i++){
            double a=TAU*i/72;
            arm(left,-1,a,i<0?0:.095);arm(right,1,-a,i<0?0:.095);
            wind.tick(1f/72);
            if(wind.tracked(head,left,right))count++;
        }
        assertEquals(1,count);
    }
    @Test public void slightlySlowerSecondHandIsAllowed(){
        int count=0;
        for(int i=0;i<=105;i++){
            if(sample(TAU*min(i,72)/72,TAU*i/105,1f/72))count++;
            if(i==75){
                assertEquals(1,wind.progress(0),0);
                assertTrue(wind.progress(1)>.5f&&wind.progress(1)<1);
            }
        }
        assertEquals(1,count);
    }
    @Test public void rejectsShortArcsAndReversals(){
        for(int i=0;i<70;i++)assertFalse(sample(i*TAU/72,-i*TAU/72,1f/72));
        assertTrue(wind.progress()<1);
        for(int i=69;i>=0;i--)assertFalse(sample(i*TAU/72,-i*TAU/72,1f/72));
    }
    @Test public void bothHandsMustMoveTogether(){
        for(int i=0;i<=72;i++)assertFalse(sample(i*TAU/72,0,1f/72));
        for(int i=0;i<=72;i++)assertFalse(sample(0,i*TAU/72,1f/72));
    }
    @Test public void ignoresWristRotationAndTinyCircles(){
        for(int i=0;i<=180;i++){
            double a=i*TAU/72;
            arm(left,-1,a,0);arm(right,1,-a,.027);
            left[5]=(float)sin(a);left[6]=(float)cos(a);
            right[5]=-left[5];right[6]=left[6];
            wind.tick(1f/72);
            assertFalse(wind.tracked(head,left,right));
        }
        wind.reset();
        for(int i=0;i<=90;i++){
            arm(left,-1,i*TAU/90,.025);arm(right,1,-i*TAU/90,.023);
            wind.tick(1f/90);
            assertFalse(wind.tracked(head,left,right));
        }
    }
    @Test public void movingOnlyTheHeadCannotSubstituteForArmMovement(){
        arm(left,-1,0,0);arm(right,1,0,0);
        for(int i=0;i<=144;i++){
            head[0]=.15f*(float)sin(TAU*i/72);
            head[1]=1.55f+.15f*(float)cos(TAU*i/72);
            wind.tick(1f/72);
            assertFalse(wind.tracked(head,left,right));
        }
    }
    @Test public void longTrackingLossOrPauseCannotCompleteAStaleArc(){
        for(int i=0;i<=72;i++){
            if(i==48)wind.tick(.24f);
            assertFalse(sample(i*TAU/72,-i*TAU/72,1f/72));
        }
        wind.reset();
        for(int i=0;i<=72;i++){
            if(i==25)wind.reset();
            assertFalse(sample(i*TAU/72,-i*TAU/72,1f/72));
        }
        wind.reset();
        assertEquals(0,circle(260,1,1f/72));
    }
    @Test public void invalidOrBehindHeadPosesDoNotCount(){
        for(int i=0;i<=72;i++){
            arm(left,-1,i*TAU/72,.15);arm(right,1,i*TAU/72,.15);
            right[2]=.12f;wind.tick(1f/72);
            assertFalse(wind.tracked(head,left,right));
        }
        assertFalse(wind.tracked(head,null,right));
        assertFalse(wind.tracked(head,left,new float[2]));
        right[0]=Float.NaN;
        assertFalse(wind.tracked(head,left,right));
    }

    @Test public void pointerMirrorsOneStrokeAndFiresOnlyOnce(){
        for(int d:new int[]{1,-1}){
            wind.start();
            int count=0;
            for(int i=0;i<=100;i++){
                wind.tick(.015f);
                if(wind.draw(1.33f+.12f*(float)cos(i*TAU/60),
                        .65f+d*.10f*(float)sin(i*TAU/60)))count++;
                assertEquals(wind.progress(0),wind.progress(1),0);
                if(i==35)assertTrue(wind.weight()>.5f&&wind.progress()>.45f);
            }
            wind.finish();
            assertEquals(1,count);
        }
    }
    @Test public void pointerRejectsTinyLoopsLinesAndStaleSamples(){
        wind.start();
        for(int i=0;i<=36;i++)
            assertFalse(wind.draw(.015f*(float)cos(i*TAU/36),.015f*(float)sin(i*TAU/36)));
        wind.start();
        for(int i=0;i<=36;i++){
            float value=.25f*(float)sin(i*TAU/36);
            assertFalse(wind.draw(value,value));
        }
        wind.start();
        for(int i=0;i<=36;i++){
            if(i==25)wind.tick(3.1f);
            assertFalse(wind.draw(.13f*(float)cos(i*TAU/36),.13f*(float)sin(i*TAU/36)));
        }
    }
    @Test public void highRatePointerEventsRetainTheStartOfTheStroke(){
        wind.start();
        int count=0;
        for(int i=0;i<=2000;i++){
            wind.tick(.0005f);
            if(wind.draw(.5f+.39f*(float)cos(i*TAU/2000),
                         .5f+.39f*(float)sin(i*TAU/2000)))count++;
        }
        assertEquals(1,count);
    }
    @Test public void keyboardMustCloseFourDistinctQuarters(){
        for(int d:new int[]{1,-1}){
            wind.reset();
            for(int i=0;i<=4;i++){
                int key=(4+d*i)%4;
                assertEquals(i==4,wind.key(key));
                assertFalse(wind.key(key));
                wind.tick(.15f);
            }
        }
        wind.reset();
        for(int key:new int[]{0,1,0,1,0,2,0,1,2,3})assertFalse(wind.key(key));
        wind.tick(1.5f);
        assertFalse(wind.key(0));
        wind.reset();
        assertEquals(0,wind.progress(),0);
        assertEquals(0,wind.weight(),0);
    }
    @Test public void turnHeadAndReturnToSamePoseBeforeTwoHandJump(){
        int launches=0;
        // Two nearly identical starting points surround a glance to the side.
        // The glance broadens the projected bounding box of the older sample.
        for(int i=-5;i<=20;i++){
            double phase=PI/2+TAU*max(0,i)/20;
            double yaw=i==-1?-.45:0;
            head[4]=(float)sin(yaw/2);head[6]=(float)cos(yaw/2);
            for(float[] p:new float[][]{left,right}){
                p[0]=(float)((p==left?-1:1)*(.22-.145*cos(phase)+(i==20?.0005:0)));
                p[1]=(float)(1.24+.145*sin(phase));p[2]=-.47f;
            }
            wind.tick(.04f);
            if(wind.tracked(head,left,right))launches++;
        }
        assertEquals(1,launches);
    }
}
