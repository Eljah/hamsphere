package io.github.eljah.hamsphere;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Disposable;
import static com.badlogic.gdx.graphics.GL20.*;
import static com.badlogic.gdx.math.Matrix4.*;

/** The plane and its opening are shared by the wall, the collision proxy and both eyes. */
final class HallMirror implements Disposable {
    static final float X=2.47f, Z=5.02f, HALF=.67f, LOW=.018f, HIGH=1.48f;
    static final Matrix4 REFLECT=new Matrix4().setToTranslation(2*X,0,0).scale(-1,1,1);
    final Vector3 virtualEye=new Vector3();
    final Matrix4 reflected=new Matrix4();
    final ShaderProgram room=new ShaderProgram(Gdx.files.internal("scene.vert").readString(),
            "#define MIRROR_PASS\n"+Gdx.files.internal("scene.frag").readString());
    private final ShaderProgram silver=Renderer.program("silver.vert","silver.frag");
    private final ShaderProgram globe=Renderer.program("globe.vert","globe.frag");
    private final Mesh pane=new Mesh(true,4,0,VertexAttribute.Position(),VertexAttribute.TexCoords(0));
    private final Geo sphere=new Geo();
    private final Hamster hamster=new Hamster();
    private final Matrix4 mvp=new Matrix4();
    private final Vector3 localEye=new Vector3();
    private final Rectangle bounds=new Rectangle();
    private int vx,vy,width,height;
    private boolean webXR;

    HallMirror(){
        if(!room.isCompiled())throw new IllegalStateException(room.getLog());
        pane.setVertices(new float[]{
            X,LOW,Z-HALF,0,0,  X,LOW,Z+HALF,1,0,
            X,HIGH,Z-HALF,0,1, X,HIGH,Z+HALF,1,1
        });
        sphere.detail(48);sphere.ell(0,0,0,1,1,1,0xffffff);sphere.upload(true);
    }

    /** Conservative homogeneous rectangle/frustum test, also when the eye looks
     * across an edge. In particular we cannot just test the centre or divide by w. */
    static boolean window(Matrix4 vp,Vector3 eye,Rectangle out){
        if(eye.x>=X)return false;
        float[] m=vp.val;
        int common=63;
        float x0=1,x1=-1,y0=1,y1=-1;
        for(int i=0;i<4;i++){
            float y=(i&1)==0?LOW:HIGH,z=(i&2)==0?Z-HALF:Z+HALF;
            float cx=m[M00]*X+m[M01]*y+m[M02]*z+m[M03];
            float cy=m[M10]*X+m[M11]*y+m[M12]*z+m[M13];
            float cz=m[M20]*X+m[M21]*y+m[M22]*z+m[M23];
            float w=m[M30]*X+m[M31]*y+m[M32]*z+m[M33];
            if(w<=.00001f){
                // A cut across the eye plane can span either edge of the viewport.
                x0=y0=-1;x1=y1=1;
            }else{
                x0=Math.min(x0,cx/w);x1=Math.max(x1,cx/w);
                y0=Math.min(y0,cy/w);y1=Math.max(y1,cy/w);
            }
            common&=(cx< -w?1:0)|(cx>w?2:0)|(cy< -w?4:0)|(cy>w?8:0)|(cz< -w?16:0)|(cz>w?32:0);
        }
        if(common!=0)return false;
        x0=Math.max(-1,x0);y0=Math.max(-1,y0);
        x1=Math.min(1,x1);y1=Math.min(1,y1);
        out.set((1+x0)*.5f,(1+y0)*.5f,(x1-x0)*.5f,(y1-y0)*.5f);
        return out.width>0&&out.height>0;
    }

    void pose(Quest s,float[] head,float[] left,float[] right,PawDrive wind){
        webXR=head!=null&&Gdx.app.getType()==com.badlogic.gdx.Application.ApplicationType.WebGL;
        hamster.pose(s,head,left,right,wind);
    }
    private void surface(Matrix4 vp){
        silver.bind();silver.setUniformMatrix("u_mvp",vp);pane.render(silver,GL_TRIANGLE_STRIP);
    }

    /** Use the depth buffer as an aperture. The XR runtime owns the bound target
     * and each eye's scissor. Never switch targets or require stencil. */
    boolean begin(Matrix4 vp,Vector3 eye,int x,int y,int w,int h){
        if(!window(vp,eye,bounds))return false;
        vx=x;vy=y;width=w;height=h;
        reflected.set(vp).mul(REFLECT);
        virtualEye.set(eye).mul(REFLECT);
        Gdx.gl.glClearDepthf(0);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glClearDepthf(1);
        // Reject off-pane fragments early on tile GPUs. Keep one pixel for rounding.
        int x0=Math.max(0,(int)(bounds.x*w)-1),y0=Math.max(0,(int)(bounds.y*h)-1);
        int x1=Math.min(w,(int)((bounds.x+bounds.width)*w)+2);
        int y1=Math.min(h,(int)((bounds.y+bounds.height)*h)+2);
        if(!webXR)Gdx.gl.glEnable(GL_SCISSOR_TEST);
        Gdx.gl.glScissor(x+x0,y+y0,x1-x0,y1-y0);
        Gdx.gl.glDepthFunc(GL_ALWAYS);
        Gdx.gl.glDepthRangef(1,1);
        surface(vp);
        Gdx.gl.glDepthRangef(0,1);
        Gdx.gl.glDepthFunc(GL_LESS);
        return true;
    }
    void finish(Quest s,Matrix4 vp,Matrix4 ball){
        // The midpoint of a reflected player ray is on the glass. Skip the
        // portrait when even a leaned eye cannot see the ball in the opening.
        boolean portrait=Math.abs(s.z-Z)<HALF+s.r+.075f;
        if(portrait)hamster.draw(reflected,virtualEye);
        Gdx.gl.glEnable(GL_BLEND);
        Gdx.gl.glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
        if(portrait&&!s.free){
            mvp.set(reflected).translate(s.x,s.y,s.z).scale(s.r,s.r,s.r);
            globe.bind();globe.setUniformMatrix("u_mvp",mvp);
            globe.setUniformMatrix("u_ball",ball);
            globe.setUniformf("u_eye",localEye.set(virtualEye).sub(s.x,s.y,s.z).scl(1/s.r));
            sphere.render(globe);
        }
        // Keep the reflected colour. Writing the true depth of the glass here
        // allows a passing cat, a carried object or the frame to hide it.
        Gdx.gl.glScissor(vx,vy,width,height);
        if(!webXR)Gdx.gl.glDisable(GL_SCISSOR_TEST);
        Gdx.gl.glClear(GL_DEPTH_BUFFER_BIT);
        surface(vp);
        Gdx.gl.glDisable(GL_BLEND);
    }
    public void dispose(){
        pane.dispose();sphere.dispose();silver.dispose();globe.dispose();room.dispose();hamster.dispose();
    }
}
