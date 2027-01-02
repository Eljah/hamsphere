package io.github.eljah.hamsphere;

import org.junit.Test;
import static org.junit.Assert.*;
import static java.lang.Math.*;

/** LOCAL-space hand displacements in metres. No buttons enter this model. */
public class PawDriveTest {
    private final PawDrive drive=new PawDrive();
    private final float[] h={0,1.58f,0,0,0,0,1,1},l=h.clone(),r=h.clone();
    private int starts;

    private void sample(float dt){
        drive.tick(dt);
        drive.tracked(h,l,r);
    }
    private void position(float[] p,double forward,double drop){
        double s=2*h[4]*h[6],c=1-2*h[4]*h[4],lateral=p==l?-.20:.20;
        p[0]=(float)(h[0]+c*lateral-s*forward);
        p[1]=(float)(h[1]-drop);
        p[2]=(float)(h[2]-s*lateral-c*forward);
    }
    private void reach(float[] p,double t){position(p,.49-.34*t,.25+.19*t);}
    private float pull(int hand){
        float amount=drive.take(hand);
        assertTrue(amount>=0&&amount<=1.101f);
        if(drive.began(hand)){starts++;assertTrue(amount>0);}
        return amount;
    }
    private float cycle(int hz,boolean back){
        float impulse=0;
        int count=round(.30f*hz);
        for(int i=0;i<=count;i++){
            double t=(double)i/count;
            reach(l,back?1-t:t);sample(1f/hz);
            impulse+=pull(0);assertEquals(0,pull(1),0);
        }
        return impulse;
    }

    @Test public void backwardContactContributesAtEachFrameRateAndWorksSeated(){
        r[7]=0;
        for(int fps:new int[]{30,60,72,90,120,144})for(float seated:new float[]{.95f,1.65f}){
            drive.reset();h[1]=seated;starts=0;
            assertEquals(1.10f,cycle(fps,false),.012f);
            assertEquals(1,starts);
            assertEquals(0,cycle(fps,true),0);
            assertEquals(1.10f,cycle(fps,false),.012f);
            assertEquals(2,starts);
        }
    }

    @Test public void partialPullAcceleratesBeforeCompletionAndThenCoasts(){
        float amount=0;
        for(int i=0;i<=12;i++){
            reach(l,i/24.);sample(1f/72);amount+=pull(0);
        }
        assertTrue(amount>.25f&&amount<.65f);
        assertEquals(1,starts);
        assertTrue(drive.progress(0)>.3f&&drive.progress(0)<.7f);
        for(int i=0;i<500;i++){
            sample(1f/72);assertEquals(0,pull(0),0);
        }
        assertEquals(1,starts);
    }

    @Test public void independentPawsCanAlternateOrWorkTogether(){
        float a=0,b=0;
        for(int i=0;i<=72;i++){
            int phase=i==72?2:i/24;
            double t=(i-phase*24)/24.;
            reach(l,phase==1?1-t:t);
            reach(r,phase==0?0:phase==1?t:1-t);
            sample(1f/90);a+=pull(0);b+=pull(1);
        }
        assertEquals(2.2f,a,.02f);assertEquals(1.1f,b,.01f);assertEquals(3,starts);
        drive.reset();starts=0;a=b=0;
        for(int i=0;i<=30;i++){
            reach(l,i/30.);reach(r,i/30.);sample(.01f);a+=pull(0);b+=pull(1);
        }
        assertEquals(1.1f,a,.01f);assertEquals(a,b,.0001f);assertEquals(2,starts);
    }

    @Test public void descendingOnlyOnTheLowerArcAlsoPushes(){
        float a=0,b=0;
        for(int i=0;i<=30;i++){
            position(l,.44,.19+.010*i);position(r,.48-.011*i,.38);
            sample(.01f);a+=pull(0);b+=pull(1);
        }
        assertTrue(a>.42);assertTrue(b>.52);
        assertEquals(2,starts);
    }

    @Test public void bodyYawKeepsTheSamePropulsion(){
        for(double yaw:new double[]{-.85,PI/2,PI,-2.6}){
            drive.reset();h[4]=(float)sin(yaw/2);h[6]=(float)cos(yaw/2);
            assertEquals(1.1f,cycle(72,false),.012f);
        }
    }

    @Test public void noPropulsionFromTurningOrLeaningWithIdleControllers(){
        reach(l,0);reach(r,.5);
        for(int i=0;i<500;i++){
            double a=i*.05;
            h[0]=.21f*(float)sin(a);h[1]=1.57f+.14f*(float)cos(a);h[2]=.13f*(float)cos(a*1.4);
            h[4]=(float)sin(1.4*sin(a));h[6]=(float)cos(1.4*sin(a));
            sample(.012f);assertEquals(0,pull(0)+pull(1),0);
        }
        assertEquals(0,starts);
    }

    @Test public void noPropulsionFromMovingWholeTrackingSpace(){
        for(int i=0;i<720;i++){
            double a=i*.016;
            h[0]=(float)sin(a);h[1]=1.45f+.15f*(float)cos(a*3);h[2]=(float)cos(a);
            h[4]=(float)sin(a);h[6]=(float)cos(a);
            reach(l,.4);reach(r,.1);
            sample(1f/90);assertEquals(0,pull(0)+pull(1),0);
        }
    }

    @Test public void noPropulsionFromWristTwistsTrackingNoiseOrSidewaysMotion(){
        for(int i=0;i<1500;i++){
            double phase=i*.12;
            position(l,.41+.005*sin(phase),.31+.005*cos(phase));
            l[5]=(float)sin(phase);l[6]=(float)cos(phase);
            reach(r,.4);r[0]+=.17f*(float)sin(phase);
            sample(.01f);assertEquals(0,pull(0)+pull(1),0);
        }
    }

    @Test public void radialHighAndBehindBodyMovementsCannotPush(){
        for(int i=0;i<=100;i++){
            double a=i/100.;
            position(l,.5-.28*a,.5-.28*a);
            position(r,.5-.4*a,.10);
            sample(.01f);assertEquals(0,pull(0)+pull(1),0);
        }
        for(int i=0;i<=100;i++){
            position(l,-.09,.27+.002*i);position(r,.2,.09);
            sample(.01f);assertEquals(0,pull(0)+pull(1),0);
        }
    }

    @Test public void losingOneControllerDoesNotCancelTheOtherAndCannotBankDistance(){
        float b=0;
        for(int i=0;i<=30;i++){
            reach(r,i/30.);
            l[7]=(i>0&&i<26)?0:1;reach(l,i<25?0:1);
            sample(.01f);assertEquals(0,pull(0),0);b+=pull(1);
        }
        assertEquals(1.1f,b,.01f);assertEquals(1,starts);
    }
    @Test public void droppedFrameTrackingJumpAndInvalidDataNeverInjectSpeed(){
        for(int i=0;i<7;i++){
            reach(l,0);sample(.02f);
            if(i==0)drive.reset();
            if(i==1)drive.tick(.12f);
            if(i==2){drive.tick(.01f);drive.tracked(h,null,new float[1]);}
            if(i==3){l[2]=Float.NaN;sample(.01f);}
            reach(l,i==4?1:.35);
            sample(i==5?.23f:i==6?0:.01f);
            assertEquals(0,pull(0),0);
        }
        assertEquals(0,starts);
    }

    private float screenFrame(){
        drive.tick(.016f);
        return pull(0)+pull(1);
    }
    @Test public void pointerCanResetOnTheForwardTravelWithoutReleasing(){
        drive.start(0,.4f);
        float sum=0;
        for(int pass=0;pass<3;pass++){
            for(int i=1;i<=24;i++){
                drive.draw(0,.4f+.135f*i/24);
                sum+=screenFrame();
            }
            assertEquals(-1,drive.offsetY(0),.001);
            assertEquals(1,drive.weight(0),0);
            assertEquals(0,drive.weight(1),0);
            for(int i=23;i>=0;i--){
                drive.draw(0,.4f+.135f*i/24);assertEquals(0,screenFrame(),0);
            }
        }
        drive.finish(0);
        assertEquals(3.3f,sum,.001f);assertEquals(3,starts);
        for(int i=0;i<100;i++)assertEquals(0,screenFrame(),0);
        assertEquals(0,drive.weight(0),0);
    }

    @Test public void tapsHoldsAndTinyPointerShakesAreNotStrokes(){
        for(int i=0;i<40;i++){
            drive.start(i%2,.75f);drive.finish(i%2);assertEquals(0,screenFrame(),0);
        }
        drive.start(1,.75f);
        for(int i=0;i<500;i++){
            drive.draw(1,.75f+.004f*(float)sin(i*.16f));
            assertEquals(0,screenFrame(),0);
        }
        drive.draw(1,Float.NaN);drive.draw(1,.95f);assertEquals(0,screenFrame(),0);
    }

    @Test public void coalescedEventsAndConcurrentTouchesAreIndependent(){
        drive.start(0,.12f);drive.start(1,.43f);
        drive.draw(0,.255f);
        for(int i=1;i<=800;i++)drive.draw(1,.43f+.135f*i/800);
        drive.finish(0);drive.draw(0,.99f);drive.finish(1);
        float total=0;
        for(int frame=0;frame<30;frame++)total+=screenFrame();
        assertEquals(2.2f,total,.002f);
        assertEquals(2,starts);
    }

    @Test public void resetAndModeChangeClearUnspentMotion(){
        drive.start(0,.3f);drive.draw(0,.6f);drive.reset();
        assertEquals(0,screenFrame(),0);
        drive.start(1,.3f);drive.draw(1,.6f);reach(l,0);reach(r,0);sample(.016f);
        assertEquals(0,pull(0)+pull(1),0);
        assertEquals(0,drive.weight(1),0);
    }
}
