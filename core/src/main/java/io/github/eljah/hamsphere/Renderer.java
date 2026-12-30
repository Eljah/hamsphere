package io.github.eljah.hamsphere;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.glutils.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Disposable;
import static com.badlogic.gdx.graphics.GL20.*;
import static com.badlogic.gdx.math.MathUtils.*;

final class Renderer implements Disposable {
    private final Geo home=new Geo(), actors=new Geo(), hands=new Geo();
    private final ShaderProgram scene=program("scene.vert","scene.frag"), depth=program("scene.vert","depth.frag"),glass=program("shell.vert","shell.frag");
    private final Matrix4 sun=new Matrix4(), vp=new Matrix4(), ray=new Matrix4(), ball=new Matrix4();
    private final Vector3 point=new Vector3(), pet=new Vector3(),delta=new Vector3();
    private final Mesh quad=new Mesh(true,4,0,new VertexAttribute(VertexAttributes.Usage.Position,2,"a_position"));
    private final FrameBuffer shadow;
    private Texture noise;
    private int loaded=-1;
    float targetX,targetY;
    boolean visible;
    Renderer(){
        shadow=new FrameBuffer(Pixmap.Format.RGBA8888,1536,1536,true);
        shadow.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest,Texture.TextureFilter.Nearest);
        sun.setToOrtho(-5.35f,5.35f,-4.5f,4.5f,.1f,25)
          .mul(new Matrix4().setToLookAt(new Vector3(-10,8.3f,-4),new Vector3(0,1,0),Vector3.Y));
        quad.setVertices(new float[]{-1,-1,1,-1,-1,1,1,1});
        texture();
    }
    private void texture(){
        Pixmap pix=new Pixmap(128,128,Pixmap.Format.RGBA8888);
        int seed=7451;
        for(int j=0;j<128;j++)for(int i=0;i<128;i++){
            seed=(seed*16807)%65537;int v=seed&255;
            pix.drawPixel(i,j,v*0x1010100+255);
        }
        noise=new Texture(pix,true);pix.dispose();
        noise.setFilter(Texture.TextureFilter.MipMapLinearLinear,Texture.TextureFilter.Linear);
        noise.setWrap(Texture.TextureWrap.Repeat,Texture.TextureWrap.Repeat);
    }
    private static ShaderProgram program(String v,String f){
        ShaderProgram shader=new ShaderProgram(Gdx.files.internal(v),Gdx.files.internal(f));
        if(!shader.isCompiled())throw new IllegalStateException(shader.getLog());
        return shader;
    }
    void invalidate(){loaded=-1;noise.dispose();texture();}
    void prepare(Quest s,float[] head,float[] left,float[] right,float aspect){
        if(loaded!=s.room){
            home.clear();Interiors.build(home,s.room);Props.fixed(home,s.room);
            Gdx.app.log("HamSphere",Quest.ROOMS[s.room]+" / "+home.triangles()+" triangles");
            home.upload(true);
            shadow.begin();
            Gdx.gl.glDisable(GL_BLEND);Gdx.gl.glDisable(GL_CULL_FACE);Gdx.gl.glEnable(GL_DEPTH_TEST);
            Gdx.gl.glDepthMask(true);Gdx.gl.glClearColor(1,1,1,1);Gdx.gl.glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
            depth.bind();depth.setUniformMatrix("u_mvp",sun);home.render(depth);shadow.end();loaded=s.room;
        }
        actors.clear();Props.moving(actors,s);actors.upload(false);
        if(s.room==2)pet.set(.79f,.80f,-.2f);
        else if(s.room==3)pet.set(1.15f,.724f,-.32f);
        else pet.set(s.petX,0,s.petZ);
        hands.clear();
        for(int side=-1;side<=1;side+=2){
            float f=side<0?s.gripL:s.gripR;
            float lift=sin(f*PI);
            float[] ctl=side<0?left:right;
            float px=side*Math.min(.080f,.046f*aspect),py=-.046f+.028f*lift,pz=-.096f-.009f*f;
            hands.push();
            if(head!=null&&ctl!=null&&ctl[7]>.5f){
                delta.set(ctl[0]-head[0],ctl[1]-head[1],ctl[2]-head[2]);
                if(delta.len2()>.00001f)delta.nor().scl(.115f);
                px=delta.x;py=delta.y+.012f*lift;pz=delta.z;
                hands.move(px,py,pz);
                hands.ry(-atan2(px,-pz)*radiansToDegrees);
                hands.rx(atan2(py,(float)Math.sqrt(px*px+pz*pz))*radiansToDegrees);
                hands.rz(2*atan2(ctl[5],ctl[6])*radiansToDegrees);
            }else{
                hands.move(px,py+.0014f*sin(s.clock*2.8f+side),pz);
                hands.ry(-side*22);hands.rz(side*(21+9*f));hands.rx(-12+26*f);
            }
            if(s.free)hands.scale(.72f,.72f,.72f);
            Animals.paw(hands,s.clock,side<0,f);hands.pop();
        }
        hands.upload(false);
        ball.idt().rotate(Vector3.Z,s.sideTurns*radiansToDegrees)
            .rotate(Vector3.X,s.turns*radiansToDegrees).rotate(Vector3.Y,-s.yaw*radiansToDegrees);
    }
    void draw(Quest s,Vector3 eye,Matrix4 view,Matrix4 projection,Matrix4 palmView,int width,int height){
        Gdx.gl.glViewport(0,0,width,height);
        Gdx.gl.glDisable(GL_CULL_FACE);Gdx.gl.glDisable(GL_BLEND);
        Gdx.gl.glDepthMask(true);Gdx.gl.glEnable(GL_DEPTH_TEST);Gdx.gl.glDepthFunc(GL_LESS);
        Gdx.gl.glClearColor(.79f,.89f,.98f,1);Gdx.gl.glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
        vp.set(projection).mul(view);
        point.set(s.goalX,s.goalY,s.goalZ).prj(vp);
        targetX=point.x*.5f+.5f;targetY=point.y*.5f+.5f;
        visible=point.z<1&&point.z>0&&targetX>.04f&&targetX<.96f&&targetY>.14f&&targetY<.91f;
        noise.bind(1);shadow.getColorBufferTexture().bind(0);
        scene.bind();scene.setUniformi("u_depth",0);scene.setUniformi("u_noise",1);
        scene.setUniformMatrix("u_sun",sun);scene.setUniformMatrix("u_mvp",vp);
        scene.setUniformf("u_toy",s.room==0?s.toyX:100f,0f,s.toyZ);
        scene.setUniformf("u_pet",pet);scene.setUniformf("u_eye",eye);scene.setUniformf("u_flash",s.flash);scene.setUniformf("u_hands",0);
        home.render(scene);actors.render(scene);
        Gdx.gl.glDisable(GL_DEPTH_TEST);Gdx.gl.glEnable(GL_BLEND);
        Gdx.gl.glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
        ray.set(view).setTranslation(0,0,0);ray.mulLeft(projection).inv();
        glass.bind();glass.setUniformMatrix("u_ray",ray);glass.setUniformMatrix("u_ball",ball);
        glass.setUniformf("u_free",s.free?1:0);quad.render(glass,GL_TRIANGLE_STRIP);
        Gdx.gl.glDisable(GL_BLEND);Gdx.gl.glClear(GL_DEPTH_BUFFER_BIT);Gdx.gl.glEnable(GL_DEPTH_TEST);
        scene.bind();scene.setUniformMatrix("u_mvp",vp.set(projection).mul(palmView));
        scene.setUniformf("u_hands",1);scene.setUniformf("u_eye",0,0,0);hands.render(scene);
        Gdx.gl.glDisable(GL_DEPTH_TEST);
    }
    @Override public void dispose(){
        home.dispose();actors.dispose();hands.dispose();noise.dispose();quad.dispose();shadow.dispose();
        scene.dispose();depth.dispose();glass.dispose();
    }
}
