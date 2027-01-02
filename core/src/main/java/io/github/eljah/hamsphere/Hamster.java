package io.github.eljah.hamsphere;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Disposable;
import static com.badlogic.gdx.math.MathUtils.*;

/** Mint's CC0 Pet Hamster. +Z is its nose, +X its left. Mesh and atlas are
 * immutable. The vertex shader poses the same body for both eyes. */
final class Hamster implements Disposable {
    private final Mesh mesh;
    private final Texture coat=new Texture(Gdx.files.internal("hamster.jpg"),true);
    private final ShaderProgram fur=Renderer.program("hamster.vert","hamster.frag");
    private final Matrix4 body=new Matrix4(),clip=new Matrix4();
    private final Quaternion orientation=new Quaternion();
    private final Vector3 facing=new Vector3(),up=new Vector3(),left=new Vector3(),right=new Vector3();
    private float pitch,tilt,heading,breath,stride;
    Hamster(){
        coat.setFilter(Texture.TextureFilter.MipMapLinearLinear,Texture.TextureFilter.Linear);
        mesh=new Mesh(true,12314,58536,VertexAttribute.Position(),VertexAttribute.Normal(),VertexAttribute.TexCoords(0));
        Data data=decode(Gdx.files.internal("hamster.bin").readBytes());
        mesh.setVertices(data.vertices);mesh.setIndices(data.indices);
    }
    static final class Data {
        final float[] vertices=new float[12314*8];
        final short[] indices=new short[58536];
    }
    private static int word(byte[] b,int n){return ((b[n]&255)<<8)|(b[n+1]&255);}
    static Data decode(byte[] b){
        if(b.length!=8+12314*13+58536*2||word(b,0)!=0x4841||word(b,2)!=0x4d31||
                word(b,4)!=12314||word(b,6)!=58536)throw new IllegalArgumentException("Invalid HAM1 asset");
        Data d=new Data();int p=8;
        for(int i=0;i<d.vertices.length;){
            for(int j=0;j<3;j++,p+=2)d.vertices[i++]=(short)word(b,p)/32767f;
            for(int j=0;j<3;j++)d.vertices[i++]=b[p++]/127f;
            for(int j=0;j<2;j++,p+=2)d.vertices[i++]=word(b,p)/65535f;
        }
        for(int i=0;i<d.indices.length;i++,p+=2)d.indices[i]=(short)word(b,p);
        return d;
    }
    // Mirror the two physical controllers relative to the face, so turning
    // with the stick and turning in the tracking space produce the same pose.
    private void paw(Vector3 out,int side,float step,float[] h,float[] ctl,PawDrive wind){
        float lift=sin(PI*step);
        float x=.04f,y=.16f*lift,z=.08f*step;
        if(h!=null&&ctl!=null&&ctl[7]>.5f){
            float dx=ctl[0]-h[0],dy=ctl[1]-h[1],dz=ctl[2]-h[2];
            float lateral=-side*(dx*cos(heading)+dz*sin(heading));
            x=clamp((lateral-.08f)*.62f,-.025f,.24f);
            y=clamp((dy+.20f)*.87f+.115f*lift,-.14f,.33f);
            z=clamp((dx*sin(heading)-dz*cos(heading)-.22f)*.66f,.04f,.32f);
        }else if(h==null&&wind!=null){
            int hand=side>0?0:1;
            float w=wind.weight(hand),dy=wind.offsetY(hand);
            y+=w*(.035f+.135f*dy);z+=w*(.08f+.09f*dy);
        }
        out.set(x*side,y,z);
    }
    void pose(Quest s,float[] h,float[] l,float[] r,PawDrive wind){
        pitch=s.look;tilt=0;heading=0;
        if(h!=null){
            orientation.set(h[3],h[4],h[5],h[6]);
            orientation.transform(facing.set(0,0,-1));orientation.transform(up.set(0,1,0));
            heading=atan2(facing.x,-facing.z);pitch=asin(clamp(facing.y,-1,1));
            tilt=atan2(up.x*cos(heading)+up.z*sin(heading),up.y);
        }
        paw(left,1,s.gripL,h,l,wind);paw(right,-1,s.gripR,h,r,wind);
        breath=sin(s.clock*3.2f);
        stride=sin((s.turns+s.sideTurns)*2.7f)*Math.min(1,Math.abs(s.vx)+Math.abs(s.vz));
        body.setToTranslation(s.x,s.y,s.z).rotate(Vector3.Y,180-s.yaw*radiansToDegrees)
            .rotate(Vector3.Z,2.8f*stride).scale(.125f,.125f,.125f);
    }
    void draw(Matrix4 reflected,Vector3 eye){
        coat.bind(2);
        fur.bind();fur.setUniformi("u_coat",2);
        fur.setUniformMatrix("u_mvp",clip.set(reflected).mul(body));
        fur.setUniformMatrix("u_body",body);fur.setUniformf("u_eye",eye);
        fur.setUniformf("u_left",left);fur.setUniformf("u_right",right);
        fur.setUniformf("u_pose",clamp(pitch,-.52f,.52f),clamp(tilt,-.55f,.55f),breath,stride);
        mesh.render(fur,GL20.GL_TRIANGLES);
    }
    public void dispose(){mesh.dispose();coat.dispose();fur.dispose();}
}
