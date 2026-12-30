package io.github.eljah.hamsphere;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.*;

/** Scene builder. Metres, +Y up, local transforms. One non-indexed draw per layer. */
public final class Geo implements Disposable {
    public static final int WOOD=1<<24, CLOTH=2<<24, METAL=3<<24, GLOW=4<<24,
            WALL=5<<24, TILE=6<<24, FLOOR=7<<24, FUR=8<<24;
    private final Matrix4[] stack=new Matrix4[40];
    private int level;
    private Matrix4 m;
    private float[] data=new float[32768];
    private int size, count;
    private Mesh mesh;
    private int sides=12;
    private final Vector3 a=new Vector3(),b=new Vector3(),c=new Vector3(),d=new Vector3(),normal=new Vector3(),edge=new Vector3();
    private final Vector3 dir=new Vector3();
    private final Quaternion q=new Quaternion();
    private final Vector3[] points=new Vector3[130], normals=new Vector3[130];
    private static final float[][] COS=new float[65][], SIN=new float[65][];
    static {
        for(int j=3;j<=64;j++){
            COS[j]=new float[j+1]; SIN[j]=new float[j+1];
            for(int i=0;i<=j;i++){
                COS[j][i]=MathUtils.cos(MathUtils.PI2*i/j);
                SIN[j][i]=MathUtils.sin(MathUtils.PI2*i/j);
            }
        }
    }
    public Geo(){
        for(int i=0;i<stack.length;i++)stack[i]=new Matrix4();
        for(int i=0;i<points.length;i++){points[i]=new Vector3();normals[i]=new Vector3();}
        m=stack[0];
    }
    public void clear(){size=level=0;m=stack[0].idt();sides=12;}
    public void push(){m=stack[++level].set(m);}
    public void pop(){m=stack[--level];}
    public void move(float x,float y,float z){m.translate(x,y,z);}
    public void scale(float x,float y,float z){m.scale(x,y,z);}
    public void rx(float deg){m.rotate(Vector3.X,deg);}
    public void ry(float deg){m.rotate(Vector3.Y,deg);}
    public void rz(float deg){m.rotate(Vector3.Z,deg);}
    public void rotate(Quaternion rot){m.rotate(rot);}
    public void detail(int n){sides=MathUtils.clamp(n,3,64);}
    private float color(int col){
        int mat=(col>>>24);
        return NumberUtils.intToFloatColor(((mat+1)<<27)|((col&255)<<16)|(col&65280)|((col>>16)&255));
    }
    private void vertex(Vector3 p,Vector3 n,float col){
        if(size+7>data.length){
            float[] more=new float[data.length*2];System.arraycopy(data,0,more,0,size);data=more;
        }
        data[size++]=p.x;data[size++]=p.y;data[size++]=p.z;
        data[size++]=n.x;data[size++]=n.y;data[size++]=n.z;data[size++]=col;
    }
    private void face(Vector3 v1,Vector3 v2,Vector3 v3,Vector3 v4,float col){
        normal.set(v2).sub(v1).crs(edge.set(v3).sub(v1)).nor();
        vertex(v1,normal,col);vertex(v2,normal,col);vertex(v3,normal,col);
        if(v4!=null){vertex(v1,normal,col);vertex(v3,normal,col);vertex(v4,normal,col);}
    }
    public void tri(float ax,float ay,float az,float bx,float by,float bz,float cx,float cy,float cz,int col){
        face(a.set(ax,ay,az).mul(m),b.set(bx,by,bz).mul(m),c.set(cx,cy,cz).mul(m),null,color(col));
    }
    public void box(float x,float y,float z,float w,float h,float dep,int col){
        float f=color(col);
        for(int i=0;i<8;i++)points[i].set(x+((i&1)==0?-.5f:.5f)*w,y+((i&2)==0?-.5f:.5f)*h,z+((i&4)==0?-.5f:.5f)*dep).mul(m);
        quad(0,2,3,1,f);quad(4,5,7,6,f);quad(2,6,7,3,f);quad(0,1,5,4,f);quad(0,4,6,2,f);quad(1,3,7,5,f);
    }
    private void quad(int i,int j,int k,int l,float f){face(points[i],points[j],points[k],points[l],f);}
    private void vert(int i,float f){vertex(points[i],normals[i],f);}
    public void ell(float x,float y,float z,float rx,float ry,float rz,int col){
        float f=color(col);
        int rows=Math.max(3,sides/2);
        for(int j=0;j<=rows;j++){
            float phi=(j/(float)rows-.5f)*MathUtils.PI;
            float s=MathUtils.sin(phi), r=MathUtils.cos(phi);
            int base=(j&1)*65, prev=65-base;
            for(int i=0;i<=sides;i++){
                float u=COS[sides][i]*r, v=SIN[sides][i]*r;
                int k=base+i,l=prev+i;
                points[k].set(x+u*rx,y+s*ry,z+v*rz).mul(m);
                normals[k].set(u/Math.max(.000001f,rx),s/Math.max(.000001f,ry),v/Math.max(.000001f,rz)).rot(m).nor();
                if(j>0&&i>0){
                    if(j>1){vert(l-1,f);vert(k-1,f);vert(l,f);}
                    if(j<rows){vert(k-1,f);vert(k,f);vert(l,f);}
                }
            }
        }
    }
    public void cyl(float x,float y,float z,float radius,float h,int col){cone(x,y,z,radius,radius,h,col);}
    public void cone(float x,float y,float z,float rb,float rt,float h,int col){
        float f=color(col);
        a.set(x,y-h*.5f,z).mul(m); b.set(x,y+h*.5f,z).mul(m);
        for(int i=0;i<=sides;i++){
            float u=COS[sides][i],v=SIN[sides][i];
            points[i].set(x+u*rb,y-h*.5f,z+v*rb).mul(m);
            points[65+i].set(x+u*rt,y+h*.5f,z+v*rt).mul(m);
            normals[i].set(u*h,rb-rt,v*h).rot(m).nor();normals[i+65].set(normals[i]);
            if(i>0){
                if(rb>0){face(a,points[i-1],points[i],null,f);vert(i-1,f);vert(i+64,f);vert(i,f);}
                if(rt>0){face(b,points[i+65],points[i+64],null,f);vert(i+64,f);vert(i+65,f);vert(i,f);}
            }
        }
    }
    public void rod(float ax,float ay,float az,float bx,float by,float bz,float r,int col){
        dir.set(bx-ax,by-ay,bz-az);
        float len=dir.len();if(len<.000001f)return;
        push();move((ax+bx)*.5f,(ay+by)*.5f,(az+bz)*.5f);
        dir.scl(1f/len);
        if(dir.y<-.999999f)rx(180);else rotate(q.setFromCross(Vector3.Y,dir));
        cyl(0,0,0,r,len,col);pop();
    }
    public int triangles(){return size/21;}
    public void upload(boolean fixed){
        if(level!=0)throw new IllegalStateException("Unbalanced model transforms");
        count=size/7;
        if(count==0)return;
        if(mesh==null||count>mesh.getMaxVertices()){
            if(mesh!=null)mesh.dispose();
            mesh=new Mesh(fixed,fixed?count:count+count/3,0,VertexAttribute.Position(),VertexAttribute.Normal(),VertexAttribute.ColorPacked());
        }
        mesh.setVertices(data,0,size);
        if(fixed)data=new float[1024];
        size=0;
    }
    public void render(com.badlogic.gdx.graphics.glutils.ShaderProgram shader){
        if(count>0)mesh.render(shader,GL20.GL_TRIANGLES,0,count);
    }
    public void dispose(){if(mesh!=null)mesh.dispose();}
}
