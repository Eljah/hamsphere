package io.github.eljah.hamsphere;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Matrix4;
import org.junit.Test;
import java.io.IOException;
import java.nio.file.*;
import static org.junit.Assert.*;
import static io.github.eljah.hamsphere.HallMirror.*;

public class HallMirrorTest {
    @Test public void eachEyeLooksThroughTheSamePlaneWithOppositeParallax(){
        Vector3 p=new Vector3(X-.34f,.145f,Z);
        Vector3 image=p.cpy().mul(REFLECT);
        assertEquals(X+.34f,image.x,.00001f);
        assertEquals(0,p.dst(image.cpy().mul(REFLECT)),.00001f);
        assertTrue(REFLECT.det()<0);
        float disparity=0;
        for(int sign:new int[]{-1,1}){
            Vector3 eye=p.cpy().add(0,0,.008f*sign);
            Matrix4 vp=camera(eye,1);
            assertTrue(window(vp,eye,new Rectangle()));
            Vector3 glass=new Vector3(X,p.y,Z+sign*.004f);
            Vector3 a=image.cpy().prj(vp),b=p.cpy().prj(new Matrix4(vp).mul(REFLECT));
            assertEquals(a.x,b.x,.00001f);
            assertEquals(a.x,glass.prj(vp).x,.00001f);
            disparity-=sign*a.x;
            assertFalse(window(camera(eye,-1),eye,new Rectangle()));
        }
        assertTrue(disparity>.01f);
    }
    @Test public void mirrorScissorIsClampedEvenWhenLookingAcrossTheEdge(){
        Rectangle box=new Rectangle();
        Vector3 eye=new Vector3(0,.15f,Z);
        assertTrue(window(camera(eye,1),eye,box));
        assertTrue(box.contains(.5f,.5f));assertTrue(box.width<.5f);
        eye.x=X-.19f;
        assertTrue(window(camera(eye,1),eye,box));
        assertEquals(1f,box.width,.001f);
        Matrix4 edge=new Matrix4().setToProjection(.006f,52,73,1).mul(new Matrix4().setToLookAt(eye,eye.cpy().add(.4f,0,1),Vector3.Y));
        assertTrue(window(edge,eye,box));
        assertTrue(box.x>=0&&box.y>=0&&box.x+box.width<=1.0001f&&box.y+box.height<=1.0001f);
    }
    private static Matrix4 camera(Vector3 eye,int direction){
        return new Matrix4().setToProjection(.006f,52,73,1)
                .mul(new Matrix4().setToLookAt(eye,eye.cpy().add(direction,0,0),Vector3.Y));
    }
    @Test public void everyHallStopsTheBallInFrontOfTheGlassAndLeavesBothDoorsOpen(){
        Quest q=new Quest();
        for(int hall=6;hall<28;hall+=7){
            q.load(hall);q.at(X-.68f,0,Z);q.yaw=(float)Math.PI/2;q.danger.grace=100;
            QuestTest.walk(q,9);
            assertEquals(hall,q.room);assertTrue(q.x+q.r<X);assertTrue(q.x>X-.22f);
            for(float[] wall:q.area.obstacles)for(float z:new float[]{0,6.6f}){
                if(wall[0]<0)continue;
                assertTrue(Math.abs(wall[1]-z)>wall[3]/2+.61f);
            }
        }
    }
    @Test public void meshIsIndexedAndFitsInTheBall() throws IOException {
        Path root=Files.isDirectory(Paths.get("assets"))?Paths.get("assets"):Paths.get("../assets");
        Hamster.Data data=Hamster.decode(Files.readAllBytes(root.resolve("hamster.bin")));
        assertEquals(19512*3,data.indices.length);
        for(short i:data.indices)assertTrue(i>=0&&i<data.vertices.length/8);
        float[] v=data.vertices;
        for(int i=0;i<v.length;i+=8){
            float x=v[i],y=v[i+1]-.085f,z=v[i+2]-.22f;
            assertTrue(.125*Math.sqrt(x*x+y*y+z*z)<Quest.R);
            assertEquals(1,v[i+3]*v[i+3]+v[i+4]*v[i+4]+v[i+5]*v[i+5],.022);
            assertTrue(v[i+6]>=0&&v[i+6]<=1&&v[i+7]>=0&&v[i+7]<=1);
        }
    }
}
